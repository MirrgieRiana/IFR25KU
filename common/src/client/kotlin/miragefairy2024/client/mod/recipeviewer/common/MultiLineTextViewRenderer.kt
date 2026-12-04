package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.MultiLineTextView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */

object MultiLineTextViewRenderer : ViewRenderer<MultiLineTextView, Unit> {
    override fun createState(view: MultiLineTextView) = Unit

    override fun getRenderOverflow(view: MultiLineTextView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: MultiLineTextView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        val font = Minecraft.getInstance().font
        val color = view.color.lightModeArgb
        view.lines.evaluate().forEachIndexed { index, line ->
            val x = when (view.alignmentX) {
                Alignment.START -> bounds.x
                Alignment.CENTER -> bounds.x + view.evaluateActualSizeX() / 2 - font.width(line) / 2
                Alignment.END -> bounds.x + view.evaluateActualSizeX() - font.width(line)
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.drawString(
                font,
                line,
                x,
                bounds.y + (font.lineHeight + view.lineSpacing) * index,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.text(
                font,
                line,
                x,
                bounds.y + (font.lineHeight + view.lineSpacing) * index,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

}
