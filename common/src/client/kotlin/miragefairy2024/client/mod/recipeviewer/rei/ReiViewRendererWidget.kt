package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.rei.api.client.gui.widgets.WidgetWithBounds
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.util.toReiRectangle
import mirrg.kotlin.helium.Slot
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent

class ReiViewRendererWidget<V : PlaceableView, S>(private val renderer: ViewRenderer<V, S>, private val view: V, private val bounds2: IntRectangle) : WidgetWithBounds() {
    private val state = Slot(renderer.createState(view))
    private val boundsCache = bounds2.toReiRectangle()
    override fun getBounds() = boundsCache
    override fun children() = listOf<GuiEventListener>()
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean) = renderer.mouseClicked(view, state, bounds2, event.x().toInt(), event.y().toInt(), event.button())
    override fun keyPressed(event: KeyEvent) = renderer.keyPressed(view, state, bounds2, event.key(), event.scancode(), event.modifiers())
    override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) = renderer.render(view, state, bounds2, context, mouseX, mouseY, containsMouse(mouseX, mouseY), delta, false)
}
