package miragefairy2024.client.mod.recipeviewer.common

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mod.recipeviewer.vanilla.GuiTestEnvironment
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.GhostRecipeItemView
import miragefairy2024.util.invoke
import miragefairy2024.util.text
import mirrg.kotlin.helium.Slot
import net.minecraft.SharedConstants
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.Screen
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.RenderType
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mockito.InOrder
import org.mockito.Mockito

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GhostRecipeItemViewRendererTest {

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

    private fun checkItemStack(view: GhostRecipeItemView, time: Double, expected: ItemStack) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        GuiTestEnvironment().use {
            Mockito.mockStatic(Screen::class.java).use { screen ->
                screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                GhostRecipeItemViewRenderer.render(view, Slot(time), IntRectangle(10, 20, 16, 16), graphics, 0, 0, false, 0.0F, false)
                Mockito.verify(graphics).renderFakeItem(Mockito.same(expected), Mockito.eq(10), Mockito.eq(20))
            }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        GuiTestEnvironment().use { environment ->
            environment.holdControl()
            val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
            GhostRecipeItemViewRenderer.render(view, Slot(time), IntRectangle(10, 20, 16, 16), graphics, 0, 0, false, 0.0F, false)
            Mockito.verify(graphics).fakeItem(Mockito.same(expected), Mockito.eq(10), Mockito.eq(20))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `背景とゴースト本体と白い重ね描きと個数を順に描画するのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        GuiTestEnvironment().use {
            Mockito.mockStatic(Screen::class.java).use { screen ->
                screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                val itemStack: ItemStack = ItemStack(Items.STONE, 64)
                val view = GhostRecipeItemView(listOf(itemStack)).also {
                    it.showOverlay = true
                    it.overlayArgb = 0x20FF0000
                }
                val bounds = IntRectangle(10, 20, 16, 16)
                val state = Slot(GhostRecipeItemViewRenderer.createState(view))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        GuiTestEnvironment().use { environment ->
            environment.holdControl()
            val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
            val itemStack: ItemStack = ItemStack(Items.STONE, 64)
            val view = GhostRecipeItemView(listOf(itemStack)).also {
                it.showOverlay = true
                it.overlayArgb = 0x20FF0000
            }
            val bounds = IntRectangle(10, 20, 16, 16)
            val state = Slot(GhostRecipeItemViewRenderer.createState(view))
        // MIGRATION2612_0 +++++ ADD END +++++ */

                // MIGRATION2612_0 ----- DELETE START ----- //
                GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
                // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
            // MIGRATION2612_0 +++++ ADD END +++++ */

                // MIGRATION2612_0 ----- DELETE START ----- //
                val inOrder: InOrder = Mockito.inOrder(graphics)
                inOrder.verify(graphics).fill(10, 20, 26, 36, 0x20FF0000)
                inOrder.verify(graphics).renderFakeItem(itemStack, 10, 20)
                inOrder.verify(graphics).fill(RenderType.guiGhostRecipeOverlay(), 10, 20, 26, 36, 0x60FFFFFF)
                inOrder.verify(graphics).renderItemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
                Mockito.verifyNoMoreInteractions(graphics)
                // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val inOrder: InOrder = Mockito.inOrder(graphics)
            inOrder.verify(graphics).fill(10, 20, 26, 36, 0x20FF0000)
            inOrder.verify(graphics).fakeItem(itemStack, 10, 20)
            inOrder.verify(graphics).fill(10, 20, 26, 36, 0x60FFFFFF)
            inOrder.verify(graphics).itemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
            Mockito.verifyNoMoreInteractions(graphics)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
                Mockito.clearInvocations(graphics)
                view.showOverlay = false
                GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
                inOrder.verify(graphics).renderFakeItem(itemStack, 10, 20)
                inOrder.verify(graphics).fill(RenderType.guiGhostRecipeOverlay(), 10, 20, 26, 36, 0x60FFFFFF)
                inOrder.verify(graphics).renderItemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
                Mockito.verifyNoMoreInteractions(graphics)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Mockito.clearInvocations(graphics)
            view.showOverlay = false
            GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
            inOrder.verify(graphics).fakeItem(itemStack, 10, 20)
            inOrder.verify(graphics).fill(10, 20, 26, 36, 0x60FFFFFF)
            inOrder.verify(graphics).itemDecorations(Mockito.isNull(), Mockito.eq(itemStack), Mockito.eq(10), Mockito.eq(20))
            Mockito.verifyNoMoreInteractions(graphics)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `本体を隠したときも背景を表示でき両方を隠すと描画しないのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        GuiTestEnvironment().use {
            Mockito.mockStatic(Screen::class.java).use { screen ->
                screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                val view = GhostRecipeItemView(listOf()).also {
                    it.showItemStack = false
                    it.showOverlay = true
                    it.overlayArgb = 0x2000FF00
                }
                val bounds = IntRectangle(10, 20, 16, 16)
                val state = Slot(GhostRecipeItemViewRenderer.createState(view))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        GuiTestEnvironment().use { environment ->
            environment.holdControl()
            val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
            val view = GhostRecipeItemView(listOf()).also {
                it.showItemStack = false
                it.showOverlay = true
                it.overlayArgb = 0x2000FF00
            }
            val bounds = IntRectangle(10, 20, 16, 16)
            val state = Slot(GhostRecipeItemViewRenderer.createState(view))
        // MIGRATION2612_0 +++++ ADD END +++++ */

                // MIGRATION2612_0 ----- DELETE START ----- //
                GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
                Mockito.verify(graphics).fill(10, 20, 26, 36, 0x2000FF00)
                Mockito.verifyNoMoreInteractions(graphics)
                // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
            Mockito.verify(graphics).fill(10, 20, 26, 36, 0x2000FF00)
            Mockito.verifyNoMoreInteractions(graphics)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
                Mockito.clearInvocations(graphics)
                view.showOverlay = false
                GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
                Mockito.verifyNoInteractions(graphics)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            Mockito.clearInvocations(graphics)
            view.showOverlay = false
            GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, 0, 0, false, 0.0F, false)
            Mockito.verifyNoInteractions(graphics)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `候補が空なら空のアイテムを描画に渡すのだ`() {
        val view = GhostRecipeItemView(emptyList())
        checkItemStack(view, 0.0, ItemStack.EMPTY)
        checkItemStack(view, 90.0, ItemStack.EMPTY)
    }

    @Test
    fun `候補は30ティックごとに切り替わって先頭へ戻るのだ`() {
        val first: ItemStack = ItemStack(Items.STONE)
        val second: ItemStack = ItemStack(Items.DIRT)
        val third: ItemStack = ItemStack(Items.GLASS)
        val view = GhostRecipeItemView(listOf(first, second, third))
        checkItemStack(view, 0.0, first)
        checkItemStack(view, 29.999, first)
        checkItemStack(view, 30.0, second)
        checkItemStack(view, 60.0, third)
        checkItemStack(view, 90.0, first)
    }

    @Test
    fun `候補が1個なら時間が経っても同じアイテムを描画するのだ`() {
        val itemStack: ItemStack = ItemStack(Items.STONE)
        val view = GhostRecipeItemView(listOf(itemStack))
        checkItemStack(view, 1000.0, itemStack)
    }

    @Test
    fun `同じViewでも配置ごとの候補を描画しCtrl中は時間を進めないのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        GuiTestEnvironment().use {
            Mockito.mockStatic(Screen::class.java).use { screen ->
                screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                val first: ItemStack = ItemStack(Items.STONE)
                val second: ItemStack = ItemStack(Items.DIRT)
                val view = GhostRecipeItemView(listOf(first, second))
                val bounds = IntRectangle(10, 20, 16, 16)
                val firstState = Slot(GhostRecipeItemViewRenderer.createState(view))
                val secondState = Slot(GhostRecipeItemViewRenderer.createState(view))
                Assertions.assertEquals(0.0, firstState.value)
                Assertions.assertEquals(0.0, secondState.value)
                secondState.value = 30.0
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        GuiTestEnvironment().use { environment ->
            environment.holdControl()
            val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
            val first: ItemStack = ItemStack(Items.STONE)
            val second: ItemStack = ItemStack(Items.DIRT)
            val view = GhostRecipeItemView(listOf(first, second))
            val bounds = IntRectangle(10, 20, 16, 16)
            val firstState = Slot(GhostRecipeItemViewRenderer.createState(view))
            val secondState = Slot(GhostRecipeItemViewRenderer.createState(view))
            Assertions.assertEquals(0.0, firstState.value)
            Assertions.assertEquals(0.0, secondState.value)
            secondState.value = 30.0
        // MIGRATION2612_0 +++++ ADD END +++++ */

                // MIGRATION2612_0 ----- DELETE START ----- //
                GhostRecipeItemViewRenderer.render(view, firstState, bounds, graphics, 0, 0, false, 0.0F, false)
                GhostRecipeItemViewRenderer.render(view, secondState, bounds, graphics, 0, 0, false, 0.0F, false)
                GhostRecipeItemViewRenderer.render(view, firstState, bounds, graphics, 0, 0, false, 0.0F, false)
                // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            GhostRecipeItemViewRenderer.render(view, firstState, bounds, graphics, 0, 0, false, 0.0F, false)
            GhostRecipeItemViewRenderer.render(view, secondState, bounds, graphics, 0, 0, false, 0.0F, false)
            GhostRecipeItemViewRenderer.render(view, firstState, bounds, graphics, 0, 0, false, 0.0F, false)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
                val inOrder: InOrder = Mockito.inOrder(graphics)
                inOrder.verify(graphics).renderFakeItem(first, 10, 20)
                inOrder.verify(graphics).renderFakeItem(second, 10, 20)
                inOrder.verify(graphics).renderFakeItem(first, 10, 20)
                Assertions.assertEquals(0.0, firstState.value)
                Assertions.assertEquals(30.0, secondState.value)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val inOrder: InOrder = Mockito.inOrder(graphics)
            inOrder.verify(graphics).fakeItem(first, 10, 20)
            inOrder.verify(graphics).fakeItem(second, 10, 20)
            inOrder.verify(graphics).fakeItem(first, 10, 20)
            Assertions.assertEquals(0.0, firstState.value)
            Assertions.assertEquals(30.0, secondState.value)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `描画と同じ候補のツールチップをクリップ解除と画面描画の後に表示するのだ`() {
        GuiTestEnvironment().use { environment ->
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            environment.holdControl()
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Mockito.mockStatic(Screen::class.java).use { screen ->
                // MIGRATION2612_0 ----- DELETE START ----- //
                screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                // MIGRATION2612_0 ----- DELETE END ----- //
                val first: ItemStack = ItemStack(Items.STONE)
                val second: ItemStack = ItemStack(Items.DIRT)
                val tooltip = text { "tooltip"() }
                screen.`when`<List<Component>> { Screen.getTooltipFromItem(Mockito.any(Minecraft::class.java), Mockito.same(second)) }.thenReturn(listOf(tooltip))
                // MIGRATION2612_0 ----- DELETE START ----- //
                val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val graphics = environment.graphics
                Mockito.doNothing().`when`(graphics).fakeItem(Mockito.any(ItemStack::class.java), Mockito.anyInt(), Mockito.anyInt())
                Mockito.doNothing().`when`(graphics).itemDecorations(Mockito.isNull(), Mockito.any(ItemStack::class.java), Mockito.anyInt(), Mockito.anyInt())
                // MIGRATION2612_0 +++++ ADD END +++++ */
                val view = GhostRecipeItemView(listOf(first, second))
                val state = Slot(30.0)
                val bounds = IntRectangle(10, 20, 16, 16)
                environment.render = { outerGraphics, mouseX, mouseY, partialTick ->
                    outerGraphics.enableScissor(10, 20, 50, 60)
                    try {
                        GhostRecipeItemViewRenderer.render(view, state, bounds, graphics, mouseX, mouseY, true, partialTick, false)
                        Assertions.assertTrue(environment.tooltips.isEmpty())
                    } finally {
                        outerGraphics.disableScissor()
                    }
                    environment.events += "scissor-end"
                }

                // MIGRATION2612_0 ----- DELETE START ----- //
                environment.screen.renderWithTooltip(environment.graphics, 15, 25, 0.0F)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                environment.screen.extractRenderStateWithTooltipAndSubtitles(graphics, 15, 25, 0.0F)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                // MIGRATION2612_0 ----- DELETE START ----- //
                Mockito.verify(graphics).renderFakeItem(second, 10, 20)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Mockito.verify(graphics).fakeItem(second, 10, 20)
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertEquals(listOf(listOf(tooltip.visualOrderText)), environment.tooltips)
                Assertions.assertEquals(listOf("scissor-end", "screen-end", "tooltip"), environment.events.takeLast(3))
                Assertions.assertEquals(30.0, state.value)

                environment.events.clear()
                environment.tooltips.clear()
                Mockito.clearInvocations(graphics)
                view.showItemStack = false
                // MIGRATION2612_0 ----- DELETE START ----- //
                environment.screen.renderWithTooltip(environment.graphics, 15, 25, 0.0F)
                Mockito.verifyNoInteractions(graphics)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                environment.screen.extractRenderStateWithTooltipAndSubtitles(graphics, 15, 25, 0.0F)
                Mockito.verify(graphics, Mockito.never()).fakeItem(Mockito.any(ItemStack::class.java), Mockito.anyInt(), Mockito.anyInt())
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertTrue(environment.tooltips.isEmpty())
                Assertions.assertEquals(listOf("scissor-end", "screen-end"), environment.events)
                screen.verify({ Screen.getTooltipFromItem(Mockito.any(Minecraft::class.java), Mockito.same(second)) }, Mockito.times(1))
                Assertions.assertEquals(30.0, state.value)
            }
        }
    }

    @Test
    fun `非ホバーと空候補ではツールチップを予約しないのだ`() {
        fun check(view: GhostRecipeItemView, isHovered: Boolean) {
            GuiTestEnvironment().use { environment ->
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                environment.holdControl()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Mockito.mockStatic(Screen::class.java).use { screen ->
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    screen.`when`<Boolean> { Screen.hasControlDown() }.thenReturn(true)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    val graphics: GuiGraphicsExtractor = Mockito.mock(GuiGraphicsExtractor::class.java)
                    val state = Slot(GhostRecipeItemViewRenderer.createState(view))
                    environment.render = { _, mouseX, mouseY, partialTick ->
                        GhostRecipeItemViewRenderer.render(view, state, IntRectangle(10, 20, 16, 16), graphics, mouseX, mouseY, isHovered, partialTick, false)
                    }

                    // MIGRATION2612_0 ----- DELETE START ----- //
                    environment.screen.renderWithTooltip(environment.graphics, 15, 25, 0.0F)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    environment.screen.extractRenderStateWithTooltipAndSubtitles(environment.graphics, 15, 25, 0.0F)
                    // MIGRATION2612_0 +++++ ADD END +++++ */

                    Assertions.assertTrue(environment.tooltips.isEmpty())
                    screen.verify({ Screen.getTooltipFromItem(Mockito.any(Minecraft::class.java), Mockito.any(ItemStack::class.java)) }, Mockito.never())
                }
            }
        }
        check(GhostRecipeItemView(listOf(ItemStack(Items.STONE))), false)
        check(GhostRecipeItemView(emptyList()), true)
    }

}
