package miragefairy2024.mod.fairylogistics

import miragefairy2024.ModContext
import miragefairy2024.lib.HorizontalFacingMachineBlock
import miragefairy2024.lib.MachineBlockEntity
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.util.BlockStateVariant
import miragefairy2024.util.BlockStateVariantEntry
import miragefairy2024.util.BlockStateVariantRotation
import miragefairy2024.util.generator
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.propertiesOf
import miragefairy2024.util.registerChild
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerRenderingProxyBlockEntityRendererFactory
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.times
import miragefairy2024.util.with
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.BlockTags
import net.minecraft.util.StringRepresentable
import net.minecraft.world.Container
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.material.PushReaction

abstract class FairyLogisticsCard<B : FairyLogisticsBlock, E : FairyLogisticsBlockEntity<E>, H : FairyLogisticsScreenHandler> : MachineCard<B, E, H>() {

    // Block

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun createBlockSettings(): BlockBehaviour.Properties = BlockBehaviour.Properties.of().noCollission().strength(1.0F).pushReaction(PushReaction.DESTROY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun createBlockSettings(): BlockBehaviour.Properties = BlockBehaviour.Properties.of().noCollision().strength(1.0F).pushReaction(PushReaction.DESTROY)
    // MIGRATION2612_0 +++++ ADD END +++++ */

    context(_: ModContext)
    override fun init() {
        super.init()

        item.registerItemGroup(mirageFairy2024ItemGroupCard)

        block.registerVariantsBlockStateGeneration {
            fun f(verticalFacing: FairyLogisticsBlock.VerticalFacing, direction: Direction, suffix: String, y: BlockStateVariantRotation): BlockStateVariantEntry {
                return propertiesOf(
                    FairyLogisticsBlock.VERTICAL_FACING with verticalFacing,
                    HorizontalDirectionalBlock.FACING with direction,
                ) with BlockStateVariant(model = "block/" * block().getIdentifier() * suffix).with(y = y)
            }
            listOf(
                f(FairyLogisticsBlock.VerticalFacing.UP, Direction.NORTH, "_up", BlockStateVariantRotation.R180),
                f(FairyLogisticsBlock.VerticalFacing.UP, Direction.EAST, "_up", BlockStateVariantRotation.R270),
                f(FairyLogisticsBlock.VerticalFacing.UP, Direction.SOUTH, "_up", BlockStateVariantRotation.R0),
                f(FairyLogisticsBlock.VerticalFacing.UP, Direction.WEST, "_up", BlockStateVariantRotation.R90),
                f(FairyLogisticsBlock.VerticalFacing.SIDE, Direction.NORTH, "", BlockStateVariantRotation.R180),
                f(FairyLogisticsBlock.VerticalFacing.SIDE, Direction.EAST, "", BlockStateVariantRotation.R270),
                f(FairyLogisticsBlock.VerticalFacing.SIDE, Direction.SOUTH, "", BlockStateVariantRotation.R0),
                f(FairyLogisticsBlock.VerticalFacing.SIDE, Direction.WEST, "", BlockStateVariantRotation.R90),
                f(FairyLogisticsBlock.VerticalFacing.DOWN, Direction.NORTH, "_down", BlockStateVariantRotation.R180),
                f(FairyLogisticsBlock.VerticalFacing.DOWN, Direction.EAST, "_down", BlockStateVariantRotation.R270),
                f(FairyLogisticsBlock.VerticalFacing.DOWN, Direction.SOUTH, "_down", BlockStateVariantRotation.R0),
                f(FairyLogisticsBlock.VerticalFacing.DOWN, Direction.WEST, "_down", BlockStateVariantRotation.R90),
            )
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        block.registerCutoutRenderLayer()
        // MIGRATION2612_0 ----- DELETE END ----- //
        blockEntityType.registerRenderingProxyBlockEntityRendererFactory()

        BlockTags.MINEABLE_WITH_PICKAXE.generator.registerChild(block)

        block.registerDefaultLootTableGeneration()

    }
}

abstract class FairyLogisticsBlock(card: FairyLogisticsCard<*, *, *>) : HorizontalFacingMachineBlock(card) {
    companion object {
        val VERTICAL_FACING: EnumProperty<VerticalFacing> = EnumProperty.create("vertical_facing", VerticalFacing::class.java)
    }

    enum class VerticalFacing(val string: String, val id: Int) : StringRepresentable {
        UP("up", 0),
        SIDE("side", 1),
        DOWN("down", 2),
        ;

        override fun getSerializedName() = string
    }


    // BlockState

    init {
        registerDefaultState(defaultBlockState().with(VERTICAL_FACING, VerticalFacing.SIDE))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(VERTICAL_FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        val verticalFacing = when (context.clickedFace) {
            Direction.UP -> VerticalFacing.DOWN
            Direction.DOWN -> VerticalFacing.UP
            else -> VerticalFacing.SIDE
        }
        val facing = if (verticalFacing == VerticalFacing.SIDE) context.clickedFace.opposite else context.horizontalDirection
        return defaultBlockState().with(VERTICAL_FACING, verticalFacing).with(FACING, facing)
    }

}

abstract class FairyLogisticsBlockEntity<E : FairyLogisticsBlockEntity<E>>(card: FairyLogisticsCard<*, E, *>, pos: BlockPos, state: BlockState) : MachineBlockEntity<E>(card, pos, state) {

    // Container

    override fun getActualSide(side: Direction) = HorizontalFacingMachineBlock.getActualSide(blockState, side)

    fun getTarget(): Pair<Container, Direction>? {
        fun f(blockPos: BlockPos, side: Direction): Pair<Container, Direction>? {
            val level = level ?: return null
            val blockEntity = level.getBlockEntity(blockPos) ?: return null
            if (blockEntity !is Container) return null
            return Pair(blockEntity, side)
        }
        return when (blockState[FairyLogisticsBlock.VERTICAL_FACING]) {
            FairyLogisticsBlock.VerticalFacing.UP -> f(worldPosition.above(), Direction.DOWN)
            FairyLogisticsBlock.VerticalFacing.SIDE -> when (blockState[HorizontalDirectionalBlock.FACING]) {
                Direction.NORTH -> f(worldPosition.north(), Direction.SOUTH)
                Direction.SOUTH -> f(worldPosition.south(), Direction.NORTH)
                Direction.WEST -> f(worldPosition.west(), Direction.EAST)
                Direction.EAST -> f(worldPosition.east(), Direction.WEST)
                else -> null
            }

            FairyLogisticsBlock.VerticalFacing.DOWN -> f(worldPosition.below(), Direction.UP)
            else -> null
        }
    }

}

open class FairyLogisticsScreenHandler(card: FairyLogisticsCard<*, *, *>, arguments: Arguments) : MachineScreenHandler(card, arguments)
