package miragefairy2024.client.mod.recipeviewer.vanilla

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.systems.RenderSystem
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.mod.recipeviewer.view.RenderingProxy
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.mod.recipeviewer.view.ViewPlacer
import miragefairy2024.mod.recipeviewer.view.ViewPlacerRegistry
import miragefairy2024.mod.recipeviewer.view.register
import miragefairy2024.mod.recipeviewer.views.FixedView
import miragefairy2024.mod.recipeviewer.views.FixedWidgetView
import miragefairy2024.mod.recipeviewer.views.XScrollContainerView
import miragefairy2024.mod.recipeviewer.views.YListView
import miragefairy2024.mod.recipeviewer.views.YScrollContainerView
import miragefairy2024.mod.recipeviewer.views.YSpaceView
import miragefairy2024.mod.recipeviewer.views.plusAssign
import miragefairy2024.util.empty
import miragefairy2024.util.register
import miragefairy2024.util.text
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.lwjgl.glfw.GLFW
import org.mockito.Mockito

private class ScrollContainerTestView(size: IntPoint) : FixedWidgetView(size)

class VanillaScrollContainerViewWidgetTest {
    @Test
    fun `View の指定位置と操作結果を共有し購読を解除してから再配置するのだ`() {
        listOf(false, true).forEach { horizontal ->
            val view = if (horizontal) XScrollContainerView() else YScrollContainerView()
            val scrollOffsetValue = if (horizontal) (view as XScrollContainerView).scrollOffsetX else (view as YScrollContainerView).scrollOffsetY
            val placements = mutableListOf<MutableList<IntPoint>>()
            view += object : FixedView(IntPoint(300, 300)) {
                override fun attachTo(offset: IntPoint, viewPlacer: ViewPlacer<PlaceableView>): ViewController {
                    val offsets = mutableListOf(offset)
                    placements += offsets
                    return object : ViewController {
                        override fun setOffset(offset: IntPoint) {
                            offsets += offset
                        }
                        override fun detach() = Unit
                        override fun dispose() = Unit
                    }
                }
            }
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()

            fun attach(viewportLength: Int): VanillaScrollContainerViewWidget {
                view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { viewportLength }, { viewportLength })
                val bounds = IntRectangle(10, 20, viewportLength, viewportLength)
                return if (horizontal) VanillaXScrollContainerViewWidget(view as XScrollContainerView, bounds, context, registry) else VanillaYScrollContainerViewWidget(view as YScrollContainerView, bounds, context, registry)
            }

            scrollOffsetValue.value = 175.25
            val firstWidget = attach(100)
            var scrollInputs = 0
            val scrollInputRemover = view.onScrollInput.register {
                scrollInputs++
            }
            try {
                Assertions.assertEquals(if (horizontal) IntPoint(-165, 20) else IntPoint(10, -155), placements[0].last())
                Assertions.assertEquals(1, scrollOffsetValue.toList().size)
                scrollOffsetValue.value = -30.25
                Assertions.assertEquals(-30.25, scrollOffsetValue.value)
                Assertions.assertEquals(if (horizontal) IntPoint(40, 20) else IntPoint(10, 50), placements[0].last())
                scrollOffsetValue.value = 230.75
                Assertions.assertEquals(230.75, scrollOffsetValue.value)
                Assertions.assertEquals(if (horizontal) IntPoint(-221, 20) else IntPoint(10, -211), placements[0].last())
                Assertions.assertTrue(firstWidget.mouseScrolled(50.0, 50.0, 0.0, 1.0))
                Assertions.assertEquals(215.75, scrollOffsetValue.value)
                Assertions.assertEquals(1, scrollInputs)
                val previous = FocusNavigationEvent.TabNavigation(false)
                val focusPath = checkNotNull(firstWidget.nextFocusPath(previous))
                focusPath.applyFocus(true)
                Assertions.assertTrue(firstWidget.isFocused)
                Assertions.assertNull(firstWidget.focused)
                Assertions.assertNull(firstWidget.nextFocusPath(previous))
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(firstWidget.keyPressed(GLFW.GLFW_KEY_HOME, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(firstWidget.keyPressed(KeyEvent(GLFW.GLFW_KEY_HOME, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(0.0, scrollOffsetValue.value)
                Assertions.assertEquals(2, scrollInputs)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(firstWidget.keyPressed(GLFW.GLFW_KEY_END, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(firstWidget.keyPressed(KeyEvent(GLFW.GLFW_KEY_END, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(200.0, scrollOffsetValue.value)
                Assertions.assertEquals(3, scrollInputs)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(firstWidget.keyPressed(GLFW.GLFW_KEY_END, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertFalse(firstWidget.keyPressed(KeyEvent(GLFW.GLFW_KEY_END, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(4, scrollInputs)
                Assertions.assertFalse(firstWidget.mouseScrolled(50.0, 50.0, 0.0, -1.0))
                Assertions.assertEquals(5, scrollInputs)
                Assertions.assertFalse(firstWidget.mouseScrolled(50.0, 50.0, 0.0, 0.0))
                Assertions.assertEquals(5, scrollInputs)
            } finally {
                scrollInputRemover.remove()
                firstWidget.dispose()
                firstWidget.detach()
            }
            Assertions.assertTrue(scrollOffsetValue.toList().isEmpty())
            val previousOffsets = placements[0].toList()

            val secondWidget = attach(200)
            try {
                Assertions.assertEquals(200.0, scrollOffsetValue.value)
                Assertions.assertEquals(if (horizontal) IntPoint(-190, 20) else IntPoint(10, -180), placements[1].last())
                Assertions.assertEquals(1, scrollOffsetValue.toList().size)
                scrollOffsetValue.value = 25.75
                Assertions.assertEquals(if (horizontal) IntPoint(-16, 20) else IntPoint(10, -6), placements[1].last())
                Assertions.assertEquals(previousOffsets, placements[0])
            } finally {
                secondWidget.dispose()
                secondWidget.detach()
            }
            Assertions.assertEquals(25.75, scrollOffsetValue.value)
            Assertions.assertTrue(scrollOffsetValue.toList().isEmpty())
        }
    }

    @Test
    fun `バーを削除した領域でも子のクリックとスクロールと破棄を中継するのだ`() {
        listOf(false, true).forEach { horizontal ->
            GuiTestEnvironment().use { environment ->
                val view = if (horizontal) XScrollContainerView() else YScrollContainerView()
                view += ScrollContainerTestView(IntPoint(300, 300))
                view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 100 }, { 100 })
                val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
                Mockito.`when`(context.origin).thenReturn(IntPoint.ZERO)
                val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
                lateinit var child: AbstractWidget
                var disposed = false
                var releasedInput: Triple<Double, Double, Int>? = null
                registry.register { childContext, _: ScrollContainerTestView, bounds ->
                    child = object : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                        // MIGRATION2612_0 ----- DELETE END ----- //
                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                        override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                        // MIGRATION2612_0 +++++ ADD END +++++ */
                        override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int) = button == 0 && isMouseOver(mouseX, mouseY)
                        override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
                        // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                        override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean) = event.button() == 0 && isMouseOver(event.x(), event.y())
                        override fun mouseReleased(event: MouseButtonEvent): Boolean {
                val mouseX = event.x()
                val mouseY = event.y()
                val button = event.button()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                            releasedInput = Triple(mouseX, mouseY, button)
                            return false
                        }
                    }
                    val remover = childContext.addRenderable(WidgetRegistration(child, true) { RenderOverflow.UNBOUNDED })
                    object : ViewController {
                        override fun setOffset(offset: IntPoint) = child.setPosition(offset.x, offset.y)
                        override fun detach() = remover.remove()
                        override fun dispose() {
                            disposed = true
                        }
                    }
                }
                val bounds = IntRectangle(10, 20, 100, 100)
                val widget = if (horizontal) VanillaXScrollContainerViewWidget(view as XScrollContainerView, bounds, context, registry) else VanillaYScrollContainerViewWidget(view as YScrollContainerView, bounds, context, registry)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.mouseClicked(109.0, 119.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.mouseClicked(MouseButtonEvent(109.0, 119.0, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertSame(child, widget.focused)
                Assertions.assertNull(releasedInput)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.mouseReleased(109.0, 119.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.mouseReleased(MouseButtonEvent(109.0, 119.0, MouseButtonInfo(0, 0))))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(Triple(109.0, 119.0, 0), releasedInput)
                Assertions.assertTrue(widget.mouseScrolled(109.0, 119.0, 0.0, -1.0))
                Assertions.assertEquals(if (horizontal) IntPoint(-5, 20) else IntPoint(10, 5), IntPoint(child.x, child.y))
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 109, 119, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 109, 119, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(environment.fills.isEmpty())
                widget.dispose()
                Assertions.assertTrue(disposed)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(widget.mouseClicked(109.0, 119.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(109.0, 119.0, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }

    @Test
    fun `描画範囲が表示領域に届くかを辺ごとに判定するのだ`() {
        GuiTestEnvironment().use { environment ->
            val cases = listOf(
                Triple(IntPoint(0, 25), RenderOverflow.NONE, false),
                Triple(IntPoint(-1, 25), RenderOverflow(0, 1, 0, 0), false),
                Triple(IntPoint(0, 25), RenderOverflow(0, 1, 0, 0), true),
                Triple(IntPoint(-100, 25), RenderOverflow(0, Int.MAX_VALUE, 0, 0), true),
                Triple(IntPoint(100, 25), RenderOverflow(Int.MAX_VALUE, 0, 0, 0), true),
                Triple(IntPoint(15, -100), RenderOverflow(0, 0, 0, Int.MAX_VALUE), true),
                Triple(IntPoint(15, 100), RenderOverflow(0, 0, Int.MAX_VALUE, 0), true),
                Triple(IntPoint(-100, 10), RenderOverflow(0, Int.MAX_VALUE, 0, 0), false),
                Triple(IntPoint(30, 25), RenderOverflow(0, Int.MAX_VALUE, 0, 0), false),
                Triple(IntPoint(100, 100), RenderOverflow.UNBOUNDED, true),
            )
            val view = YScrollContainerView()
            view += YListView().also { listView ->
                cases.forEach {
                    listView += ScrollContainerTestView(IntPoint(10, 10))
                }
            }
            view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 20 }, { 20 })
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            Mockito.`when`(context.origin).thenReturn(IntPoint.ZERO)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
            val children = mutableListOf<AbstractWidget>()
            val renderedChildren = mutableListOf<Int>()
            val renderOverflows = cases.map { it.second }.toMutableList()
            registry.register { childContext, _: ScrollContainerTestView, bounds ->
                val index = children.size
                val child = object : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                        renderedChildren += index
                    }

                    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                }
                children += child
                val remover = childContext.addRenderable(WidgetRegistration(child, true) { renderOverflows[index] })
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = child.setPosition(offset.x, offset.y)
                    override fun detach() = remover.remove()
                }
            }
            val widget = VanillaYScrollContainerViewWidget(view, IntRectangle(10, 20, 20, 20), context, registry)
            try {
                children.zip(cases).forEach { (child, case) ->
                    child.setPosition(case.first.x, case.first.y)
                }
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(cases.mapIndexedNotNull { index, case -> if (case.third) index else null }, renderedChildren)

                val child = children.first()
                child.setPosition(10, 20)
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(child.isHovered)

                renderedChildren.clear()
                child.setPosition(0, 25)
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(0 in renderedChildren)
                Assertions.assertFalse(child.isHovered)

                renderedChildren.clear()
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertFalse(0 in renderedChildren)

                renderedChildren.clear()
                renderOverflows[0] = RenderOverflow(0, 1, 0, 0)
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 12, 22, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(0 in renderedChildren)
            } finally {
                widget.dispose()
                widget.detach()
            }
        }
    }

    @Test
    fun `描画範囲とホバー状態に応じて子の描画を省くのだ`() {
        GuiTestEnvironment().use { environment ->
            val view = YScrollContainerView()
            view += YListView().also { listView ->
                repeat(4) {
                    listView += ScrollContainerTestView(IntPoint(20, 10))
                }
            }
            view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 20 }, { 20 })
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            Mockito.`when`(context.origin).thenReturn(IntPoint.ZERO)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
            val renderedChildren = mutableListOf<Int>()
            val children = mutableListOf<AbstractWidget>()
            registry.register { childContext, _: ScrollContainerTestView, bounds ->
                val index = children.size
                val child = object : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                        renderedChildren += index
                    }

                    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                }
                children += child
                val remover = when (index) {
                    0 -> childContext.addRenderable(WidgetRegistration(child, true) { RenderOverflow(0, 0, 0, 1) })
                    1 -> childContext.addRenderable(WidgetRegistration(child, false) { RenderOverflow.NONE })
                    2 -> childContext.addRenderable(WidgetRegistration(child, true) { RenderOverflow.NONE })
                    else -> childContext.addRenderable(WidgetRegistration(child, false) { RenderOverflow.UNBOUNDED })
                }
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = child.setPosition(offset.x, offset.y)
                    override fun detach() = remover.remove()
                }
            }
            val widget = VanillaYScrollContainerViewWidget(view, IntRectangle(10, 20, 20, 20), context, registry)
            try {
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(listOf(0, 1, 3), renderedChildren)

                renderedChildren.clear()
                view.scrollOffsetY.value = 10.0
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(listOf(0, 1, 2, 3), renderedChildren)

                renderedChildren.clear()
                view.scrollOffsetY.value = 11.0
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(environment.graphics, 0, 0, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(listOf(1, 2, 3), renderedChildren)

                listOf(IntPoint(0, 20), IntPoint(20, 0)).forEach { size ->
                    widget.setSize(20, 20)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    widget.render(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    widget.extractRenderState(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    Assertions.assertTrue(children[2].isHovered)

                    renderedChildren.clear()
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    environment.renderSystem.clearInvocations()
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    environment.scissors.clear()
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    widget.setSize(size.x, size.y)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    widget.render(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    widget.extractRenderState(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    Assertions.assertEquals(listOf(2), renderedChildren)
                    Assertions.assertFalse(children[2].isHovered)

                    renderedChildren.clear()
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    widget.render(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    widget.extractRenderState(environment.graphics, 10, 30, 0.0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    Assertions.assertTrue(renderedChildren.isEmpty())
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    environment.renderSystem.verify({
                        RenderSystem.enableScissor(10, 280 - size.y, size.x, size.y)
                    }, Mockito.times(2))
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    Assertions.assertEquals(2, environment.scissors.count { it == IntRectangle(10, 20, size.x, size.y) })
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                }
            } finally {
                widget.dispose()
                widget.detach()
            }
        }
    }

    @Test
    fun `表示領域が広がったあとは範囲外の位置から少しずつ戻れるのだ`() {
        listOf(false, true).forEach { horizontal ->
            val offsets = mutableListOf<IntPoint>()
            val view = if (horizontal) XScrollContainerView() else YScrollContainerView()
            view += object : FixedView(IntPoint(300, 300)) {
                override fun attachTo(offset: IntPoint, viewPlacer: ViewPlacer<PlaceableView>): ViewController {
                    return object : ViewController {
                        override fun setOffset(offset: IntPoint) {
                            offsets += offset
                        }
                        override fun detach() = Unit
                        override fun dispose() = Unit
                    }
                }
            }
            view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 100 }, { 100 })
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
            val bounds = IntRectangle(10, 20, 100, 100)
            val widget = if (horizontal) VanillaXScrollContainerViewWidget(view as XScrollContainerView, bounds, context, registry) else VanillaYScrollContainerViewWidget(view as YScrollContainerView, bounds, context, registry)
            try {
                widget.isFocused = true
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.keyPressed(GLFW.GLFW_KEY_END, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.keyPressed(KeyEvent(GLFW.GLFW_KEY_END, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                widget.setSize(300, 300)
                Assertions.assertEquals(listOf(if (horizontal) IntPoint(-190, 20) else IntPoint(10, -180)), offsets)
                Assertions.assertFalse(widget.mouseScrolled(50.0, 50.0, 0.0, -1.0))
                Assertions.assertEquals(1, offsets.size)
                Assertions.assertTrue(widget.mouseScrolled(50.0, 50.0, 0.0, 1.0))
                Assertions.assertEquals(if (horizontal) IntPoint(-175, 20) else IntPoint(10, -165), offsets.last())
                val backwardKey = if (horizontal) GLFW.GLFW_KEY_LEFT else GLFW.GLFW_KEY_UP
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.keyPressed(backwardKey, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.keyPressed(KeyEvent(backwardKey, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(if (horizontal) IntPoint(-160, 20) else IntPoint(10, -150), offsets.last())
            } finally {
                widget.dispose()
                widget.detach()
            }
        }
    }

    @Test
    fun `初期フォーカスでは子を選び候補がなければ領域本体を選ばないのだ`() {
        GuiTestEnvironment().use {
            val view = YScrollContainerView()
            view += YListView().also {
                it += YSpaceView(120)
                it += ScrollContainerTestView(IntPoint(20, 20))
            }
            view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 100 }, { 60 })
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            Mockito.`when`(context.origin).thenReturn(IntPoint.ZERO)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
            registry.register { childContext, _: ScrollContainerTestView, bounds ->
                val child = object : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                }
                val remover = childContext.addRenderable(WidgetRegistration(child, true) { RenderOverflow.UNBOUNDED })
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = child.setPosition(offset.x, offset.y)
                    override fun detach() = remover.remove()
                }
            }
            val widget = VanillaYScrollContainerViewWidget(view, IntRectangle(10, 20, 100, 60), context, registry)
            val child = widget.children().single()
            val screen = object : Screen(text { empty() }) {
                override fun children() = listOf(widget)
                fun focusScrollContainerInitially() = setInitialFocus(widget)
            }

            try {
                child.active = false
                screen.focusScrollContainerInitially()
                Assertions.assertNull(screen.focused)
                Assertions.assertFalse(widget.isFocused)

                child.active = true
                screen.focusScrollContainerInitially()
                Assertions.assertSame(widget, screen.focused)
                Assertions.assertSame(child, widget.focused)
                Assertions.assertTrue(child.isFocused)
                Assertions.assertEquals(80.0, view.scrollOffsetY.value)
            } finally {
                screen.clearFocus()
                widget.dispose()
                widget.detach()
            }
        }
    }

    @Test
    fun `Tab の両方向で子と領域本体に止まり子が収まる分だけスクロールするのだ`() {
        GuiTestEnvironment().use {
            val view = YScrollContainerView()
            view += YListView().also {
                it += YSpaceView(220)
                it += ScrollContainerTestView(IntPoint(20, 20))
                it += YSpaceView(10)
                it += ScrollContainerTestView(IntPoint(20, 20))
                it += YSpaceView(30)
            }
            view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 100 }, { 70 })
            val context: VanillaViewPlacerContext = Mockito.mock(VanillaViewPlacerContext::class.java)
            Mockito.`when`(context.origin).thenReturn(IntPoint.ZERO)
            val registry = ViewPlacerRegistry<VanillaViewPlacerContext>()
            val children = mutableListOf<AbstractWidget>()
            registry.register { childContext, _: ScrollContainerTestView, bounds ->
                val child: AbstractWidget = object : AbstractWidget(bounds.x, bounds.y, bounds.sizeX, bounds.sizeY, text { empty() }) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) = Unit
                }
                children += child
                val remover = childContext.addRenderable(WidgetRegistration(child, true) { RenderOverflow.UNBOUNDED })
                object : ViewController {
                    override fun setOffset(offset: IntPoint) = child.setPosition(offset.x, offset.y)
                    override fun detach() = remover.remove()
                    override fun dispose() = Unit
                }
            }
            val widget = VanillaYScrollContainerViewWidget(view, IntRectangle(10, 20, 100, 70), context, registry)
            val screen = object : Screen(text { empty() }) {
                override fun children() = listOf(widget)
            }
            try {
                val next = FocusNavigationEvent.TabNavigation(true)
                val previous = FocusNavigationEvent.TabNavigation(false)

                fun moveFocus(event: FocusNavigationEvent.TabNavigation) {
                    val path = checkNotNull(screen.nextFocusPath(event))
                    screen.clearFocus()
                    path.applyFocus(true)
                    Assertions.assertSame(widget, screen.focused)
                    Assertions.assertTrue(widget.isFocused)
                }

                moveFocus(next)
                Assertions.assertNull(widget.focused)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.keyPressed(GLFW.GLFW_KEY_END, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.keyPressed(KeyEvent(GLFW.GLFW_KEY_END, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                widget.setHeight(100)
                Assertions.assertEquals(listOf(10, 40), children.map { it.y })

                moveFocus(next)
                Assertions.assertSame(children[0], widget.focused)
                Assertions.assertTrue(children[0].isFocused)
                Assertions.assertEquals(listOf(20, 50), children.map { it.y })

                moveFocus(next)
                Assertions.assertSame(children[1], widget.focused)
                Assertions.assertTrue(children[1].isFocused)
                Assertions.assertEquals(listOf(20, 50), children.map { it.y })
                Assertions.assertNull(screen.nextFocusPath(next))
                screen.clearFocus()

                moveFocus(previous)
                Assertions.assertSame(children[1], widget.focused)
                moveFocus(previous)
                Assertions.assertSame(children[0], widget.focused)
                moveFocus(previous)
                Assertions.assertNull(widget.focused)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(screen.keyPressed(GLFW.GLFW_KEY_UP, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(screen.keyPressed(KeyEvent(GLFW.GLFW_KEY_UP, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertNull(screen.nextFocusPath(previous))
            } finally {
                widget.dispose()
                widget.detach()
            }
        }
    }
}
