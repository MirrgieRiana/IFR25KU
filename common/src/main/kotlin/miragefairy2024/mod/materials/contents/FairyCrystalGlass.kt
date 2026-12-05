package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelElementData
import miragefairy2024.util.ModelElementsData
import miragefairy2024.util.ModelFaceData
import miragefairy2024.util.ModelFacesData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.isIn
import miragefairy2024.util.string
import miragefairy2024.util.with
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.RandomSource
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.context.BlockPlaceContext
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.LevelAccessor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ScheduledTickAccess
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.PipeBlock
import net.minecraft.world.level.block.TransparentBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties

class FairyCrystalGlassBlock(properties: Properties) : TransparentBlock(properties) {
    companion object {
        val CODEC: MapCodec<FairyCrystalGlassBlock> = simpleCodec(::FairyCrystalGlassBlock)
    }

    override fun codec() = CODEC

    init {
        registerDefaultState(
            defaultBlockState()
                .with(BlockStateProperties.NORTH, false)
                .with(BlockStateProperties.EAST, false)
                .with(BlockStateProperties.SOUTH, false)
                .with(BlockStateProperties.WEST, false)
                .with(BlockStateProperties.UP, false)
                .with(BlockStateProperties.DOWN, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            BlockStateProperties.NORTH,
            BlockStateProperties.EAST,
            BlockStateProperties.SOUTH,
            BlockStateProperties.WEST,
            BlockStateProperties.UP,
            BlockStateProperties.DOWN,
        )
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        return defaultBlockState()
            .with(BlockStateProperties.NORTH, context.level.getBlockState(context.clickedPos.north()) isIn this)
            .with(BlockStateProperties.EAST, context.level.getBlockState(context.clickedPos.east()) isIn this)
            .with(BlockStateProperties.SOUTH, context.level.getBlockState(context.clickedPos.south()) isIn this)
            .with(BlockStateProperties.WEST, context.level.getBlockState(context.clickedPos.west()) isIn this)
            .with(BlockStateProperties.UP, context.level.getBlockState(context.clickedPos.above()) isIn this)
            .with(BlockStateProperties.DOWN, context.level.getBlockState(context.clickedPos.below()) isIn this)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun updateShape(state: BlockState, direction: Direction, neighborState: BlockState, level: LevelAccessor, pos: BlockPos, neighborPos: BlockPos): BlockState {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun updateShape(state: BlockState, level: LevelReader, scheduledTickAccess: ScheduledTickAccess, pos: BlockPos, direction: Direction, neighborPos: BlockPos, neighborState: BlockState, random: RandomSource): BlockState {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return state.with(PipeBlock.PROPERTY_BY_DIRECTION[direction]!!, neighborState isIn this)
    }
}

fun createFairyCrystalGlassFrameBlockModel(texture: Identifier): ModelData {
    return ModelData(
        parent = ResourceLocation("block/block"),
        textures = ModelTexturesData(
            "particle" to texture.string,
            "texture" to texture.string,
        ),
        elements = ModelElementsData(
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    north = ModelFaceData(texture = "#texture", cullface = "north"),
                    south = ModelFaceData(texture = "#texture", cullface = "south"),
                    west = ModelFaceData(texture = "#texture", cullface = "west"),
                    east = ModelFaceData(texture = "#texture", cullface = "east"),
                ),
            ),
        ),
    )
}

fun createFairyCrystalGlassBlockModel(texture: Identifier): ModelData {
    fun createPart(rotation: Int) = ModelElementData(
        from = listOf(0, 0, 0),
        to = listOf(16, 16, 16),
        faces = ModelFacesData(
            north = ModelFaceData(texture = "#texture", cullface = "north", rotation = rotation),
            south = ModelFaceData(texture = "#texture", cullface = "south", rotation = rotation),
            west = ModelFaceData(texture = "#texture", cullface = "west", rotation = rotation),
            east = ModelFaceData(texture = "#texture", cullface = "east", rotation = rotation),
            up = ModelFaceData(texture = "#texture", cullface = "up", rotation = rotation),
            down = ModelFaceData(texture = "#texture", cullface = "down", rotation = rotation),
        ),
    )
    return ModelData(
        parent = ResourceLocation("block/block"),
        textures = ModelTexturesData(
            "particle" to texture.string,
            "texture" to texture.string,
        ),
        elements = ModelElementsData(
            createPart(0),
            createPart(90),
            createPart(180),
            createPart(270),
        ),
    )
}
