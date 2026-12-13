package miragefairy2024.mod.placeditem

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.RenderingProxy
import miragefairy2024.RenderingProxyBlockEntity
import miragefairy2024.util.BlockEntityType
import miragefairy2024.util.EMPTY_ITEM_STACK
import miragefairy2024.util.OPTIONAL_SAVED_ITEM_STACK_CODEC
import miragefairy2024.util.Registration
import miragefairy2024.util.identifierOf
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.blockPropertiesOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.createEmptyModel
import miragefairy2024.util.createItemStack
import miragefairy2024.util.generator
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.isNotIn
import miragefairy2024.util.read
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.register
import miragefairy2024.util.registerChild
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerRenderingProxyBlockEntityRendererFactory
import miragefairy2024.util.registerSingletonBlockStateGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.store
// MIGRATION2612_0 ----- DELETE END ----- //
import mirrg.kotlin.helium.atLeast
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.helium.castOrNull
import mirrg.kotlin.helium.max
import mirrg.kotlin.helium.min
import mirrg.kotlin.slf4j.hydrogen.getLogger
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.block.state.BlockBehaviour
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.PushReaction
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

object PlacedItemCard {
    val identifier = MirageFairy2024.identifier("placed_item")
    // MIGRATION2612_0 ----- DELETE START ----- //
    val block = Registration(BuiltInRegistries.BLOCK, identifier) { PlacedItemBlock(BlockBehaviour.Properties.of().noCollission().strength(0.2F).pushReaction(PushReaction.DESTROY)) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val block = Registration(BuiltInRegistries.BLOCK, identifier) { PlacedItemBlock(blockPropertiesOf(identifier).noCollision().strength(0.2F).pushReaction(PushReaction.DESTROY)) }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val blockEntityType = Registration(BuiltInRegistries.BLOCK_ENTITY_TYPE, identifier) { BlockEntityType(::PlacedItemBlockEntity, setOf(block.await())) }
}

context(_: ModContext)
fun initPlacedItemBlock() {
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("placed_item")) { PlacedItemBlock.CODEC }.register()

    PlacedItemCard.let { card ->
        card.block.register()
        card.blockEntityType.register()

        card.block.registerSingletonBlockStateGeneration()
        card.block.registerModelGeneration { createEmptyModel(identifierOf("block/glass")) }
        card.blockEntityType.registerRenderingProxyBlockEntityRendererFactory()

        BlockTags.MINEABLE_WITH_HOE.generator.registerChild(card.block)
    }
}

@Suppress("OVERRIDE_DEPRECATION")
class PlacedItemBlock(settings: Properties) : Block(settings), EntityBlock {
    companion object {
        val CODEC: MapCodec<PlacedItemBlock> = simpleCodec(::PlacedItemBlock)
    }

    override fun codec() = CODEC

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = PlacedItemBlockEntity(pos, state)

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun triggerEvent(state: BlockState, level: Level, pos: BlockPos, type: Int, data: Int): Boolean {
        super.triggerEvent(state, level, pos, type, data)
        val blockEntity = level.getBlockEntity(pos) ?: return false
        return blockEntity.triggerEvent(type, data)
    }

    // レンダリング
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getRenderShape(state: BlockState) = RenderShape.ENTITYBLOCK_ANIMATED
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getRenderShape(state: BlockState) = RenderShape.INVISIBLE
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        val blockEntity = level.getBlockEntity(pos) as? PlacedItemBlockEntity ?: return Shapes.block()
        return blockEntity.shapeCache ?: Shapes.block()
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    // 格納されているアイテムをドロップする
    override fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState) = level.getBlockEntity(pos).castOrNull<PlacedItemBlockEntity>()?.itemStack ?: EMPTY_ITEM_STACK
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState, includeData: Boolean) = level.getBlockEntity(pos).castOrNull<PlacedItemBlockEntity>()?.itemStack?.copy() ?: EMPTY_ITEM_STACK
    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, moved: Boolean) {
        if (state isNotIn newState.block) run {
            val blockEntity = level.getBlockEntity(pos) as? PlacedItemBlockEntity ?: return@run
            popResource(level, pos, blockEntity.itemStack)
        }
        @Suppress("DEPRECATION")
        super.onRemove(state, level, pos, newState, moved)
    }

    // MIGRATION2612_0 ----- DELETE END ----- //
}

private val placedItemBlockEntityLogger = getLogger(PlacedItemBlockEntity::class.java)

// TODO 右クリックで立てたりする
class PlacedItemBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(PlacedItemCard.blockEntityType(), pos, state), RenderingProxyBlockEntity {
    companion object {
        private val INVALID_ITEM_STACK = Items.BARRIER.createItemStack()
    }


    var itemStack = EMPTY_ITEM_STACK
    var itemX = 8.0 / 16.0
    var itemY = 0.5 / 16.0
    var itemZ = 8.0 / 16.0
    var itemRotateX = -Mth.TWO_PI * 0.25
    var itemRotateY = 0.0
    var shapeCache: VoxelShape? = null


    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun preRemoveSideEffects(pos: BlockPos, state: BlockState) {
        super.preRemoveSideEffects(pos, state)
        val level = level ?: return
        Block.popResource(level, pos, itemStack)
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    private class Data {
        var itemStack = EMPTY_ITEM_STACK
        var itemX = 0.0
        var itemY = 0.0
        var itemZ = 0.0
        var itemRotateX = 0.0
        var itemRotateY = 0.0

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    OPTIONAL_SAVED_ITEM_STACK_CODEC.promotePartial { message ->
                        placedItemBlockEntityLogger.error("Tried to load invalid item: '{}'", message)
                    }.fieldOf("ItemStack").orElse(EMPTY_ITEM_STACK).forGetter { it.itemStack },
                    Codec.DOUBLE.fieldOf("ItemX").orElse(0.0).forGetter { it.itemX },
                    Codec.DOUBLE.fieldOf("ItemY").orElse(0.0).forGetter { it.itemY },
                    Codec.DOUBLE.fieldOf("ItemZ").orElse(0.0).forGetter { it.itemZ },
                    Codec.DOUBLE.fieldOf("ItemRotateX").orElse(0.0).forGetter { it.itemRotateX },
                    Codec.DOUBLE.fieldOf("ItemRotateY").orElse(0.0).forGetter { it.itemRotateY },
                ).apply(instance) { itemStack, itemX, itemY, itemZ, itemRotateX, itemRotateY ->
                    val data = Data()
                    data.itemStack = itemStack
                    data.itemX = itemX
                    data.itemY = itemY
                    data.itemZ = itemZ
                    data.itemRotateX = itemRotateX
                    data.itemRotateY = itemRotateY
                    data
                }
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val data = Data()
        data.itemStack = itemStack
        data.itemX = itemX
        data.itemY = itemY
        data.itemZ = itemZ
        data.itemRotateX = itemRotateX
        data.itemRotateY = itemRotateY
        // MIGRATION2612_0 ----- DELETE START ----- //
        nbt.store(Data.CODEC, data, registries)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        output.store(Data.CODEC, data)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = nbt.read(Data.CODEC, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        val data: Data = input.read(Data.CODEC).orElseThrow()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        itemStack = data.itemStack
        itemX = data.itemX
        itemY = data.itemY
        itemZ = data.itemZ
        itemRotateX = data.itemRotateX
        itemRotateY = data.itemRotateY
        updateShapeCache()
    }

    fun updateShapeCache() {
        shapeCache = run {

            var minX = 0.0
            var minY = 0.0
            var minZ = 0.0
            var maxX = 0.0
            var maxY = 0.0
            var maxZ = 0.0

            fun extend(x: Double, y: Double, z: Double) {
                var x2 = x
                var y2 = y
                var z2 = z

                run {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    val y3 = Mth.sin(-itemRotateX.toFloat()).toDouble() * z2 + Mth.cos(-itemRotateX.toFloat()).toDouble() * y2
                    val z3 = Mth.cos(-itemRotateX.toFloat()).toDouble() * z2 - Mth.sin(-itemRotateX.toFloat()).toDouble() * y2
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    val y3 = Mth.sin(-itemRotateX).toDouble() * z2 + Mth.cos(-itemRotateX).toDouble() * y2
                    val z3 = Mth.cos(-itemRotateX).toDouble() * z2 - Mth.sin(-itemRotateX).toDouble() * y2
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    y2 = y3
                    z2 = z3
                }

                run {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    val x3 = Mth.sin(itemRotateY.toFloat()).toDouble() * z2 + Mth.cos(itemRotateY.toFloat()).toDouble() * x2
                    val z3 = Mth.cos(itemRotateY.toFloat()).toDouble() * z2 - Mth.sin(itemRotateY.toFloat()).toDouble() * x2
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    val x3 = Mth.sin(itemRotateY).toDouble() * z2 + Mth.cos(itemRotateY).toDouble() * x2
                    val z3 = Mth.cos(itemRotateY).toDouble() * z2 - Mth.sin(itemRotateY).toDouble() * x2
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    x2 = x3
                    z2 = z3
                }

                minX = minX min x2
                minY = minY min y2
                minZ = minZ min z2
                maxX = maxX max x2
                maxY = maxY max y2
                maxZ = maxZ max z2
            }

            extend(-5.0, -5.0, -0.5)
            extend(-5.0, -5.0, +1.5)
            extend(-5.0, +5.0, -0.5)
            extend(-5.0, +5.0, +1.5)
            extend(+5.0, -5.0, -0.5)
            extend(+5.0, -5.0, +1.5)
            extend(+5.0, +5.0, -0.5)
            extend(+5.0, +5.0, +1.5)

            Block.box(
                itemX * 16.0 + minX atLeast 0.0,
                itemY * 16.0 + minY atLeast 0.0,
                itemZ * 16.0 + minZ atLeast 0.0,
                itemX * 16.0 + maxX atMost 16.0,
                itemY * 16.0 + maxY atMost 16.0,
                itemZ * 16.0 + maxZ atMost 16.0,
            )
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): Packet<ClientGamePacketListener>? = ClientboundBlockEntityDataPacket.create(this)


    override fun render(renderingProxy: RenderingProxy, tickDelta: Float, light: Int, overlay: Int) {
        renderingProxy.stack {
            renderingProxy.translate(itemX, itemY, itemZ)
            renderingProxy.rotateY(itemRotateY.toFloat())
            renderingProxy.rotateX(itemRotateX.toFloat())
            renderingProxy.scale(0.5F, 0.5F, 0.5F)
            renderingProxy.rotateY(Mth.PI)
            renderingProxy.renderFixedItemStack(if (itemStack.isEmpty) INVALID_ITEM_STACK else itemStack)
        }
    }

}
