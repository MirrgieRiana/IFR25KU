package miragefairy2024.client
/* MIGRATION2612_0 +++++ ADD START +++++ //

import miragefairy2024.client.util.getItemTints
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.geometry.QuadCollection
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.mockito.Mockito

class ItemTintsTest {
    private fun quadsWithTintIndex(index: Int): QuadCollection {
        val quad = Mockito.mock(BakedQuad::class.java, Mockito.RETURNS_DEEP_STUBS)
        Mockito.`when`(quad.materialInfo().tintIndex()).thenReturn(index)
        return QuadCollection.Builder().addUnculledFace(quad).build()
    }

    @Test
    fun preservesExistingTintAndFillsGapsThroughHighestIndex() {
        val existing = Mockito.mock(ItemTintSource::class.java)
        val tints = getItemTints(quadsWithTintIndex(4), listOf(existing))

        Assertions.assertEquals(5, tints.size)
        Assertions.assertSame(existing, tints.first())
        tints.drop(1).forEach {
            Assertions.assertNotSame(existing, it)
        }
    }

    @Test
    fun returnsOriginalListWhenNoTintsAreMissing() {
        val existing = List(5) { Mockito.mock(ItemTintSource::class.java) }
        Assertions.assertSame(existing, getItemTints(QuadCollection.EMPTY, existing))
        Assertions.assertSame(existing, getItemTints(quadsWithTintIndex(4), existing))
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
