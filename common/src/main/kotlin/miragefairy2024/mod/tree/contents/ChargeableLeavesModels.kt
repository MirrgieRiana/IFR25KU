package miragefairy2024.mod.tree.contents

import miragefairy2024.util.Model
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
import miragefairy2024.util.with
import net.minecraft.data.models.model.TextureSlot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.model.TexturedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.model.TexturedModel
// MIGRATION2612_0 +++++ ADD END +++++ */

val unchargedChargeableLeavesTexturedModelFactory: TexturedModel.Provider get() = TexturedModel.Provider { block ->
    Model { textureMapping ->
        ModelData(
            parent = Identifier("minecraft", "block/block"),
            textures = ModelTexturesData(
                TextureSlot.PARTICLE.id to TextureSlot.BACK.string,
                TextureSlot.BACK.id to textureMapping.get(TextureSlot.BACK).sprite().string,
            ),
            elements = ModelElementsData(
                ModelElementData(
                    from = listOf(0, 0, 0),
                    to = listOf(16, 16, 16),
                    faces = ModelFacesData(
                        down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "down"),
                        up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "up"),
                        north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "north"),
                        south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "south"),
                        west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "west"),
                        east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "east"),
                    ),
                ),
            ),
        )
    }.with(
        TextureSlot.BACK to "block/" * block.getIdentifier(),
    )
}

val chargedChargeableLeavesTexturedModelFactory: TexturedModel.Provider get() = TexturedModel.Provider { block ->
    Model { textureMapping ->
        ModelData(
            parent = Identifier("minecraft", "block/block"),
            textures = ModelTexturesData(
                TextureSlot.PARTICLE.id to TextureSlot.BACK.string,
                TextureSlot.BACK.id to textureMapping.get(TextureSlot.BACK).sprite().string,
                TextureSlot.FRONT.id to textureMapping.get(TextureSlot.FRONT).sprite().string,
            ),
            elements = ModelElementsData(
                ModelElementData(
                    from = listOf(0, 0, 0),
                    to = listOf(16, 16, 16),
                    faces = ModelFacesData(
                        down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "down"),
                        up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "up"),
                        north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "north"),
                        south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "south"),
                        west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "west"),
                        east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.BACK.string, tintindex = 0, cullface = "east"),
                    ),
                ),
                ModelElementData(
                    from = listOf(0, 0, 0),
                    to = listOf(16, 16, 16),
                    faces = ModelFacesData(
                        down = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "down"),
                        up = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "up"),
                        north = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "north"),
                        south = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "south"),
                        west = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "west"),
                        east = ModelFaceData(uv = listOf(0, 0, 16, 16), texture = TextureSlot.FRONT.string, cullface = "east"),
                    ),
                ),
            ),
        )
    }.with(
        TextureSlot.BACK to "block/" * block.getIdentifier(),
        TextureSlot.FRONT to "block/" * block.getIdentifier() * "_blossom",
    )
}
