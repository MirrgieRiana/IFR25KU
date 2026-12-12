package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.TooltipView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner

object TooltipViewRenderer : ViewRenderer<TooltipView, Unit> {
    override fun createState(view: TooltipView) = Unit
    override fun render(view: TooltipView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        if (isHovered) {
            val tooltip = view.tooltipProvider(mouseX, mouseY)
            if (tooltip.isNotEmpty()) {
                graphics.setTooltipForNextFrame(tooltip.map { it.visualOrderText }, mouseX, mouseY)
            }
        }
    }
}
