package miragefairy2024.client.mod.recipeviewer.rei

/* MIGRATION2612_0 +++++ ADD START +++++ //
import me.shedaniel.rei.api.client.gui.compat.GuiGraphics
// MIGRATION2612_0 +++++ ADD END +++++ */
import me.shedaniel.rei.api.client.gui.widgets.WidgetWithBounds
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.util.toReiRectangle
import mirrg.kotlin.helium.Slot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.client.gui.components.events.GuiEventListener
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */

class ReiViewRendererWidget<V : PlaceableView, S>(private val renderer: ViewRenderer<V, S>, private val view: V, private val bounds2: IntRectangle) : WidgetWithBounds() {
    private val state = Slot(renderer.createState(view))
    private val boundsCache = bounds2.toReiRectangle()
    override fun getBounds() = boundsCache
    override fun children() = listOf<GuiEventListener>()
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int) = renderer.mouseClicked(view, state, bounds2, mouseX.toInt(), mouseY.toInt(), button)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean) = renderer.mouseClicked(view, state, bounds2, event.x().toInt(), event.y().toInt(), event.button())
    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int) = renderer.keyPressed(view, state, bounds2, keyCode, scanCode, modifiers)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyPressed(event: KeyEvent) = renderer.keyPressed(view, state, bounds2, event.key(), event.scancode(), event.modifiers())
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) = renderer.render(view, state, bounds2, graphics, mouseX, mouseY, containsMouse(mouseX, mouseY), delta, false)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) = renderer.render(view, state, bounds2, graphics, mouseX, mouseY, containsMouse(mouseX, mouseY), delta, false)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
