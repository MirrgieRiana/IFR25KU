package miragefairy2024.mod.tree.contents

import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelElementData
import miragefairy2024.util.ModelElementsData
import miragefairy2024.util.ModelFaceData
import miragefairy2024.util.ModelFacesData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.string
import miragefairy2024.util.times
import net.minecraft.world.level.block.Block

fun createUnchargedChargeableLeavesBlockModel(block: Block): ModelData {
    return ModelData(
        parent = ResourceLocation("minecraft", "block/block"),
        textures = ModelTexturesData(
            "particle" to "#back",
            "back" to ("block/" * block.getIdentifier()).string,
        ),
        elements = ModelElementsData(
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "down"),
                    up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "up"),
                    north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "north"),
                    south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "south"),
                    west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "west"),
                    east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "east"),
                ),
            ),
        ),
    )
}

fun createChargedChargeableLeavesBlockModel(block: Block): ModelData {
    return ModelData(
        parent = ResourceLocation("minecraft", "block/block"),
        textures = ModelTexturesData(
            "particle" to "#back",
            "back" to ("block/" * block.getIdentifier()).string,
            "front" to ("block/" * block.getIdentifier() * "_blossom").string,
        ),
        elements = ModelElementsData(
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "down"),
                    up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "up"),
                    north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "north"),
                    south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "south"),
                    west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "west"),
                    east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#back", tintindex = 0, cullface = "east"),
                ),
            ),
            ModelElementData(
                from = listOf(0, 0, 0),
                to = listOf(16, 16, 16),
                faces = ModelFacesData(
                    down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "down"),
                    up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "up"),
                    north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "north"),
                    south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "south"),
                    west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "west"),
                    east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = "#front", cullface = "east"),
                ),
            ),
        ),
    )
}
