package miragefairy2024.client

import com.google.gson.JsonElement
import com.mojang.serialization.JsonOps
import com.mojang.serialization.MapCodec
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.geometry.QuadCollection
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.mockito.Mockito

class ItemTintsTest {
    private fun quadsWithTintIndex(vararg indices: Int): QuadCollection {
        val builder = QuadCollection.Builder()
        indices.forEach { index ->
            val quad: BakedQuad = Mockito.mock(BakedQuad::class.java, Mockito.RETURNS_DEEP_STUBS)
            Mockito.`when`(quad.materialInfo().tintIndex()).thenReturn(index)
            builder.addUnculledFace(quad)
        }
        return builder.build()
    }

    @Test
    fun `極端な着色番号が混じっても通常の色を補完するのだ`() {
        val tints = getItemTints(quadsWithTintIndex(-1, 2, 256, Int.MAX_VALUE), emptyList())
        Assertions.assertEquals(3, tints.size)
        Assertions.assertEquals(256, getItemTints(quadsWithTintIndex(255), emptyList()).size)
    }

    @Test
    fun `既存の色を残し最大の着色番号まで補完するのだ`() {
        val existing: ItemTintSource = Mockito.mock(ItemTintSource::class.java)
        val tints = getItemTints(quadsWithTintIndex(4), listOf(existing))

        Assertions.assertEquals(5, tints.size)
        Assertions.assertSame(existing, tints.first())
        tints.drop(1).forEachIndexed { offset, tint ->
            @Suppress("UNCHECKED_CAST")
            val type = tint.type() as MapCodec<ItemTintSource>
            val encoded: JsonElement = type.codec().encodeStart(JsonOps.INSTANCE, tint).getOrThrow()
            Assertions.assertEquals(offset + 1, encoded.asJsonObject.get("index").asInt)
        }
    }

    @Test
    fun `着色が足りていれば元のリストを返すのだ`() {
        val existing = List(5) { Mockito.mock(ItemTintSource::class.java) }
        Assertions.assertSame(existing, getItemTints(QuadCollection.EMPTY, existing))
        Assertions.assertSame(existing, getItemTints(quadsWithTintIndex(4), existing))
    }
}
