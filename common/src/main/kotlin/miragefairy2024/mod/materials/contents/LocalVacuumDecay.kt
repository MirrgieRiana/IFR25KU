package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelElementData
import miragefairy2024.util.ModelElementsData
import miragefairy2024.util.ModelFaceData
import miragefairy2024.util.ModelFacesData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.isIn
import miragefairy2024.util.string
import miragefairy2024.util.times
import miragefairy2024.util.toBlockTag
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

val LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG = MirageFairy2024.identifier("local_vacuum_decay_resistant").toBlockTag()

@Suppress("OVERRIDE_DEPRECATION")
class LocalVacuumDecayBlock(settings: Properties) : Block(settings) {
    companion object {
        val CODEC: MapCodec<LocalVacuumDecayBlock> = simpleCodec(::LocalVacuumDecayBlock)
    }

    override fun codec() = CODEC

    override fun isRandomlyTicking(state: BlockState) = true

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        @Suppress("DEPRECATION")
        super.randomTick(state, level, pos, random)

        val direction = Direction.getRandom(random)
        val targetBlockPos = pos.relative(direction)
        val targetBlockState = level.getBlockState(targetBlockPos)
        if (targetBlockState.isAir) return
        if (targetBlockState.getDestroySpeed(level, targetBlockPos) < 0) return
        if (targetBlockState isIn state.block) return
        if (targetBlockState isIn LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG) return
        level.setBlockAndUpdate(targetBlockPos, state)
    }

    override fun stepOn(level: Level, pos: BlockPos, state: BlockState, entity: Entity) {
        if (!entity.isSteppingCarefully) {
            entity.hurt(level.damageSources().magic(), 1.0f)
        }
        super.stepOn(level, pos, state, entity)
    }
}

fun createLocalVacuumDecayModel(block: Block): ModelData {
    return ModelData(
        parent = Identifier.fromNamespaceAndPath("minecraft", "block/block"),
        textures = ModelTexturesData(
            "particle" to ("block/" * block.getIdentifier() * "_base").string,
            "back" to ("block/" * block.getIdentifier() * "_base").string,
            "front" to ("block/" * block.getIdentifier() * "_spark").string,
        ),
        elements = ModelElementsData(
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    down = ModelFaceData(texture = "#back", cullface = "down"),
                    up = ModelFaceData(texture = "#back", cullface = "up"),
                    north = ModelFaceData(texture = "#back", cullface = "north"),
                    south = ModelFaceData(texture = "#back", cullface = "south"),
                    west = ModelFaceData(texture = "#back", cullface = "west"),
                    east = ModelFaceData(texture = "#back", cullface = "east"),
                ),
            ),
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    down = ModelFaceData(texture = "#front", cullface = "down"),
                    up = ModelFaceData(texture = "#front", cullface = "up"),
                    north = ModelFaceData(texture = "#front", cullface = "north"),
                    south = ModelFaceData(texture = "#front", cullface = "south"),
                    west = ModelFaceData(texture = "#front", cullface = "west"),
                    east = ModelFaceData(texture = "#front", cullface = "east"),
                ),
            ),
        ),
    )
}
