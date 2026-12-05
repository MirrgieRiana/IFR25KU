package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.client.util.drawScrollingString
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.TextView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */

object TextViewRenderer : ViewRenderer<TextView, Unit> {

    private val startNanoTime by lazy { System.nanoTime() }

    override fun createState(view: TextView) = Unit

    override fun getRenderOverflow(view: TextView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: TextView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        val font = Minecraft.getInstance().font
        val color = view.color.lightModeArgb
        if (view.scroll && font.width(view.text.value) > view.evaluateActualSizeX()) {
            graphics.drawScrollingString(
                font,
                view.text.value,
                bounds.x,
                bounds.x + view.evaluateActualSizeX(),
                bounds.y,
                startNanoTime,
                30.0,
                7.0,
                color,
                view.shadow,
            )
        } else {
            val x = when (view.alignmentX) {
                Alignment.START -> bounds.x
                Alignment.CENTER -> bounds.x + view.evaluateActualSizeX() / 2 - font.width(view.text.value) / 2
                Alignment.END -> bounds.x + view.evaluateActualSizeX() - font.width(view.text.value)
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.drawString(
                font,
                view.text.value,
                x,
                bounds.y,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.text(
                font,
                view.text.value,
                x,
                bounds.y,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

}
