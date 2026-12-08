package miragefairy2024.client.mod.recipeviewer.vanilla

/* MIGRATION2612_0 +++++ ADD START +++++ //
import kotlin.math.roundToInt
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.MirageFairy2024
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.x2
import miragefairy2024.mod.recipeviewer.view.y2
import miragefairy2024.mod.recipeviewer.views.InventoryScrollbarView
import miragefairy2024.mod.recipeviewer.views.XInventoryScrollbarView
import miragefairy2024.mod.recipeviewer.views.YInventoryScrollbarView
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.resources.Identifier
import org.joml.Matrix3x2fStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.lwjgl.glfw.GLFW
// MIGRATION2612_0 ----- DELETE START ----- //
import kotlin.math.roundToInt
// MIGRATION2612_0 ----- DELETE END ----- //

private val BACKGROUND_TEXTURE = MirageFairy2024.identifier("textures/gui/inventory_scrollbar_background.png")
private val THUMB_TEXTURE = MirageFairy2024.identifier("textures/gui/inventory_scrollbar_scroller.png")
private val DISABLED_THUMB_TEXTURE = MirageFairy2024.identifier("textures/gui/inventory_scrollbar_scroller_disabled.png")

// MIGRATION2612_0 ----- DELETE START ----- //
private class ScrollbarGraphics(val draws: MutableList<GuiTestEnvironment.TexturedDraw>) : GuiGraphicsExtractor(Minecraft.getInstance(), null) {
    val outlines = mutableListOf<GuiTestEnvironment.Outline>()

    override fun renderOutline(x: Int, y: Int, width: Int, height: Int, color: Int) {
        Assertions.assertTrue(pose().clear())
        outlines += GuiTestEnvironment.Outline(IntRectangle(x, y, width, height), color)
    }

// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private class ScrollbarGraphics(val graphics: GuiGraphicsExtractor, val outlines: MutableList<GuiTestEnvironment.Outline>, val draws: MutableList<GuiTestEnvironment.TexturedDraw>) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    fun assertBackgroundOnly(background: IntRectangle) {
        Assertions.assertEquals(listOf(BACKGROUND_TEXTURE), draws.map { it.texture })
        assertPaintedBounds(background, draws[0])
        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertTrue(pose().clear())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertPoseStackRestored()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    fun assertBackgroundAndThumb(background: IntRectangle, thumb: IntRectangle, thumbTexture: Identifier) {
        Assertions.assertEquals(listOf(BACKGROUND_TEXTURE, thumbTexture), draws.map { it.texture })
        assertPaintedBounds(background, draws[0])
        assertPaintedBounds(thumb, draws[1])
        // MIGRATION2612_0 ----- DELETE START ----- //
        Assertions.assertTrue(pose().clear())
        // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
        assertPoseStackRestored()
    }

    fun assertPoseStackRestored() {
        Assertions.assertEquals(Matrix3x2fStack(1), graphics.pose())
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    private fun assertPaintedBounds(bounds: IntRectangle, draw: GuiTestEnvironment.TexturedDraw) {
        val rectangles = draw.quads.map { quad ->
            quad.forEach { vertex ->
                Assertions.assertTrue(vertex.u in 0F..(15F / 16F))
                Assertions.assertTrue(vertex.v in 0F..(15F / 16F))
            }
            val left = quad.minOf { it.x }.roundToInt()
            val top = quad.minOf { it.y }.roundToInt()
            val right = quad.maxOf { it.x }.roundToInt()
            val bottom = quad.maxOf { it.y }.roundToInt()
            IntRectangle(left, top, right - left, bottom - top)
        }
        Assertions.assertEquals(bounds.x, rectangles.minOf { it.x })
        Assertions.assertEquals(bounds.y, rectangles.minOf { it.y })
        Assertions.assertEquals(bounds.x2, rectangles.maxOf { it.x2 })
        Assertions.assertEquals(bounds.y2, rectangles.maxOf { it.y2 })
        Assertions.assertEquals(bounds.sizeX * bounds.sizeY, rectangles.sumOf { it.sizeX * it.sizeY })
    }
}

private fun withScrollbarGraphics(block: (ScrollbarGraphics) -> Unit) {
    GuiTestEnvironment().use { environment ->
        environment.withTexturedDraws { draws ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            block(ScrollbarGraphics(draws))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val graphics = ScrollbarGraphics(environment.graphics, environment.outlines, draws)
            environment.onOutline = { graphics.assertPoseStackRestored() }
            block(graphics)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }
}

class VanillaInventoryScrollbarViewWidgetTest {

    private fun createScrollbar(horizontal: Boolean, bounds: IntRectangle): Pair<InventoryScrollbarView, VanillaInventoryScrollbarViewWidget> {
        return if (horizontal) {
            val view = XInventoryScrollbarView()
            Pair(view, VanillaXInventoryScrollbarViewWidget(view, bounds))
        } else {
            val view = YInventoryScrollbarView()
            Pair(view, VanillaYInventoryScrollbarViewWidget(view, bounds))
        }
    }

    @Test
    fun `両軸でインベントリ風の背景とつまみを描きスクロール位置を読み書きするのだ`() {
        listOf(false, true).forEach { horizontal ->
            withScrollbarGraphics { graphics ->
                val bounds = if (horizontal) IntRectangle(10, 20, 100, 18) else IntRectangle(10, 20, 18, 100)
                val (view, widget) = createScrollbar(horizontal, bounds)
                val scrollOffset = view.scrollOffset
                view.contentLength = 300
                view.viewportLength = 100
                val mouseX = if (horizontal) 23.0 else 12.0
                val mouseY = if (horizontal) 22.0 else 33.0
                fun assertScrollbar(position: Int, focused: Boolean) {
                    graphics.draws.clear()
                    graphics.outlines.clear()
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    widget.render(graphics, mouseX.toInt(), mouseY.toInt(), 0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    widget.extractRenderState(graphics.graphics, mouseX.toInt(), mouseY.toInt(), 0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    val thumb = if (horizontal) IntRectangle(11 + position, 21, 31, 16) else IntRectangle(11, 21 + position, 16, 31)
                    graphics.assertBackgroundAndThumb(bounds, thumb, THUMB_TEXTURE)
                    val expectedOutlines = if (focused) listOf(GuiTestEnvironment.Outline(bounds, 0xFFFFFFFF.toInt())) else emptyList()
                    Assertions.assertEquals(expectedOutlines, graphics.outlines)
                }

                assertScrollbar(0, false)
                Assertions.assertTrue(widget.mouseScrolled(mouseX, mouseY, 0.0, -1.0))
                Assertions.assertEquals(15.0, scrollOffset.value)
                assertScrollbar(5, false)

                widget.isFocused = true
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.keyPressed(if (horizontal) GLFW.GLFW_KEY_RIGHT else GLFW.GLFW_KEY_DOWN, 0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.keyPressed(KeyEvent(if (horizontal) GLFW.GLFW_KEY_RIGHT else GLFW.GLFW_KEY_DOWN, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(30.0, scrollOffset.value)
                assertScrollbar(10, true)

                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.mouseClicked(mouseX, mouseY, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.mouseClicked(MouseButtonEvent(mouseX, mouseY, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                val dragX = if (horizontal) 67.0 else 0.0
                val dragY = if (horizontal) 0.0 else 67.0
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.mouseDragged(mouseX + dragX, mouseY + dragY, 0, dragX, dragY))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.mouseDragged(MouseButtonEvent(mouseX + dragX, mouseY + dragY, MouseButtonInfo(0, 0)), dragX, dragY))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(200.0, scrollOffset.value)
                assertScrollbar(67, true)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertTrue(widget.mouseReleased(mouseX + dragX, mouseY + dragY, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(widget.mouseReleased(MouseButtonEvent(mouseX + dragX, mouseY + dragY, MouseButtonInfo(0, 0))))
                // MIGRATION2612_0 +++++ ADD END +++++ */

                scrollOffset.value = 100.0
                assertScrollbar(34, true)
                widget.dispose()
            }
        }
    }

    @Test
    fun `両軸で空内容のつまみと極小寸法の描画を確認するのだ`() {
        listOf(false, true).forEach { horizontal ->
            withScrollbarGraphics { graphics ->
                val bounds = if (horizontal) IntRectangle(10, 20, 100, 18) else IntRectangle(10, 20, 18, 100)
                val (view, widget) = createScrollbar(horizontal, bounds)
                view.viewportLength = 100
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(graphics, 12, 22, 0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(graphics.graphics, 12, 22, 0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                val disabledThumb = if (horizontal) IntRectangle(11, 21, 98, 16) else IntRectangle(11, 21, 16, 98)
                graphics.assertBackgroundAndThumb(bounds, disabledThumb, DISABLED_THUMB_TEXTURE)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(widget.mouseClicked(12.0, 22.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(12.0, 22.0, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */

                (2..5).forEach { width ->
                    graphics.draws.clear()
                    widget.setSize(width, 6)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    widget.render(graphics, 12, 22, 0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    widget.extractRenderState(graphics.graphics, 12, 22, 0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    graphics.assertBackgroundOnly(IntRectangle(10, 20, width, 6))
                }

                graphics.draws.clear()
                view.contentLength = 300
                widget.setSize(if (horizontal) 0 else 18, if (horizontal) 18 else 0)
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(graphics, 12, 22, 0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(graphics.graphics, 12, 22, 0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(graphics.draws.isEmpty())
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(widget.mouseClicked(12.0, 22.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(12.0, 22.0, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */

                widget.setSize(6, 6)
                // MIGRATION2612_0 ----- DELETE START ----- //
                widget.render(graphics, 12, 22, 0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                widget.extractRenderState(graphics.graphics, 12, 22, 0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                graphics.assertBackgroundAndThumb(IntRectangle(10, 20, 6, 6), IntRectangle(11, 21, 4, 4), THUMB_TEXTURE)
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(widget.mouseClicked(12.0, 22.0, 0))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertFalse(widget.mouseClicked(MouseButtonEvent(12.0, 22.0, MouseButtonInfo(0, 0)), false))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertFalse(widget.hasMouseCapture(0))
                widget.dispose()
            }
        }
    }
}
