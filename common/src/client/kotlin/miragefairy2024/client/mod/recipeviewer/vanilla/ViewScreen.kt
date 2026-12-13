package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.client.mixins.api.ChildMouseClickListener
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
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW

/** 中身を View のツリーで構築する画面なのだ～🌱 */
abstract class ViewScreen(title: Component) : Screen(title), ChildMouseClickListener {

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

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        viewAdapter.beforeRender()
        // MIGRATION2612_0 ----- DELETE START ----- //
        super.render(graphics, mouseX, mouseY, partialTick)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun removed() {
        viewAdapter.removed()
        super.removed()
    }

    override fun removeWidget(listener: GuiEventListener) {
        super.removeWidget(listener)
        viewAdapter.removeWidget(listener)
    }

    override fun `mirageFairy2024$onChildMouseClickConsumed`() = viewAdapter.onChildMouseClickConsumed()

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val mouseX = event.x()
        val mouseY = event.y()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return viewAdapter.mouseClicked(mouseX, mouseY) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            super.mouseClicked(mouseX, mouseY, button)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            super.mouseClicked(event, doubleClick)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
        if (viewAdapter.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
        if (viewAdapter.mouseDragged(event, dx, dy)) return true
        return super.mouseDragged(event, dx, dy)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (viewAdapter.mouseReleased(mouseX, mouseY, button)) return true
        return super.mouseReleased(mouseX, mouseY, button)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (viewAdapter.mouseReleased(event)) return true
        return super.mouseReleased(event)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return viewAdapter.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        when (keyCode) {
            GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> return super.keyPressed(keyCode, scanCode, modifiers)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyPressed(event: KeyEvent): Boolean {
        val keyCode = event.key()
        when (keyCode) {
            GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> return super.keyPressed(event)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    // MIGRATION2612_0 ----- DELETE START ----- //
        if (viewAdapter.keyPressed(keyCode, scanCode, modifiers)) return true
        return super.keyPressed(keyCode, scanCode, modifiers)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (viewAdapter.keyPressed(event)) return true
        return super.keyPressed(event)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

}
