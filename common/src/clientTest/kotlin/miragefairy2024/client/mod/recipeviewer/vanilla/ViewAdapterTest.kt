package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.RenderingProxy
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.mod.recipeviewer.view.ViewPlacerRegistry
import miragefairy2024.mod.recipeviewer.views.FixedWidgetView
import miragefairy2024.mod.recipeviewer.views.XListView
import miragefairy2024.mod.recipeviewer.views.plusAssign
import miragefairy2024.util.Remover
import miragefairy2024.util.empty
import miragefairy2024.util.register
import miragefairy2024.util.text
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.Minecraft
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.Font
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractContainerWidget
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.junit.jupiter.api.AfterEach
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.junit.jupiter.api.BeforeEach
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Test
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.lwjgl.glfw.GLFW
import org.mockito.MockedStatic
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.mockito.Mockito
// MIGRATION2612_0 ----- DELETE START ----- //
import org.lwjgl.glfw.GLFW
// MIGRATION2612_0 ----- DELETE END ----- //

private fun ViewAdapter.pressKey(keyCode: Int) =
    // MIGRATION2612_0 ----- DELETE START ----- //
    this.keyPressed(keyCode, 0, 0)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    this.keyPressed(KeyEvent(keyCode, 0, 0))
    // MIGRATION2612_0 +++++ ADD END +++++ */

private val ADAPTER_RENDERING_PROXY: RenderingProxy = object : RenderingProxy {
    override fun calculateTextWidth(text: FormattedText) = throw UnsupportedOperationException()
    override fun calculateTextWidth(text: FormattedCharSequence) = throw UnsupportedOperationException()
    override fun getTextHeight() = throw UnsupportedOperationException()
    override fun wrapText(text: FormattedText, maxWidth: Int): List<FormattedCharSequence> = throw UnsupportedOperationException()
}

private class TestView(val interactive: Boolean, val beforeRender: (() -> Unit)? = null) : FixedWidgetView(IntPoint(10, 20))

// MIGRATION2612_0 ----- DELETE START ----- //
private class RecordingWidget(bounds: IntRectangle) : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, Component.empty()) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private class RecordingWidget(bounds: IntRectangle) : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    var onClick: () -> Unit = { }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val mouseX = event.x()
        val mouseY = event.y()
        val button = event.button()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!isMouseOver(mouseX, mouseY) || button != 0) return false
        onClick()
        return true
    }
}

private class AdapterFixture(vararg views: TestView) {
    val widgets = mutableListOf<RecordingWidget>()
    val interactiveWidgets = mutableListOf<AbstractWidget>()
    val renderableOnlyWidgets = mutableListOf<AbstractWidget>()
    val removers = mutableListOf<Remover>()
    var disposals = 0
    var removals = 0
    var closes = 0
    // MIGRATION2612_0 ----- DELETE START ----- //
    val screen: Screen = object : Screen(Component.empty()) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val screen: Screen = object : Screen(Mockito.mock(Minecraft::class.java), Mockito.mock(Font::class.java), text { empty() }) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        override fun children() = interactiveWidgets
        override fun onClose() {
            closes += 1
        }
    }.also {
        it.width = 100
        it.height = 100
    }
    private var imageWidth = 0
    private var imageHeight = 0
    val initializedSizes = mutableListOf<IntPoint>()
    val disposalsBeforeCreate = mutableListOf<Int>()
    var onDispose: () -> Unit = { }
    val host: ViewAdapterHost = object : ViewAdapterHost {
        override fun getScreen() = this@AdapterFixture.screen
        override fun canPlaceMenuSlots() = false
        override fun getRegionSizeX() = screen.width
        override fun getRegionSizeY() = screen.height
        override fun getUiOffset() = IntPoint(30, 40)
        override fun setUiSize(uiSize: IntPoint) {
            this@AdapterFixture.imageWidth = uiSize.x
            this@AdapterFixture.imageHeight = uiSize.y
        }

        override fun getRenderingProxy() = ADAPTER_RENDERING_PROXY
        private val viewPlacerRegistry = ViewPlacerRegistry<VanillaViewPlacerContext>().also {
            it.register(TestView::class.java) { context, view, bounds ->
                val widget = RecordingWidget(bounds)
                widgets += widget
                val remover = context.addRenderable(WidgetRegistration(widget, view.interactive) { RenderOverflow.UNBOUNDED })
                removers += remover
                val beforeRenderRemover = view.beforeRender?.let { listener ->
                    context.screenEventSource.onBeforeRender.register {
                        listener()
                    }
                }
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = widget.setPosition(offset.x, offset.y)
                    override fun detach() = throw UnsupportedOperationException()
                    override fun dispose() {
                        beforeRenderRemover?.remove()
                        disposals += 1
                        onDispose()
                    }
                }
            }
        }
        override fun getViewPlacerRegistry() = viewPlacerRegistry

        override fun createRootView(screenEventSource: ScreenEventSource): View {
            disposalsBeforeCreate += disposals
            return XListView().also { root ->
                views.forEach {
                    root += it
                }
            }
        }

        override fun init() {
            initializedSizes += IntPoint(imageWidth, imageHeight)
            interactiveWidgets.clear()
            renderableOnlyWidgets.clear()
            screen.focused = null
            screen.isDragging = false
        }

        override fun addRenderableWidget(widget: AbstractWidget): Remover {
            interactiveWidgets += widget
            return Remover {
                removals += 1
                interactiveWidgets.remove(widget)
                adapter.removeWidget(widget)
            }
        }

        override fun addRenderableOnly(widget: AbstractWidget): Remover {
            renderableOnlyWidgets += widget
            return Remover {
                removals += 1
                renderableOnlyWidgets.remove(widget)
                adapter.removeWidget(widget)
            }
        }
        override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?) = throw UnsupportedOperationException("Menu slots cannot be registered in this host")
    }
    val adapter = ViewAdapter(host)

    init {
        init()
    }

    fun init() = adapter.init()
}

class ViewAdapterTest {

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private lateinit var minecraftMock: MockedStatic<Minecraft>

    @BeforeEach
    fun mockMinecraft() {
        val minecraft = Mockito.mock(Minecraft::class.java)
        minecraftMock = Mockito.mockStatic(Minecraft::class.java)
        minecraftMock.`when`<Minecraft> { Minecraft.getInstance() }.thenReturn(minecraft)
    }

    @AfterEach
    fun closeMinecraftMock() {
        minecraftMock.close()
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    @Test
    fun `ホイールを未消費の背景から次の子へ渡し消費後は止めるのだ`() {
        val fixture = AdapterFixture()
        val calls = mutableListOf<String>()
        var consume = true
        fun widget(label: String, x: Int, handles: () -> Boolean): AbstractWidget {
            return object : AbstractWidget(x, 40, 20, 20, text { empty() }) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                // MIGRATION2612_0 +++++ ADD END +++++ */
                override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
                    Assertions.assertEquals(listOf(35.0, 45.0, 2.0, -3.0), listOf(mouseX, mouseY, scrollX, scrollY))
                    calls += label
                    return handles()
                }
            }
        }
        fixture.interactiveWidgets += widget("outside", 100) { true }
        fixture.interactiveWidgets += widget("background", 30) { false }
        fixture.interactiveWidgets += widget("scroll", 30) { consume }
        fixture.interactiveWidgets += widget("behind", 30) { false }
        try {
            Assertions.assertTrue(fixture.adapter.mouseScrolled(35.0, 45.0, 2.0, -3.0))
            Assertions.assertEquals(listOf("background", "scroll"), calls)
            calls.clear()
            consume = false
            Assertions.assertFalse(fixture.adapter.mouseScrolled(35.0, 45.0, 2.0, -3.0))
            Assertions.assertEquals(listOf("background", "scroll", "behind"), calls)
            calls.clear()
            fixture.adapter.removed()
            Assertions.assertFalse(fixture.adapter.mouseScrolled(35.0, 45.0, 2.0, -3.0))
            Assertions.assertTrue(calls.isEmpty())
        } finally {
            fixture.adapter.removed()
        }
    }

    @Test
    fun `複数行入力欄のキー消費と有効時の入力保護と無効なコンテナを検証するのだ`() {
        val fixture = AdapterFixture()
        val keys = mutableListOf<Int>()
        var consumeKeys = false
        // MIGRATION2612_0 ----- DELETE START ----- //
        val editBox: MultiLineEditBox = object : MultiLineEditBox(null, 0, 0, 100, 40, text { empty() }, text { empty() }) {
            override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
                keys += keyCode
                return consumeKeys
            }
        }
        val container: AbstractContainerWidget = object : AbstractContainerWidget(0, 0, 100, 100, text { empty() }) {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val editBox = Mockito.mock(MultiLineEditBox::class.java)
        Mockito.doAnswer { invocation ->
            keys += invocation.getArgument<KeyEvent>(0).key()
            consumeKeys
        }.`when`(editBox).keyPressed(Mockito.any())
        Mockito.`when`(editBox.isActive).thenCallRealMethod()
        Mockito.`when`(editBox.isFocused).thenCallRealMethod()
        Mockito.doCallRealMethod().`when`(editBox).isFocused = Mockito.anyBoolean()
        editBox.active = true
        editBox.visible = true
        val container: AbstractContainerWidget = object : AbstractContainerWidget(0, 0, 100, 100, text { empty() }, defaultSettings(1)) {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            override fun children() = listOf(editBox)
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun contentHeight() = height
            override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
            // MIGRATION2612_0 +++++ ADD END +++++ */
            override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
        }
        container.focused = editBox
        fixture.interactiveWidgets += container
        fixture.screen.focused = container
        try {
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_TAB))
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_TAB, 0, 0)))
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertEquals(listOf(GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_TAB, GLFW.GLFW_KEY_ESCAPE), keys)

            consumeKeys = true
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
            Assertions.assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_TAB))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
            Assertions.assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_TAB, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertEquals(listOf(GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_TAB), keys.takeLast(2))

            consumeKeys = false
            editBox.active = false
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            editBox.active = true
            editBox.visible = false
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            editBox.visible = true
            editBox.isFocused = false
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            editBox.isFocused = true
            keys.clear()
            container.active = false
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertTrue(keys.isEmpty())
            container.active = true
            fixture.screen.focused = null
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertTrue(keys.isEmpty())
        } finally {
            fixture.adapter.removed()
        }
    }

    @Test
    fun `Screen なしでホストの領域を使って配置と移動を行うのだ`() {
        val widgets = mutableListOf<RecordingWidget>()
        val renderableWidgets = mutableListOf<AbstractWidget>()
        var size = IntPoint.ZERO
        var disposals = 0
        val registry = ViewPlacerRegistry<VanillaViewPlacerContext>().also {
            it.register(TestView::class.java) { context, view, bounds ->
                val widget = RecordingWidget(bounds)
                widgets += widget
                context.addRenderable(WidgetRegistration(widget, view.interactive) { RenderOverflow.UNBOUNDED })
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = widget.setPosition(offset.x, offset.y)
                    override fun detach() = throw UnsupportedOperationException()
                    override fun dispose() {
                        disposals += 1
                    }
                }
            }
        }
        val rootView = XListView().also {
            it.sizingX = Sizing.FILL
            it.sizingY = Sizing.FILL
            it += TestView(true)
            it += TestView(false)
        }
        val adapter = ViewAdapter(object : ViewAdapterHost {
            override fun getRenderingProxy() = ADAPTER_RENDERING_PROXY
            override fun getViewPlacerRegistry() = registry
            override fun getScreen() = null
            override fun canPlaceMenuSlots() = false
            override fun getRegionSizeX() = 300
            override fun getRegionSizeY() = 80
            override fun createRootView(screenEventSource: ScreenEventSource) = rootView
            override fun getUiOffset() = IntPoint.ZERO
            override fun setUiSize(uiSize: IntPoint) = run { size = uiSize }
            override fun init() {
                renderableWidgets.clear()
            }
            override fun addRenderableWidget(widget: AbstractWidget): Remover {
                renderableWidgets += widget
                return Remover { renderableWidgets.remove(widget) }
            }
            override fun addRenderableOnly(widget: AbstractWidget) = addRenderableWidget(widget)
            override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?) = throw UnsupportedOperationException("Menu slots cannot be registered in this host")
        })
        adapter.init()
        assertEquals(IntPoint(300, 80), size)
        assertEquals(listOf(0, 10), widgets.map { it.x })
        assertFalse(adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertFalse(adapter.mouseDragged(0.0, 0.0, 0, 1.0, 1.0))
        assertFalse(adapter.mouseReleased(0.0, 0.0, 0))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val event = MouseButtonEvent(0.0, 0.0, MouseButtonInfo(0, 0))
        assertFalse(adapter.mouseDragged(event, 1.0, 1.0))
        assertFalse(adapter.mouseReleased(event))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        assertFalse(adapter.mouseClicked(0.0, 0.0) { false })
        adapter.removeWidget(widgets[0])

        adapter.setOffset(IntPoint(30, 40))

        assertEquals(listOf(30, 40), widgets.map { it.x })
        assertEquals(listOf(40, 40), widgets.map { it.y })
        adapter.removed()
        adapter.removed()
        assertEquals(2, disposals)
        assertThrows(IllegalStateException::class.java) { adapter.setOffset(IntPoint.ZERO) }
    }

    @Test
    fun `配置コンテキストからホストへスロット番号と矩形取得関数を中継するのだ`() {
        val contexts = mutableListOf<VanillaViewPlacerContext>()
        val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
        registry.register(TestView::class.java) { context, _, _ ->
            contexts += context
            object : ViewController {
                override fun setOffset(offset: IntPoint) = Unit
                override fun detach() = Unit
            }
        }
        val host: ViewAdapterHost = Mockito.mock(ViewAdapterHost::class.java)
        Mockito.`when`(host.getRenderingProxy()).thenReturn(ADAPTER_RENDERING_PROXY)
        Mockito.`when`(host.getViewPlacerRegistry()).thenReturn(registry)
        Mockito.`when`(host.createRootView(Mockito.any(ScreenEventSource::class.java) ?: ScreenEventSource())).thenReturn(TestView(false))
        Mockito.`when`(host.getUiOffset()).thenReturn(IntPoint.ZERO)
        Mockito.`when`(host.canPlaceMenuSlots()).thenReturn(true)
        val slotId = 3
        val clipBounds = { IntRectangle(10, 20, 30, 40) }
        val remover = Remover { }
        Mockito.`when`(host.registerMenuSlotPlacement(slotId, clipBounds)).thenReturn(remover)
        val adapter = ViewAdapter(host)
        adapter.init()
        try {
            Assertions.assertTrue(contexts.single().canPlaceMenuSlots)
            Assertions.assertSame(remover, contexts.single().registerMenuSlotPlacement(slotId, clipBounds))
            Mockito.verify(host).registerMenuSlotPlacement(slotId, clipBounds)
        } finally {
            adapter.removed()
        }
    }

    @Test
    fun `再初期化では旧配置を破棄して同じルート View を配置するのだ`() {
        val fixture = AdapterFixture(TestView(true))
        assertEquals(listOf(0), fixture.disposalsBeforeCreate)

        fixture.init()

        assertEquals(1, fixture.disposals)
        assertEquals(listOf(0), fixture.disposalsBeforeCreate)
        assertEquals(listOf(IntPoint(10, 20), IntPoint(10, 20)), fixture.initializedSizes)
        assertEquals(listOf(fixture.widgets[1]), fixture.interactiveWidgets)
        assertEquals(IntPoint(30, 40), IntPoint(fixture.widgets[1].x, fixture.widgets[1].y))
        fixture.adapter.removed()
    }

    @Test
    fun `再初期化と破棄で前の配置の描画前登録を解除するのだ`() {
        var calls = 0
        val fixture = AdapterFixture(TestView(true) { calls += 1 })
        val adapter = fixture.adapter

        adapter.beforeRender()
        assertEquals(1, calls)

        fixture.init()
        adapter.beforeRender()
        assertEquals(2, calls)

        adapter.removed()
        adapter.beforeRender()
        assertEquals(2, calls)
    }

    @Test
    fun `破棄の後始末から再入しても入力を消費しないのだ`() {
        val fixture = AdapterFixture(TestView(true))
        fixture.onDispose = {
            // MIGRATION2612_0 ----- DELETE START ----- //
            assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
            assertFalse(fixture.adapter.mouseDragged(10.0, 20.0, 0, 1.0, 2.0))
            assertFalse(fixture.adapter.mouseReleased(10.0, 20.0, 0))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
            assertFalse(fixture.adapter.mouseDragged(MouseButtonEvent(10.0, 20.0, MouseButtonInfo(0, 0)), 1.0, 2.0))
            assertFalse(fixture.adapter.mouseReleased(MouseButtonEvent(10.0, 20.0, MouseButtonInfo(0, 0))))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            assertThrows(IllegalStateException::class.java) { fixture.adapter.setOffset(IntPoint.ZERO) }
            fixture.adapter.removed()
        }

        fixture.adapter.removed()

        assertEquals(1, fixture.disposals)
    }

    @Test
    fun `ホストの Screen に配置し寸法と登録を維持して移動するのだ`() {
        val fixture = AdapterFixture(TestView(true), TestView(true))
        val adapter = fixture.adapter
        assertEquals(IntPoint(20, 20), fixture.initializedSizes.single())
        assertEquals(listOf(30, 40), fixture.widgets.map { it.x })

        adapter.setOffset(IntPoint(100, 200))

        assertEquals(listOf(100, 110), fixture.widgets.map { it.x })
        assertEquals(listOf(200, 200), fixture.widgets.map { it.y })
        assertEquals(fixture.widgets, fixture.interactiveWidgets)
        assertEquals(0, fixture.disposals)
        adapter.removed()
    }

    @Test
    fun `描画専用の子と入力を受け付ける子を指定された登録先へ渡すのだ`() {
        val fixture = AdapterFixture(TestView(false), TestView(true))
        assertEquals(listOf(fixture.widgets[0]), fixture.renderableOnlyWidgets)
        assertEquals(listOf(fixture.widgets[1]), fixture.interactiveWidgets)

        fixture.removers[0].remove()

        assertTrue(fixture.renderableOnlyWidgets.isEmpty())
        assertEquals(listOf(fixture.widgets[1]), fixture.interactiveWidgets)

        fixture.removers[1].remove()

        assertTrue(fixture.interactiveWidgets.isEmpty())
        assertEquals(2, fixture.removals)
        fixture.adapter.removed()
    }

    @Test
    fun `登録解除の呼び出しをホストの解除処理へ中継するのだ`() {
        val fixture = AdapterFixture(TestView(true))
        val remover = fixture.removers.single()
        assertEquals(1, fixture.widgets.size)
        assertEquals(0, fixture.removals)

        remover.remove()

        assertEquals(1, fixture.removals)

        remover.remove()

        assertEquals(2, fixture.removals)
        assertTrue(fixture.interactiveWidgets.isEmpty())
        fixture.adapter.removed()
    }

    @Test
    fun `削除された子のフォーカスとドラッグ状態をホストから解除するのだ`() {
        val fixture = AdapterFixture(TestView(true), TestView(true))
        fixture.screen.focused = fixture.widgets[0]
        fixture.screen.isDragging = true

        fixture.removers[0].remove()

        assertNull(fixture.screen.focused)
        assertFalse(fixture.screen.isDragging)
        assertEquals(listOf(fixture.widgets[1]), fixture.screen.children())
        fixture.adapter.removed()
    }

    @Test
    fun `クリック中に削除された子への再フォーカスをホストから解除するのだ`() {
        val fixture = AdapterFixture(TestView(true))
        fixture.widgets[0].onClick = { fixture.removers[0].remove() }

        assertTrue(fixture.adapter.mouseClicked(31.0, 41.0) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            fixture.screen.mouseClicked(31.0, 41.0, 0)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            fixture.screen.mouseClicked(MouseButtonEvent(31.0, 41.0, MouseButtonInfo(0, 0)), false)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        })

        assertNull(fixture.screen.focused)
        assertFalse(fixture.screen.isDragging)
        fixture.adapter.removed()
    }

    @Test
    fun `ホストの文字入力中は Escape と Tab 以外の未処理キーを消費するのだ`() {
        val fixture = AdapterFixture()
        // MIGRATION2612_0 ----- DELETE START ----- //
        val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 10, 20, Component.empty()) {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 10, 20, text { empty() }) {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            private var focused2 = false
            override fun setFocused(focused: Boolean) {
                focused2 = focused
            }
            override fun isFocused() = focused2
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int) = false
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun keyPressed(event: KeyEvent) = false
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        fixture.interactiveWidgets += editBox
        fixture.screen.focused = editBox

        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_TAB))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_TAB, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        editBox.setEditable(false)
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        fixture.adapter.removed()
    }

    @Test
    fun `入れ子の入力欄でも未処理の Escape と Tab 以外を消費するのだ`() {
        val fixture = AdapterFixture()
        var keyPresses = 0
        var consumeEscape = false
        val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 10, 20, text { empty() }) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun keyPressed(event: KeyEvent): Boolean {
                val keyCode = event.key()
                val scanCode = event.scancode()
                val modifiers = event.modifiers()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                keyPresses += 1
                return consumeEscape && keyCode == GLFW.GLFW_KEY_ESCAPE
            }
        }
        fun wrap(child: GuiEventListener): AbstractContainerWidget {
            // MIGRATION2612_0 ----- DELETE START ----- //
            return object : AbstractContainerWidget(0, 0, 100, 100, text { empty() }) {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return object : AbstractContainerWidget(0, 0, 100, 100, text { empty() }, defaultSettings(1)) {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                override fun children() = listOf(child)
                // MIGRATION2612_0 ----- DELETE START ----- //
                override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                override fun contentHeight() = height
                override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                // MIGRATION2612_0 +++++ ADD END +++++ */
                override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
            }.also {
                it.focused = child
            }
        }
        val container = wrap(wrap(editBox))
        fixture.interactiveWidgets += container
        fixture.screen.focused = container
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        assertEquals(1, keyPresses)
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_TAB))
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_TAB, 0, 0)))
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        consumeEscape = true
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        consumeEscape = false
        editBox.setEditable(false)
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        editBox.setEditable(true)
        container.active = false
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertFalse(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertFalse(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        fixture.adapter.removed()
    }

    @Test
    fun `入力欄が消費した Escape と Tab を Screen へ渡さないのだ`() {
        val fixture = AdapterFixture()
        val keys = mutableListOf<Int>()
        val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 10, 20, text { empty() }) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun keyPressed(event: KeyEvent): Boolean {
                val keyCode = event.key()
                val scanCode = event.scancode()
                val modifiers = event.modifiers()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                keys += keyCode
                return true
            }
        }
        fixture.interactiveWidgets += editBox
        fixture.screen.focused = editBox

        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_ESCAPE))
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_TAB))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_ESCAPE, 0, 0)))
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_TAB, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        assertEquals(listOf(GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_TAB), keys)
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.pressKey(GLFW.GLFW_KEY_E))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.keyPressed(KeyEvent(GLFW.GLFW_KEY_E, 0, 0)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        assertEquals(listOf(GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_TAB, GLFW.GLFW_KEY_E), keys)
        fixture.adapter.removed()
    }

    @Test
    fun `未処理の Tab は Screen で前後へ移動し Escape は閉じるが消費済みなら実行しないのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val fixture = AdapterFixture()
        val font: Font = Mockito.mock(Font::class.java)
        var consumeKeys = true
        val editBox: EditBox = object : EditBox(font, 10, 20, text { empty() }) {
            override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int) = consumeKeys
        }
        val nextEditBox = EditBox(font, 10, 50, text { empty() })
        val lastEditBox = EditBox(font, 10, 80, text { empty() })
        fixture.interactiveWidgets += listOf(editBox, nextEditBox, lastEditBox)
        fixture.screen.focused = editBox
        fun press(keyCode: Int, modifiers: Int) {
            Mockito.mockStatic(Screen::class.java).use { screenMock ->
                screenMock.`when`<Boolean> { Screen.hasShiftDown() }.thenReturn(modifiers and GLFW.GLFW_MOD_SHIFT != 0)
                if (!fixture.adapter.keyPressed(keyCode, 0, modifiers)) fixture.screen.keyPressed(keyCode, 0, modifiers)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Mockito.mockStatic(Screen::class.java).use { screenMock ->
            val fixture = AdapterFixture()
            var consumeKeys = true
            val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 10, 20, text { empty() }) {
                override fun keyPressed(event: KeyEvent) = consumeKeys
        // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        // MIGRATION2612_0 ----- DELETE START ----- //
        }
        try {
            press(GLFW.GLFW_KEY_TAB, 0)
            Assertions.assertSame(editBox, fixture.screen.focused)
            press(GLFW.GLFW_KEY_ESCAPE, 0)
            Assertions.assertEquals(0, fixture.closes)
        // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val nextEditBox = EditBox(Mockito.mock(Font::class.java), 10, 50, text { empty() })
            fixture.interactiveWidgets += editBox
            fixture.interactiveWidgets += nextEditBox
            fixture.screen.focused = editBox
            fun press(keyCode: Int) {
                if (!fixture.adapter.keyPressed(KeyEvent(keyCode, 0, 0))) fixture.screen.keyPressed(KeyEvent(keyCode, 0, 0))
            }
            try {
                press(GLFW.GLFW_KEY_TAB)
                Assertions.assertSame(editBox, fixture.screen.focused)
                press(GLFW.GLFW_KEY_ESCAPE)
                Assertions.assertEquals(0, fixture.closes)
            // MIGRATION2612_0 +++++ ADD END +++++ */

        // MIGRATION2612_0 ----- DELETE START ----- //
            consumeKeys = false
            press(GLFW.GLFW_KEY_TAB, 0)
            Assertions.assertSame(nextEditBox, fixture.screen.focused)
            press(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT)
            Assertions.assertSame(editBox, fixture.screen.focused)
            press(GLFW.GLFW_KEY_ESCAPE, 0)
            Assertions.assertEquals(1, fixture.closes)
        } finally {
            fixture.adapter.removed()
        // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
                consumeKeys = false
                press(GLFW.GLFW_KEY_TAB)
                Assertions.assertSame(nextEditBox, fixture.screen.focused)
                press(GLFW.GLFW_KEY_TAB)
                Assertions.assertSame(editBox, fixture.screen.focused)
                press(GLFW.GLFW_KEY_ESCAPE)
                Assertions.assertEquals(1, fixture.closes)
            } finally {
                fixture.adapter.removed()
            }
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `フォーカスが変わっても右ボタンの押下先へ領域外のドラッグと解放を届けるのだ`() {
        val fixture = AdapterFixture(TestView(true))
        var captured = true
        var drags = 0
        var releases = 0
        val widget: AbstractWidget = object : AbstractWidget(0, 0, 10, 10, text { empty() }), MouseCaptureContainer {
            override fun hasMouseCapture(button: Int) = captured && button == 1
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
            // MIGRATION2612_0 +++++ ADD END +++++ */
            override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
                val mouseX = event.x()
                val mouseY = event.y()
                val button = event.button()
            // MIGRATION2612_0 +++++ ADD END +++++ */
                drags += 1
                return true
            }

            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun mouseReleased(event: MouseButtonEvent): Boolean {
                val mouseX = event.x()
                val mouseY = event.y()
                val button = event.button()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                captured = false
                releases += 1
                return true
            }
        }
        fixture.interactiveWidgets += widget
        fixture.screen.focused = fixture.widgets[0]
        // MIGRATION2612_0 ----- DELETE START ----- //
        assertTrue(fixture.adapter.mouseDragged(-100.0, -100.0, 1, 1.0, 1.0))
        assertTrue(fixture.adapter.mouseReleased(-100.0, -100.0, 1))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertTrue(fixture.adapter.mouseDragged(MouseButtonEvent(-100.0, -100.0, MouseButtonInfo(1, 0)), 1.0, 1.0))
        assertTrue(fixture.adapter.mouseReleased(MouseButtonEvent(-100.0, -100.0, MouseButtonInfo(1, 0))))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        assertEquals(1, drags)
        assertEquals(1, releases)
        assertFalse(captured)
        fixture.adapter.removed()
    }

    @Test
    fun `破棄は一度だけ購読を解除しメニュースロットと同様に detach を要求しないのだ`() {
        val fixture = AdapterFixture(TestView(true))
        val adapter = fixture.adapter

        adapter.removed()
        adapter.removed()
        fixture.removers[0].remove()

        assertEquals(1, fixture.disposals)
        assertThrows(IllegalStateException::class.java) { adapter.setOffset(IntPoint.ZERO) }
    }
}

