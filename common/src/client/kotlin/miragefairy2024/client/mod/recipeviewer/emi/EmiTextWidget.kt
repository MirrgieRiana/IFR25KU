package miragefairy2024.client.mod.recipeviewer.emi

import dev.emi.emi.api.widget.Widget
import miragefairy2024.client.util.drawScrollingString
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.mod.recipeviewer.view.sized
import miragefairy2024.mod.recipeviewer.views.TextView
import miragefairy2024.util.toEmiBounds
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */

class EmiTextWidget(private val offset: IntPoint, private val view: TextView) : Widget() {

    private val emiBounds = offset.sized(view.evaluateActualSize()).toEmiBounds()
    override fun getBounds() = emiBounds

    private val startNanoTime by lazy { System.nanoTime() }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(draw: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractRenderState(draw: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val font = Minecraft.getInstance().font
        val color = view.color.lightModeArgb
        if (view.scroll && font.width(view.text.value) > view.evaluateActualSizeX()) {
            draw.drawScrollingString(
                font,
                view.text.value,
                offset.x,
                offset.x + view.evaluateActualSizeX(),
                offset.y,
                startNanoTime,
                30.0,
                7.0,
                color,
                view.shadow,
            )
        } else {
            val x = when (view.alignmentX) {
                Alignment.START -> offset.x
                Alignment.CENTER -> offset.x + view.evaluateActualSizeX() / 2 - font.width(view.text.value) / 2
                Alignment.END -> offset.x + view.evaluateActualSizeX() - font.width(view.text.value)
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            draw.drawString(
                font,
                view.text.value,
                x,
                offset.y,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            draw.text(
                font,
                view.text.value,
                x,
                offset.y,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

}
