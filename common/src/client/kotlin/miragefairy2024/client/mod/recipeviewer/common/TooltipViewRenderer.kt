package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.TooltipView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
// MIGRATION2612_0 +++++ ADD END +++++ */

object TooltipViewRenderer : ViewRenderer<TooltipView, Unit> {
    override fun createState(view: TooltipView) = Unit
    override fun render(view: TooltipView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        if (isHovered) {
            val tooltip = view.tooltipProvider(mouseX, mouseY)
            if (tooltip.isNotEmpty()) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                Minecraft.getInstance().screen?.setTooltipForNextRenderPass(tooltip.map { it.visualOrderText })
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val minecraft: Minecraft = Minecraft.getInstance()
                if (minecraft.screen != null) {
                    graphics.setTooltipForNextFrame(minecraft.font, tooltip.map { it.visualOrderText }, DefaultTooltipPositioner.INSTANCE, mouseX, mouseY, true)
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }
}
