package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.rei.api.client.gui.widgets.WidgetWithBounds
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.util.toReiRectangle
import mirrg.kotlin.helium.Slot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.events.GuiEventListener

class ReiViewRendererWidget<V : PlaceableView, S>(private val renderer: ViewRenderer<V, S>, private val view: V, private val bounds2: IntRectangle) : WidgetWithBounds() {
    private val state = Slot(renderer.createState(view))
    private val boundsCache = bounds2.toReiRectangle()
    override fun getBounds() = boundsCache
    override fun children() = listOf<GuiEventListener>()
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean) = renderer.mouseClicked(view, state, bounds2, event.x().toInt(), event.y().toInt(), event.button())
    override fun keyPressed(event: KeyEvent) = renderer.keyPressed(view, state, bounds2, event.key(), event.scancode(), event.modifiers())
    override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) = renderer.render(view, state, bounds2, context, mouseX, mouseY, containsMouse(mouseX, mouseY), delta, false)
}
