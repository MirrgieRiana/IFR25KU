package miragefairy2024.client.mod.recipeviewer.vanilla

import dev.architectury.platform.Platform
import miragefairy2024.client.util.getActualFocused
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.RenderingProxy
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.mod.recipeviewer.view.ViewPlacerRegistry
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.util.Remover
import miragefairy2024.util.fire
import mirrg.kotlin.helium.CachingEvaluator
import mirrg.kotlin.java.hydrogen.orNull
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.lwjgl.glfw.GLFW

/** [miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter] から画面の機能を呼び出すためのインターフェースなのだ～🌱 */
interface ViewAdapterHost {

    fun getRenderingProxy(): RenderingProxy
    fun getViewPlacerRegistry(): ViewPlacerRegistry<VanillaViewPlacerContext>

    fun getScreen(): Screen?
    fun canPlaceMenuSlots(): Boolean
    fun getRegionSizeX(): Int
    fun getRegionSizeY(): Int

    fun createRootView(screenEventSource: ScreenEventSource): View

    fun getUiOffset(): IntPoint
    fun setUiSize(uiSize: IntPoint)

    fun init()

    fun <T> addWidget(widget: T): Remover? where T : GuiEventListener, T : NarratableEntry = null
    fun addRenderableWidget(widget: AbstractWidget): Remover
    fun addRenderableOnly(widget: AbstractWidget): Remover
    fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?): Remover

}

/**
 * View のサイズ計算と配置を登録先へ中継し、ホストの入力処理を補正するのだ～🌱
 * ホストを初期化するときは [miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter.init] を呼ぶのだ～🌱
 * 画面を持つホストでは、その呼び出しが正常に完了した直後に [miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter.opened] を呼ぶのだ～🌱
 * ホストが表示終了を通知できる場合は、最後の描画を終えてから [miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter.removed] を呼ぶのだ～🌱
 */
class ViewAdapter(val host: ViewAdapterHost) {

    private val screenEventSource = ScreenEventSource()
    private val rootViewCache = CachingEvaluator { host.createRootView(screenEventSource) }
    private var isInitialized = false
    private var isOpened = false
    private var viewController: ViewController? = null

    private class MouseClickSentinel : GuiEventListener, NarratableEntry {

        var clicked = false

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun mouseClicked(event: net.minecraft.client.input.MouseButtonEvent, doubleClick: Boolean): Boolean {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            clicked = true
            // true にすると、番兵がフォーカスを受け取っちゃう上に、スロット処理も飛ばされちゃうのだ～🌱
            return false
        }

        override fun isFocused() = false
        override fun setFocused(focused: Boolean) = Unit
        override fun isActive() = false
        override fun narrationPriority(): NarratableEntry.NarrationPriority = NarratableEntry.NarrationPriority.NONE
        override fun updateNarration(narrationElementOutput: NarrationElementOutput) = Unit

    }

    private val mouseClickSentinel = MouseClickSentinel()
    private var mouseClickSentinelRemover: Remover? = null

    /**
     * 表示中は同じルート View を使い、現在の寸法で各ウィジェットを配置してホストへ登録するのだ～🌱
     *
     * 再初期化時は、既存のウィジェットをホスト側で登録解除した後に呼び出さなければならないのだ～🌱
     */
    fun init() {
        disposePlacement()
        val rootView = rootViewCache.evaluate()
        rootView.initSizeCalculation(host.getRenderingProxy(), { host.getRegionSizeX() }, { host.getRegionSizeY() })
        host.setUiSize(rootView.evaluateActualSize())
        host.init()
        val context: VanillaViewPlacerContext = object : VanillaViewPlacerContext {
            override val origin = host.getUiOffset()
            override val canPlaceMenuSlots = host.canPlaceMenuSlots()
            override val screenEventSource = this@ViewAdapter.screenEventSource
            override fun addRenderable(registration: WidgetRegistration) = if (registration.interactive) host.addRenderableWidget(registration.widget) else host.addRenderableOnly(registration.widget)
            override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?) = host.registerMenuSlotPlacement(slotId, clipBounds)
        }
        viewController = rootView.attachTo(host.getUiOffset()) { view, bounds ->
            host.getViewPlacerRegistry().place(context, view, bounds)
        }
        isInitialized = true
    }

    /** 画面を持つホストでは、[miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter.init] が正常に完了した直後に呼び出さなければならないのだ～🌱 */
    fun opened() {
        if (!isOpened) {
            isOpened = true
            screenEventSource.onOpened.fire()
        }
    }

    /** このルートのウィジェットを描き始める前に呼ぶのだ～🌱 */
    fun beforeRender() {
        screenEventSource.onBeforeRender.fire()
    }

    /** ホストが tick するたびに呼ぶのだ～🌱 */
    fun tick() {
        screenEventSource.onTick.fire()
    }

    /** 子の相対位置・寸法・登録を維持して移動するのだ～🌱 */
    fun setOffset(offset: IntPoint) {
        val controller = checkNotNull(viewController) { "ViewAdapter has not been initialized or has been removed" }
        controller.setOffset(offset)
    }

    /** ルート View の保持を解除し、配置に伴うイベント登録などの後始末を行うのだ～🌱 */
    fun removed() {
        if (isOpened) {
            isOpened = false
            screenEventSource.onDisposing.fire()
        }
        rootViewCache.reset()
        disposePlacement()
    }

    private fun disposePlacement() {
        isInitialized = false
        removeMouseClickSentinel()
        val controller = viewController
        viewController = null
        if (controller != null) controller.dispose()
    }

    fun removeWidget(listener: GuiEventListener) {
        val screen = host.getScreen() ?: return
        if (screen.focused === listener && screen.children().none { it === listener }) {
            screen.focused = null
            screen.isDragging = false
        }
    }

    private fun removeMouseClickSentinel() {
        val remover = mouseClickSentinelRemover ?: return
        mouseClickSentinelRemover = null
        remover.remove()
    }

    fun beforeMouseClicked() {
        val screen = host.getScreen() ?: return
        mouseClickSentinel.clicked = false
        if (mouseClickSentinelRemover == null) {
            mouseClickSentinelRemover = host.addWidget(mouseClickSentinel)
        } else {
            if (screen.children().lastOrNull() !== mouseClickSentinel) {
                removeMouseClickSentinel()
                mouseClickSentinelRemover = host.addWidget(mouseClickSentinel)
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    fun mouseClicked(mouseX: Double, mouseY: Double) {
        updateFocusAfterMouseClick(mouseX, mouseY, mouseClickSentinel.clicked)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun mouseClicked(event: net.minecraft.client.input.MouseButtonEvent, doubleClick: Boolean, onClickOutsideChild: () -> Boolean): Boolean {
        val screen = host.getScreen() ?: return onClickOutsideChild()
        beforeMouseClicked()
        val mouseX = event.x()
        val mouseY = event.y()
        val child = screen.getChildAt(mouseX, mouseY).orNull
        val consumedByChild = child != null && child.mouseClicked(event, doubleClick)
        if (child != null && consumedByChild && child.shouldTakeFocusAfterInteraction()) {
            screen.focused = child
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) screen.isDragging = true
        }
        if (!consumedByChild) mouseClickSentinel.mouseClicked(event, doubleClick)
        // 子が見つかった時点で、バニラの親画面は後続のスロット処理へ進まないのだ～🌱
        val handled = child != null || onClickOutsideChild()
        updateFocusAfterMouseClick(mouseX, mouseY, mouseClickSentinel.clicked)
        return handled
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    private fun updateFocusAfterMouseClick(mouseX: Double, mouseY: Double, unconsumedByChild: Boolean) {
        val screen = host.getScreen() ?: return
        val focused = screen.focused ?: return

        // フォーカスされた子が除去済みの場合は、フォーカスを解除するのだ～🌱
        if (screen.children().none { it === focused }) {
            screen.focused = null
            screen.isDragging = false
            return
        }

        if (unconsumedByChild) {

            // クリックが発生した位置が実際にフォーカスされている要素の領域内だった場合はフォーカス解除を免除するのだ～🌱
            val hoveredActualFocused = focused.getActualFocused { container ->
                // クリックされた位置が親要素の範囲外なのだ～🌱
                if (container is AbstractWidget && !container.isMouseOver(mouseX, mouseY)) return@getActualFocused false
                // フォーカスされているのが親要素自身なのだ～🌱
                if (container.focused == null) return@getActualFocused true
                // クリックされた位置が親要素によってトリムされた範囲外なら、弾くのだ～🌱
                if (!container.getChildAt(mouseX, mouseY).isPresent) return@getActualFocused false
                true
            }
            if (hoveredActualFocused != null && hoveredActualFocused.isMouseOver(mouseX, mouseY)) return

            screen.clearFocus()
            screen.isDragging = false
        }

    }

    private fun getMouseCapture(screen: Screen, button: Int): GuiEventListener? {
        val focused = screen.focused
        if (focused is MouseCaptureContainer && focused.hasMouseCapture(button)) return focused
        return screen.children().firstOrNull { it is MouseCaptureContainer && it.hasMouseCapture(button) }
    }

    fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (!isInitialized) return false
        val screen = host.getScreen() ?: return false
        return screen.children().toList().any { child ->
            if (screen.children().none { it === child }) return@any false
            child.isMouseOver(mouseX, mouseY) && child.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
        }
    }

    /**
     * Fabric 以外ではフォーカスされた子へドラッグを中継するのだ～🌱
     * [miragefairy2024.client.mod.recipeviewer.vanilla.MouseCaptureContainer] が保持する押下先へは、プラットフォームによらず中継するのだ～🌱
     * それ以外の Fabric のドラッグ中継は、ホスト側の既存の入力経路に任せるのだ～🌱
     */
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        val button = event.button()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!isInitialized) return false
        val screen = host.getScreen() ?: return false
        val capture = getMouseCapture(screen, button)
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (capture != null) return capture.mouseDragged(mouseX, mouseY, button, dragX, dragY)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (capture != null) return capture.mouseDragged(event, dragX, dragY)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (Platform.isFabric()) return false
        val focused = screen.focused
        if (focused == null) return false
        if (button == 0 && screen.isDragging) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            return focused.mouseDragged(mouseX, mouseY, button, dragX, dragY)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return focused.mouseDragged(event, dragX, dragY)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        return false
    }

    // 押下先を保持する子を優先し、それ以外の解放は Fabric API または画面の既存経路へ渡すのだ～🌱
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun mouseReleased(event: MouseButtonEvent): Boolean {
        val mouseX = event.x()
        val mouseY = event.y()
        val button = event.button()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!isInitialized) return false
        val screen = host.getScreen() ?: return false
        val capture = getMouseCapture(screen, button)
        if (capture != null) {
            if (button == 0) screen.isDragging = false
            // MIGRATION2612_0 ----- DELETE START ----- //
            return capture.mouseReleased(mouseX, mouseY, button)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return capture.mouseReleased(event)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        if (Platform.isFabric()) return false
        // isDragging は左クリックでのみオンになるのだ～🌱
        if (button == 0 && screen.isDragging) {
            screen.isDragging = false
            val focused = screen.focused
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (focused != null) return focused.mouseReleased(mouseX, mouseY, button)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (focused != null) return focused.mouseReleased(event)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        val listener = screen.getChildAt(mouseX, mouseY).orNull ?: return false
        // MIGRATION2612_0 ----- DELETE START ----- //
        return listener.mouseReleased(mouseX, mouseY, button)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return listener.mouseReleased(event)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun keyPressed(event: KeyEvent): Boolean {
        val keyCode = event.key()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!isInitialized) return false
        val screen = host.getScreen() ?: return false
        val focused = screen.focused ?: return false
        val actualFocused = focused.getActualFocused { it !is AbstractWidget || it.isActive } ?: return false
        if (actualFocused is EditBox || actualFocused is MultiLineEditBox) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (focused.keyPressed(keyCode, scanCode, modifiers)) return true
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (focused.keyPressed(event)) return true
            // MIGRATION2612_0 +++++ ADD END +++++ */
            // 通常の文字入力は charTyped で処理されるため、keyPressed で未処理でもコンテナーのショートカットへ渡さないのだ～🌱
            if (keyCode != GLFW.GLFW_KEY_ESCAPE && keyCode != GLFW.GLFW_KEY_TAB) {
                if (actualFocused is EditBox && actualFocused.canConsumeInput()) return true
                if (actualFocused is MultiLineEditBox && actualFocused.isActive && actualFocused.isFocused) return true
            }
        }
        return false
    }

}
