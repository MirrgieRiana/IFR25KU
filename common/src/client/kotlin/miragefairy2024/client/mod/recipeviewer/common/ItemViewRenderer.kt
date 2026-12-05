package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.ItemView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */

object ItemViewRenderer : ViewRenderer<ItemView, Unit> {
    override fun createState(view: ItemView) = Unit

    override fun getRenderOverflow(view: ItemView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: ItemView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        graphics.renderFakeItem(view.itemStack, bounds.x, bounds.y)
        if (view.showDecorations) graphics.renderItemDecorations(Minecraft.getInstance().font, view.itemStack, bounds.x, bounds.y)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        graphics.fakeItem(view.itemStack, bounds.x, bounds.y)
        if (view.showDecorations) graphics.itemDecorations(Minecraft.getInstance().font, view.itemStack, bounds.x, bounds.y)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
