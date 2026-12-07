package miragefairy2024.client.mod.recipeviewer.emi

import dev.emi.emi.api.widget.Bounds
import dev.emi.emi.api.widget.Widget
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.util.EventRegistry
import miragefairy2024.util.Remover
import miragefairy2024.util.fire
import miragefairy2024.util.removeOn
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent

class EmiContainerWidget : Widget() {

    private class WidgetSlot(val widget: Widget)

    private val widgetSlots = mutableListOf<WidgetSlot>()
    var widgets = listOf<Widget>()
        private set
    private var mousePosition: IntPoint? = null

    fun add(widget: Widget): Remover {
        val widgetSlot = WidgetSlot(widget)
        widgetSlots += widgetSlot
        widgets = widgetSlots.map { it.widget }
        return Remover {
            widgetSlots -= widgetSlot
            widgets = widgetSlots.map { it.widget }
        }
    }

    override fun getBounds(): Bounds {
        if (widgets.isEmpty()) return Bounds.EMPTY
        val xMin = widgets.minOfOrNull { it.bounds.x }!!
        val yMin = widgets.minOfOrNull { it.bounds.y }!!
        val xMax = widgets.maxOfOrNull { it.bounds.x + it.bounds.width }!!
        val yMax = widgets.maxOfOrNull { it.bounds.y + it.bounds.height }!!
        return Bounds(xMin, yMin, xMax - xMin, yMax - yMin)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(draw: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractRenderState(draw: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // キー押下には座標が渡されないので、EMI が描画時に渡すレシピ内の座標を覚えるのだ～🌱
        mousePosition = IntPoint(mouseX, mouseY)
        widgets.forEach {
            // MIGRATION2612_0 ----- DELETE START ----- //
            it.render(draw, mouseX, mouseY, delta)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            it.extractRenderState(draw, mouseX, mouseY, delta)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun getTooltip(mouseX: Int, mouseY: Int): List<ClientTooltipComponent?> {
        return widgets.flatMap {
            if (it.bounds.contains(mouseX, mouseY)) {
                it.getTooltip(mouseX, mouseY)
            } else {
                listOf()
            }
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, button: Int): Boolean {
        return widgets.toList().any {
            if (it.bounds.contains(mouseX, mouseY)) {
                it.mouseClicked(mouseX, mouseY, button)
            } else {
                false
            }
        }
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        val mousePosition = mousePosition ?: return false
        return widgets.toList().any {
            if (it.bounds.contains(mousePosition.x, mousePosition.y)) {
                it.keyPressed(keyCode, scanCode, modifiers)
            } else {
                false
            }
        }
    }

}

infix fun EmiContainerWidget.place(widget: Widget): ViewController {
    val onDetached = EventRegistry<() -> Unit>()
    this.add(widget).removeOn(onDetached)
    return object : ViewController {
        override fun setOffset(offset: IntPoint) = throw UnsupportedOperationException("EMI does not support changing view offsets")
        override fun detach() = onDetached.fire()
    }
}
