package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.math.Point
import me.shedaniel.rei.api.client.gui.compat.GuiGraphics
import me.shedaniel.rei.api.client.gui.widgets.Widget
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.util.EventRegistry
import miragefairy2024.util.Remover
import miragefairy2024.util.fire
import miragefairy2024.util.removeOn
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.core.RegistryAccess

// me.shedaniel.rei.impl.client.gui.widget.MergedWidget
class ReiContainerWidget(val registryAccess: RegistryAccess) : Widget() {

    private class WidgetSlot(val widget: Widget)

    private val widgetSlots = mutableListOf<WidgetSlot>()
    var widgets = listOf<Widget>()
        private set

    fun add(widget: Widget): Remover {
        val widgetSlot = WidgetSlot(widget)
        widgetSlots += widgetSlot
        widgets = widgetSlots.map { it.widget }
        return Remover {
            widgetSlots -= widgetSlot
            widgets = widgetSlots.map { it.widget }
        }
    }

    override fun children() = widgets


    override fun containsMouse(mouseX: Double, mouseY: Double): Boolean {
        return widgets.any {
            it.containsMouse(mouseX, mouseY)
        }
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        return widgets.toList().any {
            if (it.containsMouse(event.x(), event.y())) {
                it.mouseClicked(event, doubleClick)
            } else {
                false
            }
        }
    }

    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
        return widgets.toList().any {
            if (it.isDragging || it.containsMouse(event.x(), event.y())) {
                it.mouseDragged(event, dx, dy)
            } else {
                false
            }
        }
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        return widgets.toList().any {
            if (it.isDragging || it.containsMouse(event.x(), event.y())) {
                it.mouseReleased(event)
            } else {
                false
            }
        }
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return widgets.toList().any {
            if (it.containsMouse(mouseX, mouseY)) {
                it.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            } else {
                false
            }
        }
    }


    override fun keyPressed(event: KeyEvent): Boolean {
        val mouse: Point = Widget.mouse()
        return widgets.toList().any {
            if (it.containsMouse(mouse)) {
                it.keyPressed(event)
            } else {
                false
            }
        }
    }

    override fun keyReleased(event: KeyEvent): Boolean {
        return widgets.toList().any {
            it.keyReleased(event)
        }
    }

    override fun charTyped(event: CharacterEvent): Boolean {
        return widgets.toList().any {
            it.charTyped(event)
        }
    }


    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        widgets.forEach {
            it.extractRenderState(graphics, mouseX, mouseY, delta)
        }
    }

    override fun getZRenderingPriority(): Double {
        return widgets.maxOfOrNull {
            it.zRenderingPriority
        } ?: 0.0
    }

}

infix fun ReiContainerWidget.place(widget: Widget): ViewController {
    val onDetached = EventRegistry<() -> Unit>()
    this.add(widget).removeOn(onDetached)
    return object : ViewController {
        override fun setOffset(offset: IntPoint) = throw UnsupportedOperationException("REI does not support changing view offsets")
        override fun detach() = onDetached.fire()
    }
}
