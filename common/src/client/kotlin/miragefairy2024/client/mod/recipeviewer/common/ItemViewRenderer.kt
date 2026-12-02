package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.migration.renderFakeItem__MIGRATION2612_886_ReplaceMethod // MIGRATION2612_886_RemoveImport
import miragefairy2024.client.migration.renderItemDecorations__MIGRATION2612_886_ReplaceMethod // MIGRATION2612_886_RemoveImport
import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.ItemView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor // MIGRATION2612_868_ReplaceImport net.minecraft.client.gui.GuiGraphicsExtractor

object ItemViewRenderer : ViewRenderer<ItemView, Unit> {
    override fun createState(view: ItemView) = Unit

    override fun getRenderOverflow(view: ItemView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: ItemView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        graphics.renderFakeItem__MIGRATION2612_886_ReplaceMethod(view.itemStack, bounds.x, bounds.y)
        if (view.showDecorations) graphics.renderItemDecorations__MIGRATION2612_886_ReplaceMethod(Minecraft.getInstance().font, view.itemStack, bounds.x, bounds.y)
    }
}
