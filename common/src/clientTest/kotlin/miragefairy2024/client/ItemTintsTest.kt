package miragefairy2024.client
/* MIGRATION2612_0 +++++ ADD START +++++ //

import com.google.gson.JsonElement
import com.mojang.serialization.JsonOps
import com.mojang.serialization.MapCodec
import miragefairy2024.client.util.getItemTints
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.geometry.QuadCollection
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.mockito.Mockito

class ItemTintsTest {
    private fun quadsWithTintIndices(vararg indices: Int): QuadCollection {
        val builder = QuadCollection.Builder()
        indices.forEach { index ->
            val quad: BakedQuad = Mockito.mock(BakedQuad::class.java, Mockito.RETURNS_DEEP_STUBS)
            Mockito.`when`(quad.materialInfo().tintIndex()).thenReturn(index)
            builder.addUnculledFace(quad)
        }
        return builder.build()
    }

    @Test
    fun preservesExistingTintAndFillsGapsThroughHighestIndex() {
        val existingTintSource: ItemTintSource = Mockito.mock(ItemTintSource::class.java)
        val tints = getItemTints(quadsWithTintIndices(1, 4, 2), listOf(existingTintSource))

        Assertions.assertEquals(5, tints.size)
        Assertions.assertSame(existingTintSource, tints.first())
        tints.drop(1).forEachIndexed { index, tintSource ->
            @Suppress("UNCHECKED_CAST")
            val codec = tintSource.type() as MapCodec<ItemTintSource>
            val json: JsonElement = codec.codec().encodeStart(JsonOps.INSTANCE, tintSource).getOrThrow()
            Assertions.assertEquals(index + 1, json.asJsonObject.get("index").asInt)
        }
    }

    @Test
    fun returnsOriginalListWhenNoTintsAreMissing() {
        val existingTints = List(5) { Mockito.mock(ItemTintSource::class.java) }
        Assertions.assertSame(existingTints, getItemTints(QuadCollection.EMPTY, existingTints))
        Assertions.assertSame(existingTints, getItemTints(quadsWithTintIndices(4), existingTints))
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
