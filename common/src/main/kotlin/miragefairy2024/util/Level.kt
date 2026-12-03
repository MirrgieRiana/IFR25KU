package miragefairy2024.util

import miragefairy2024.mod.SoundEventCard
import mirrg.kotlin.helium.max
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.GameMasterBlock
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

val Level.isServer get() = !this.isClientSide

fun Level.isOutdoor(blockPos: BlockPos) = blockPos.y >= this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).y

val Level.isDaytime get() = this.lightProxy.getSkyDarken() < 4

fun Level.getEnvironmentalWeatherAt(blockPos: BlockPos): Biome.Precipitation {
    if (!this.isRaining) return Biome.Precipitation.NONE
    return this.getBiomePrecipitationAt(blockPos)
}

fun Level.getWeatherAt(blockPos: BlockPos): Biome.Precipitation {
    if (!this.isRaining) return Biome.Precipitation.NONE
    if (!this.canSeeSky(blockPos)) return Biome.Precipitation.NONE
    if (this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).y > blockPos.y) return Biome.Precipitation.NONE
    return this.getBiomePrecipitationAt(blockPos)
}

private fun Level.getBiomePrecipitationAt(blockPos: BlockPos): Biome.Precipitation {
    val biome = this.getBiome(blockPos).value()
    return biome.getPrecipitationAt(blockPos) // MIGRATION2612_0_DELETE
    /* MIGRATION2612_0_DELETE
    return biome.getPrecipitationAt(blockPos, this.seaLevel)
    MIGRATION2612_0_DELETE */
}

fun BlockHitResult.withBlockPosAndLocation(blockPos: BlockPos): BlockHitResult {
    val location = Vec3(
        this.location.x + blockPos.x - this.blockPos.x,
        this.location.y + blockPos.y - this.blockPos.y,
        this.location.z + blockPos.z - this.blockPos.z,
    )
    return if (this.type == HitResult.Type.MISS) {
        BlockHitResult.miss(location, this.direction, blockPos)
    } else {
        BlockHitResult(location, this.direction, blockPos, this.isInside)
    }
}

enum class NeighborType {
    FACES,
    EDGES,
    VERTICES,
}

fun blockVisitor(
    originalBlockPosList: Iterable<BlockPos>,
    visitOrigins: Boolean = true,
    maxDistance: Int = Int.MAX_VALUE,
    maxCount: Int? = null,
    neighborType: NeighborType = NeighborType.FACES,
    predicate: (distance: Int, fromBlockPos: BlockPos?, toBlockPos: BlockPos) -> Boolean,
) = sequence {
    val checkedBlockPosList = mutableSetOf<BlockPos>()
    var nextBlockPosList = mutableSetOf<BlockPos>()
    originalBlockPosList.forEach { blockPos ->
        if (!visitOrigins || predicate(0, null, blockPos)) {
            checkedBlockPosList += blockPos
            nextBlockPosList += blockPos
        }
    }
    var count = 0

    if (maxCount == 0) return@sequence

    (0..maxDistance).forEach { distance ->
        if (nextBlockPosList.isEmpty()) return@sequence

        val currentBlockPosList: Set<BlockPos> = nextBlockPosList
        nextBlockPosList = mutableSetOf()

        val nextDistance = distance + 1
        currentBlockPosList.forEach nextCurrentBlockPos@{ fromBlockPos ->

            if (distance > 0 || visitOrigins) {
                yield(Pair(distance, fromBlockPos))
                count++
                if (maxCount != null && count >= maxCount) return@sequence
            }

            fun check(offsetX: Int, offsetY: Int, offsetZ: Int) {
                val toBlockPos = fromBlockPos.offset(offsetX, offsetY, offsetZ)
                if (toBlockPos !in checkedBlockPosList && predicate(nextDistance, fromBlockPos, toBlockPos)) {
                    checkedBlockPosList += toBlockPos
                    nextBlockPosList += toBlockPos
                }
            }

            check(1, 0, 0)
            check(-1, 0, 0)
            check(0, 1, 0)
            check(0, -1, 0)
            check(0, 0, 1)
            check(0, 0, -1)
            if (neighborType != NeighborType.FACES) {
                check(0, 1, 1)
                check(0, 1, -1)
                check(0, -1, 1)
                check(0, -1, -1)
                check(1, 0, 1)
                check(1, 0, -1)
                check(-1, 0, 1)
                check(-1, 0, -1)
                check(1, 1, 0)
                check(1, -1, 0)
                check(-1, 1, 0)
                check(-1, -1, 0)
                if (neighborType != NeighborType.EDGES) {
                    check(1, 1, 1)
                    check(1, 1, -1)
                    check(1, -1, 1)
                    check(1, -1, -1)
                    check(-1, 1, 1)
                    check(-1, 1, -1)
                    check(-1, -1, 1)
                    check(-1, -1, -1)
                }
            }
        }

    }

}

fun spaceVisitor(
    level: Level,
    originalBlockPos: BlockPos,
    visitOrigins: Boolean = true,
    maxDistance: Int = Int.MAX_VALUE,
    ignoreOriginalWall: Boolean = false,
    predicate: (blockPos: BlockPos) -> Boolean,
): Sequence<Pair<Int, BlockPos>> {
    return blockVisitor(listOf(originalBlockPos), visitOrigins = visitOrigins, maxDistance = maxDistance) { _, fromBlockPos, toBlockPos ->
        if (fromBlockPos == null) return@blockVisitor true
        if (!predicate(toBlockPos)) return@blockVisitor false
        val offset = toBlockPos.subtract(fromBlockPos)
        val direction = when {
            offset.y == -1 -> Direction.DOWN
            offset.y == 1 -> Direction.UP
            offset.z == -1 -> Direction.NORTH
            offset.z == 1 -> Direction.SOUTH
            offset.x == -1 -> Direction.WEST
            offset.x == 1 -> Direction.EAST
            else -> throw AssertionError()
        }
        if (ignoreOriginalWall && fromBlockPos == originalBlockPos) {
            !level.getBlockState(toBlockPos).isFaceSturdy(level, toBlockPos, direction.opposite)
        } else {
            !level.getBlockState(toBlockPos).isFaceSturdy(level, toBlockPos, direction.opposite) && !level.getBlockState(fromBlockPos).isFaceSturdy(level, fromBlockPos, direction)
        }
    }
}

/**
 * プレイヤーの動作としてブロックを壊します。
 *
 * [ServerPlayerInteractionManager.tryBreakBlock]とは以下の点で異なります。
 * - ブロックの硬度が無限の場合、無効になる。
 */
fun breakBlock(itemStack: ItemStack, level: Level, blockPos: BlockPos, player: ServerPlayer): Boolean {
    val blockState = level.getBlockState(blockPos)
    if (!itemStack.item.canAttackBlock(blockState, level, blockPos, player)) return false // このツールは採掘そのものができない
    val blockEntity = level.getBlockEntity(blockPos)
    val block = blockState.block

    if (blockState.getDestroySpeed(level, blockPos) < 0F) return false // このブロックは破壊不能
    if (block is GameMasterBlock && !player.canUseGameMasterBlocks()) {
        level.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL)
        return false // コマンドブロックを破壊しようとした
    }
    if (player.blockActionRestricted(level, blockPos, player.gameMode.gameModeForPlayer)) return false // 破壊する権限がない

    player.connection.send(ClientboundLevelEventPacket(LevelEvent.PARTICLES_DESTROY_BLOCK, blockPos, Block.getId(blockState), false)) // playerWillDestroyは採掘者本人にはエフェクトを送らない
    block.playerWillDestroy(level, blockPos, blockState, player)
    val success = level.removeBlock(blockPos, false)
    if (success) block.destroy(level, blockPos, blockState)
    if (player.isCreative) return true // クリエイティブの場合、ドロップを省略
    val newItemStack = itemStack.copy()
    val canHarvest = player.hasCorrectToolForDrops(blockState)
    itemStack.mineBlock(level, blockState, blockPos, player)
    if (success && canHarvest) block.playerDestroy(level, player, blockPos, blockState, blockEntity, newItemStack)
    return true
}

val isInMagicMining: ThreadLocal<Boolean> = ThreadLocal.withInitial { false }

/**
 * [breakBlock]とは以下の点で異なります。
 * - 近接武器の採掘不能特性を無視します。
 * - 専用のツールが必要なブロックを、ツールの種類にかかわらず回収可能です。
 * - [Item.mineBlock]を起動せず、アイテムの耐久値の減少などが発生しません。
 * - 魔法効果による採掘中に再帰的に呼び出された場合、例外が発生します。
 */
fun breakBlockByMagic(itemStack: ItemStack, level: Level, blockPos: BlockPos, player: ServerPlayer): Boolean {
    if (isInMagicMining.get()) throw IllegalStateException("Tried to magically mine while already in magic mining.")
    isInMagicMining.set(true)
    try {
        val blockState = level.getBlockState(blockPos)
        val blockEntity = level.getBlockEntity(blockPos)
        val block = blockState.block

        if (blockState.getDestroySpeed(level, blockPos) < 0F) return false // このブロックは破壊不能
        if (block is GameMasterBlock && !player.canUseGameMasterBlocks()) {
            level.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL)
            return false // コマンドブロックを破壊しようとした
        }
        if (player.blockActionRestricted(level, blockPos, player.gameMode.gameModeForPlayer)) return false // 破壊する権限がない

        player.connection.send(ClientboundLevelEventPacket(LevelEvent.PARTICLES_DESTROY_BLOCK, blockPos, Block.getId(blockState), false)) // playerWillDestroyは採掘者本人にはエフェクトを送らない
        block.playerWillDestroy(level, blockPos, blockState, player)
        val success = level.removeBlock(blockPos, false)
        if (success) block.destroy(level, blockPos, blockState)
        if (player.isCreative) return true // クリエイティブの場合、ドロップを省略
        val newItemStack = itemStack.copy()
        if (success) block.playerDestroy(level, player, blockPos, blockState, blockEntity, newItemStack)
        return true
    } finally {
        isInMagicMining.set(false)
    }
}

fun collectItem(
    level: Level,
    originalBlockPos: BlockPos,
    reach: Int = Int.MAX_VALUE,
    region: BoundingBox? = null,
    maxCount: Int = Int.MAX_VALUE,
    ignoreOriginalWall: Boolean = false,
    predicate: (ItemEntity) -> Boolean = { true },
    process: (ItemEntity) -> Boolean,
) {
    val box = when {
        region != null -> AABB.of(region)
        reach != Int.MAX_VALUE -> originalBlockPos.toBox().inflate(reach.toDouble())
        else -> AABB.of(BoundingBox.infinite())
    }
    val targetTable = level.getEntitiesOfClass(ItemEntity::class.java, box) {
        it.isValid && predicate(it)
    }.groupBy { it.blockPosition() }

    var remainingAmount = maxCount
    var processedCount = 0
    if (targetTable.isNotEmpty()) run finish@{
        spaceVisitor(level, originalBlockPos, maxDistance = reach, ignoreOriginalWall = ignoreOriginalWall) { toBlockPos ->
            region == null || region.isInside(toBlockPos)
        }.forEach { (_, blockPos) ->
            targetTable[blockPos]?.forEach {

                val doNext = process(it)

                processedCount++

                remainingAmount--
                if (remainingAmount <= 0) return@finish

                if (!doNext) return@finish
            }
        }
    }

    if (processedCount > 0) {

        // Effect
        val pos = originalBlockPos.center
        level.playSound(null, pos.x, pos.y, pos.z, SoundEventCard.COLLECT.soundEvent, SoundSource.PLAYERS, 0.15F, 0.8F + (level.random.nextFloat() - 0.5F) * 0.5F)

    }

}

class LightProxy(val level: Level) {

    fun getLightLevel(blockPos: BlockPos): Int {
        if (level.isClientSide) level.updateSkyBrightness()
        return level.getMaxLocalRawBrightness(blockPos)
    }

    fun getPermanentLightLevel(blockPos: BlockPos): Int {
        return getBlockLightLevel(blockPos) max getPermanentSkyLightLevel(blockPos)
    }

    fun getBlockLightLevel(blockPos: BlockPos): Int {
        return level.getBrightness(LightLayer.BLOCK, blockPos)
    }

    fun getPermanentSkyLightLevel(blockPos: BlockPos): Int {
        return level.getBrightness(LightLayer.SKY, blockPos)
    }

    fun getSkyDarken(): Int {
        if (level.isClientSide) level.updateSkyBrightness()
        return level.skyDarken
    }

}

val Level.lightProxy get() = LightProxy(this)
