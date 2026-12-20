package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.math.Point
/* MIGRATION2612_0 +++++ ADD START +++++ //
import me.shedaniel.rei.api.client.gui.compat.GuiGraphics
// MIGRATION2612_0 +++++ ADD END +++++ */
import me.shedaniel.rei.api.client.gui.widgets.Widget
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
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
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

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return widgets.toList().any {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (it.containsMouse(mouseX, mouseY)) {
                it.mouseClicked(mouseX, mouseY, button)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (it.containsMouse(event.x(), event.y())) {
                it.mouseClicked(event, doubleClick)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            } else {
                false
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return widgets.toList().any {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (it.isDragging || it.containsMouse(mouseX, mouseY)) {
                it.mouseDragged(mouseX, mouseY, button, dragX, dragY)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (it.isDragging || it.containsMouse(event.x(), event.y())) {
                it.mouseDragged(event, dx, dy)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            } else {
                false
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseReleased(event: MouseButtonEvent): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return widgets.toList().any {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (it.isDragging || it.containsMouse(mouseX, mouseY)) {
                it.mouseReleased(mouseX, mouseY, button)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (it.isDragging || it.containsMouse(event.x(), event.y())) {
                it.mouseReleased(event)
            // MIGRATION2612_0 +++++ ADD END +++++ */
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


    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyPressed(event: KeyEvent): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val mouse: Point = Widget.mouse()
        return widgets.toList().any {
            if (it.containsMouse(mouse)) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                it.keyPressed(keyCode, scanCode, modifiers)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                it.keyPressed(event)
                // MIGRATION2612_0 +++++ ADD END +++++ */
            } else {
                false
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyReleased(event: KeyEvent): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return widgets.toList().any {
            // MIGRATION2612_0 ----- DELETE START ----- //
            it.keyReleased(keyCode, scanCode, modifiers)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            it.keyReleased(event)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun charTyped(event: CharacterEvent): Boolean {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return widgets.toList().any {
            // MIGRATION2612_0 ----- DELETE START ----- //
            it.charTyped(codePoint, modifiers)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            it.charTyped(event)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }


    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        widgets.forEach {
            // MIGRATION2612_0 ----- DELETE START ----- //
            it.render(graphics, mouseX, mouseY, partialTick)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            it.extractRenderState(graphics, mouseX, mouseY, delta)
            // MIGRATION2612_0 +++++ ADD END +++++ */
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
