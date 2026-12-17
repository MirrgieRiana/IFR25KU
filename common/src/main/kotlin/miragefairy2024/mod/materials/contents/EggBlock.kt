package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
import miragefairy2024.util.get
import miragefairy2024.util.getLevel
import miragefairy2024.util.randomBoolean
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityDimensions
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.entity.EntitySpawnReason
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.FallingBlockEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.FallingBlock
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class EggBlock(settings: Properties) : FallingBlock(settings) {
    companion object {
        val CODEC: MapCodec<EggBlock> = simpleCodec(::EggBlock)
        private val SHAPE: VoxelShape = box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0)
        private val ZERO_SIZED_DIMENSIONS: EntityDimensions = EntityDimensions.fixed(0.0F, 0.0F)
    }

    override fun codec() = CODEC

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getDustColor(state: BlockState, level: BlockGetter, pos: BlockPos) = 0xFF000000.toInt()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getDustColor(blockState: BlockState, level: BlockGetter, pos: BlockPos) = 0xFF000000.toInt()
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) = SHAPE

    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType) = false

    private fun spawnChickens(level: Level, x: Double, y: Double, z: Double) {
        if (!level.random.randomBoolean(2, 1)) return
        val count = if (level.random.randomBoolean(32, 1)) 4 else 1
        repeat(count) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            val chicken = EntityType.CHICKEN.create(level) ?: return@repeat
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val chicken = EntityType.CHICKEN.create(level, EntitySpawnReason.TRIGGERED) ?: return@repeat
            // MIGRATION2612_0 +++++ ADD END +++++ */
            chicken.setAge(-24000)
            // MIGRATION2612_0 ----- DELETE START ----- //
            chicken.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            chicken.snapTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            if (!chicken.fudgePositionAfterSizeChange(ZERO_SIZED_DIMENSIONS)) return@repeat
            level.addFreshEntity(chicken)
        }
    }

    override fun onLand(level: Level, pos: BlockPos, state: BlockState, replaceableState: BlockState, fallingBlock: FallingBlockEntity) {
        level.removeBlock(pos, false)
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, getId(state))
        spawnChickens(level, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
    }

    override fun spawnAfterBreak(state: BlockState, level: ServerLevel, pos: BlockPos, stack: ItemStack, dropExperience: Boolean) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience)
        if (level.registryAccess()[Registries.ENCHANTMENT, Enchantments.SILK_TOUCH].getLevel(stack) <= 0) {
            spawnChickens(level, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
        }
    }
}
