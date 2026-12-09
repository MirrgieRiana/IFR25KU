package miragefairy2024.client.mod.recipeviewer.vanilla

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.ClickableViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.FilledRectangleViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.ImageButtonViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.ImageViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.ItemViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.MultiLineTextViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.NinePatchImageViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.ProgressViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.TextViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.TooltipBackgroundViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.TooltipViewRenderer
import miragefairy2024.mod.NinePatchTextureCard
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.mod.recipeviewer.view.ViewTexture
import miragefairy2024.mod.recipeviewer.views.ClickableView
import miragefairy2024.mod.recipeviewer.views.FilledRectangleView
import miragefairy2024.mod.recipeviewer.views.FixedWidgetView
import miragefairy2024.mod.recipeviewer.views.ImageButtonView
import miragefairy2024.mod.recipeviewer.views.ImageView
import miragefairy2024.mod.recipeviewer.views.ItemView
import miragefairy2024.mod.recipeviewer.views.MultiLineTextView
import miragefairy2024.mod.recipeviewer.views.ProgressView
import miragefairy2024.mod.recipeviewer.views.TextView
import miragefairy2024.mod.recipeviewer.views.TooltipBackgroundView
import miragefairy2024.mod.recipeviewer.views.TooltipView
import miragefairy2024.mod.recipeviewer.views.createView
import miragefairy2024.util.empty
import miragefairy2024.util.invoke
import miragefairy2024.util.register
import miragefairy2024.util.text
import mirrg.kotlin.helium.Slot
import net.minecraft.SharedConstants
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.narration.ScreenNarrationCollector
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.gui.navigation.ScreenDirection
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.SoundManager
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.lwjgl.glfw.GLFW
import org.mockito.Mockito

private class RendererTestView : FixedWidgetView(IntPoint(100, 100))

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VanillaViewRendererWidgetTest {

    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    @Test
    fun `描画専用の View は Tab と矢印キーのフォーカス候補にしないのだ`() {
        fun <V : PlaceableView> check(view: V, renderer: ViewRenderer<V, Unit>) {
            val widget = VanillaViewRendererWidget(renderer, view, IntRectangle(10, 20, 100, 100))
            Assertions.assertNull(widget.nextFocusPath(FocusNavigationEvent.TabNavigation(true)))
            Assertions.assertNull(widget.nextFocusPath(FocusNavigationEvent.ArrowNavigation(ScreenDirection.DOWN)))
        }
        val textureId = Identifier.fromNamespaceAndPath("test", "background")
        val texture = ViewTexture(textureId, IntPoint(16, 16))
        check(TooltipBackgroundView(), TooltipBackgroundViewRenderer)
        check(FilledRectangleView(), FilledRectangleViewRenderer)
        check(NinePatchTextureCard.PANEL.createView(), NinePatchImageViewRenderer)
        check(ImageView(texture), ImageViewRenderer)
        check(ItemView(ItemStack.EMPTY), ItemViewRenderer)
        check(TextView(), TextViewRenderer)
        check(MultiLineTextView(), MultiLineTextViewRenderer)
        check(ProgressView(texture, texture), ProgressViewRenderer)
        check(TooltipView(), TooltipViewRenderer)
    }

    @Test
    fun `クリック可能な View のフォーカスを維持し無効な画像ボタンは候補にしないのだ`() {
        val bounds = IntRectangle(10, 20, 100, 100)
        val event = FocusNavigationEvent.TabNavigation(true)
        val clickableWidget = VanillaViewRendererWidget(ClickableViewRenderer, ClickableView(), bounds)
        Assertions.assertNotNull(clickableWidget.nextFocusPath(event))

        val view = ImageButtonView(IntPoint(16, 16))
        val buttonWidget = VanillaViewRendererWidget(ImageButtonViewRenderer, view, bounds)
        val path = buttonWidget.nextFocusPath(event)
        Assertions.assertNotNull(path)
        path!!.applyFocus(true)
        Assertions.assertTrue(buttonWidget.isFocused)
        Assertions.assertNull(buttonWidget.nextFocusPath(event))
        path.applyFocus(false)
        view.enabled.value = false
        Assertions.assertNull(buttonWidget.nextFocusPath(event))
        view.enabled.value = true
        Assertions.assertNotNull(buttonWidget.nextFocusPath(event))
    }

    @Test
    fun `フォーカス中のクリック可能な View は設定された名前をナレーションするのだ`() {
        val view = ClickableView()
        val widget = VanillaViewRendererWidget(ClickableViewRenderer, view, IntRectangle(10, 20, 100, 100))
        val focusPath = widget.nextFocusPath(FocusNavigationEvent.TabNavigation(true))
        Assertions.assertNotNull(focusPath)
        focusPath!!.applyFocus(true)
        val collector = ScreenNarrationCollector()

        collector.update {
            widget.updateNarration(it)
        }
        Assertions.assertEquals("", collector.collectNarrationText(true))

        view.narrationLabel = text { "Growth"() }
        collector.update {
            widget.updateNarration(it)
        }
        Assertions.assertEquals("Growth", collector.collectNarrationText(true))
    }

    @Test
    fun `ホバー表示が透明でもフォーカス中はクリック領域を白枠で囲むのだ`() {
        GuiTestEnvironment().use { environment ->
            val view = ClickableView().also { it.hoverOverlayColor = 0 }
            val bounds = IntRectangle(10, 20, 100, 50)
            val widget = VanillaViewRendererWidget(ClickableViewRenderer, view, bounds)

            // MIGRATION2612_0 ----- DELETE START ----- //
            widget.render(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            widget.extractRenderState(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertTrue(widget.isHovered)
            Assertions.assertTrue(environment.outlines.isEmpty())

            val path = checkNotNull(widget.nextFocusPath(FocusNavigationEvent.TabNavigation(true)))
            path.applyFocus(true)
            // MIGRATION2612_0 ----- DELETE START ----- //
            widget.render(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            widget.extractRenderState(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertEquals(listOf(GuiTestEnvironment.Outline(bounds, 0xFFFFFFFF.toInt())), environment.outlines)

            environment.outlines.clear()
            path.applyFocus(false)
            // MIGRATION2612_0 ----- DELETE START ----- //
            widget.render(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            widget.extractRenderState(environment.graphics, 30, 40, 0F)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertTrue(environment.outlines.isEmpty())
        }
    }

    @Test
    fun `フォーカス中のクリック可能な View はボタンと同じキーで操作できるのだ`() {
        val view = ClickableView()
        val widget = VanillaViewRendererWidget(ClickableViewRenderer, view, IntRectangle(10, 20, 100, 100))
        var listenerCalls = 0
        var consumeClick = false
        view.onClick.register {
            listenerCalls++
            consumeClick
        }

        val minecraft = Mockito.mock(Minecraft::class.java)
        val soundManager = Mockito.mock(SoundManager::class.java)
        Mockito.`when`(minecraft.soundManager).thenReturn(soundManager)
        Mockito.mockStatic(Minecraft::class.java).use { minecraftMock ->
            minecraftMock.`when`<Minecraft> { Minecraft.getInstance() }.thenReturn(minecraft)
            val screen = object : Screen(text { empty() }) {
                init {
                    addRenderableWidget(widget)
                }
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(screen.keyPressed(KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            screen.focused = widget
            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(screen.keyPressed(GLFW.GLFW_KEY_F, 0, 0))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(screen.keyPressed(KeyEvent(GLFW.GLFW_KEY_F, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertEquals(0, listenerCalls)

            // MIGRATION2612_0 ----- DELETE START ----- //
            Assertions.assertFalse(screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Assertions.assertFalse(screen.keyPressed(KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0)))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Assertions.assertEquals(1, listenerCalls)
            Mockito.verifyNoInteractions(soundManager)

            consumeClick = true
            listOf(GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE).forEach { keyCode ->
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(screen.keyPressed(keyCode, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(screen.keyPressed(KeyEvent(keyCode, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
            Assertions.assertEquals(4, listenerCalls)
            Mockito.verify(soundManager, Mockito.times(3)).play(Mockito.any(SoundInstance::class.java))
        }
    }

    @Test
    fun `処理したクリックに対応するドラッグと解放だけを消費するのだ`() {
        var consumeClick = false
        val renderer: ViewRenderer<RendererTestView, Unit> = object : ViewRenderer<RendererTestView, Unit> {
            override fun createState(view: RendererTestView) = Unit
            override fun mouseClicked(view: RendererTestView, state: Slot<Unit>, bounds: IntRectangle, mouseX: Int, mouseY: Int, button: Int) = consumeClick
        }
        val widget = VanillaViewRendererWidget(renderer, RendererTestView(), IntRectangle(10, 20, 100, 100))
        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertFalse(widget.mouseClicked(30.0, 40.0, 0))
        Assertions.assertFalse(widget.mouseDragged(30.0, 40.0, 0, 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(30.0, 40.0, 0))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), false))
        Assertions.assertFalse(widget.mouseDragged(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0))))
        // MIGRATION2612_0 +++++ ADD END +++++ */

        consumeClick = true
        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertTrue(widget.mouseClicked(30.0, 40.0, 0))
        Assertions.assertFalse(widget.mouseDragged(30.0, 40.0, 1, 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(30.0, 40.0, 1))
        Assertions.assertTrue(widget.mouseDragged(300.0, 400.0, 0, 1.0, 1.0))
        Assertions.assertTrue(widget.mouseReleased(300.0, 400.0, 0))
        Assertions.assertFalse(widget.mouseReleased(300.0, 400.0, 0))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Assertions.assertTrue(widget.mouseClicked(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), false))
        Assertions.assertFalse(widget.mouseDragged(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(1, 0)), 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(1, 0))))
        Assertions.assertTrue(widget.mouseDragged(MouseButtonEvent(300.0, 400.0, MouseButtonInfo(0, 0)), 1.0, 1.0))
        Assertions.assertTrue(widget.mouseReleased(MouseButtonEvent(300.0, 400.0, MouseButtonInfo(0, 0))))
        Assertions.assertFalse(widget.mouseReleased(MouseButtonEvent(300.0, 400.0, MouseButtonInfo(0, 0))))
        // MIGRATION2612_0 +++++ ADD END +++++ */

        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertTrue(widget.mouseClicked(30.0, 40.0, 0))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Assertions.assertTrue(widget.mouseClicked(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), false))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        consumeClick = false
        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertFalse(widget.mouseClicked(30.0, 40.0, 0))
        Assertions.assertFalse(widget.mouseDragged(30.0, 40.0, 0, 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(30.0, 40.0, 0))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), false))
        Assertions.assertFalse(widget.mouseDragged(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0)), 1.0, 1.0))
        Assertions.assertFalse(widget.mouseReleased(MouseButtonEvent(30.0, 40.0, MouseButtonInfo(0, 0))))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

}
