package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.rei.api.client.REIRuntime
import me.shedaniel.rei.api.client.gui.widgets.WidgetWithBounds
import miragefairy2024.client.util.drawScrollingString
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.mod.recipeviewer.view.sized
import miragefairy2024.mod.recipeviewer.views.TextView
import miragefairy2024.util.toReiRectangle
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.events.GuiEventListener

class ReiTextWidget(private val offset: IntPoint, private val view: TextView) : WidgetWithBounds() {

    private val reiBounds = offset.sized(view.evaluateActualSize()).toReiRectangle()
    override fun getBounds() = reiBounds

    override fun children() = listOf<GuiEventListener>()

    private val startNanoTime by lazy { System.nanoTime() }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val graphics = guiGraphics
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val color = if (REIRuntime.getInstance().isDarkThemeEnabled) view.color.darkModeArgb else view.color.lightModeArgb
        if (view.scroll && font.width(view.text.value) > view.evaluateActualSizeX()) {
            graphics.drawScrollingString(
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
            graphics.drawString(
                font,
                view.text.value,
                x,
                offset.y,
                color,
                view.shadow,
            )
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.text(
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
