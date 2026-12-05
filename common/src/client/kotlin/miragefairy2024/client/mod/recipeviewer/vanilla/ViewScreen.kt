package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.client.mod.recipeviewer.renderingProxy
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.util.Remover
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.GuiEventListener
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.narration.NarratableEntry
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW

/** 中身を View のツリーで構築する画面なのだ～🌱 */
abstract class ViewScreen(title: Component) : Screen(title) {

    protected abstract fun createRootView(screenEventSource: ScreenEventSource): View

    private val viewAdapter = ViewAdapter(object : ViewAdapterHost {

        override fun getRenderingProxy() = renderingProxy
        override fun getViewPlacerRegistry() = VANILLA_VIEW_PLACER_REGISTRY

        override fun getScreen() = this@ViewScreen
        override fun canPlaceMenuSlots() = false
        override fun getRegionSizeX() = this@ViewScreen.width
        override fun getRegionSizeY() = this@ViewScreen.height

        override fun createRootView(screenEventSource: ScreenEventSource) = this@ViewScreen.createRootView(screenEventSource)

        override fun getUiOffset() = IntPoint.ZERO
        override fun setUiSize(uiSize: IntPoint) = Unit

        override fun init() = super@ViewScreen.init()

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun <T> addWidget(widget: T): Remover where T : GuiEventListener, T : NarratableEntry {
            this@ViewScreen.addWidget(widget)
            return Remover { this@ViewScreen.removeWidget(widget) }
        }
        // MIGRATION2612_0 ----- DELETE END ----- //

        override fun addRenderableWidget(widget: AbstractWidget): Remover {
            this@ViewScreen.addRenderableWidget(widget)
            return Remover { this@ViewScreen.removeWidget(widget) }
        }

        override fun addRenderableOnly(widget: AbstractWidget): Remover {
            this@ViewScreen.addRenderableOnly(widget)
            return Remover { this@ViewScreen.removeWidget(widget) }
        }

        override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?) = throw UnsupportedOperationException("Menu slots cannot be registered in this host")

    })

    override fun init() {
        viewAdapter.init()
        viewAdapter.opened()
    }

    override fun tick() {
        super.tick()
        viewAdapter.tick()
    }

    override fun render(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        viewAdapter.beforeRender()
        super.render(guiGraphics, mouseX, mouseY, partialTick)
    }

    override fun removed() {
        viewAdapter.removed()
        super.removed()
    }

    override fun removeWidget(listener: GuiEventListener) {
        super.removeWidget(listener)
        viewAdapter.removeWidget(listener)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        viewAdapter.beforeMouseClicked()
        val handled = super.mouseClicked(mouseX, mouseY, button)
        viewAdapter.mouseClicked(mouseX, mouseY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: net.minecraft.client.input.MouseButtonEvent, doubleClick: Boolean): Boolean {
        val handled = viewAdapter.mouseClicked(event, doubleClick) {
            super.mouseClicked(event, doubleClick)
        }
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return handled
    }

    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
        if (viewAdapter.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (viewAdapter.mouseReleased(mouseX, mouseY, button)) return true
        return super.mouseReleased(mouseX, mouseY, button)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return viewAdapter.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        when (keyCode) {
            GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> return super.keyPressed(keyCode, scanCode, modifiers)
        }
        if (viewAdapter.keyPressed(keyCode, scanCode, modifiers)) return true
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

}
