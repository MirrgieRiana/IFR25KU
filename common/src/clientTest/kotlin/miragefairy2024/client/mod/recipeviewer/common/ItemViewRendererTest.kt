package miragefairy2024.client.mod.recipeviewer.common

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mod.recipeviewer.vanilla.GuiTestEnvironment
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.ItemView
import mirrg.kotlin.helium.Slot
import net.minecraft.SharedConstants
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mockito.InOrder
import org.mockito.Mockito

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ItemViewRendererTest {

    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    @Test
    fun `既定ではアイテム本体の後に個数などの表示を描画し無効時には本体だけを描画するのだ`() {
        GuiTestEnvironment().use {
            val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
            val itemStack: ItemStack = ItemStack(Items.STONE, 64)
            val view = ItemView(itemStack)
            val bounds = IntRectangle(10, 20, 16, 16)

            ItemViewRenderer.render(view, Slot(Unit), bounds, graphics, 0, 0, false, 0.0F, false)
            val inOrder: InOrder = Mockito.inOrder(graphics)
            // MIGRATION2612_0 ----- DELETE START ----- //
            inOrder.verify(graphics).renderFakeItem(itemStack, 10, 20)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            inOrder.verify(graphics).fakeItem(itemStack, 10, 20)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            // MIGRATION2612_0 ----- DELETE START ----- //
            inOrder.verify(graphics).renderItemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            inOrder.verify(graphics).itemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Mockito.verifyNoMoreInteractions(graphics)

            Mockito.clearInvocations(graphics)
            view.showDecorations = false
            ItemViewRenderer.render(view, Slot(Unit), bounds, graphics, 0, 0, false, 0.0F, false)
            // MIGRATION2612_0 ----- DELETE START ----- //
            Mockito.verify(graphics).renderFakeItem(itemStack, 10, 20)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Mockito.verify(graphics).fakeItem(itemStack, 10, 20)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Mockito.verifyNoMoreInteractions(graphics)
        }
    }

}
