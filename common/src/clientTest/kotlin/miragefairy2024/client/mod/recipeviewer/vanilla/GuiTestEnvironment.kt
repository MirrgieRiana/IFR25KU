package miragefairy2024.client.mod.recipeviewer.vanilla

import com.mojang.blaze3d.platform.Window
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.util.empty
import miragefairy2024.util.text
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner
import net.minecraft.client.renderer.state.gui.GuiRenderState
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.resources.model.sprite.AtlasManager
import net.minecraft.data.AtlasIds
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemStack
import org.mockito.MockedStatic
import org.mockito.Mockito

/** GPU 呼び出しをモックに置き換え、バニラのクリッピングとツールチップ予約を実行するのだ～🌱 */
internal class GuiTestEnvironment : AutoCloseable {
    private val minecraft: Minecraft = Mockito.mock(Minecraft::class.java)
    private val minecraftMock: MockedStatic<Minecraft> = Mockito.mockStatic(Minecraft::class.java)
    val scissors = mutableListOf<IntRectangle>()
    private var pendingTooltip: List<FormattedCharSequence>? = null
    private var texturedDraws: MutableList<TexturedDraw>? = null
    val events = mutableListOf<String>()
    val fills = mutableListOf<IntRectangle>()
    val outlines = mutableListOf<Outline>()
    var onOutline: () -> Unit = {}
    val tooltips = mutableListOf<List<FormattedCharSequence>>()
    var render: (GuiGraphicsExtractor, Int, Int, Float) -> Unit = { _, _, _, _ -> }

    init {
        val atlasManager: AtlasManager = Mockito.mock(AtlasManager::class.java)
        Mockito.`when`(atlasManager.getAtlasOrThrow(AtlasIds.GUI)).thenReturn(Mockito.mock(TextureAtlas::class.java))
        Mockito.`when`(minecraft.atlasManager).thenReturn(atlasManager)
        val window: Window = Mockito.mock(Window::class.java)
        Mockito.`when`(window.height).thenReturn(300)
        Mockito.`when`(window.guiScaledWidth).thenReturn(400)
        Mockito.`when`(window.guiScaledHeight).thenReturn(300)
        Mockito.`when`(minecraft.deltaTracker).thenReturn(DeltaTracker.ZERO)
        Mockito.`when`(window.guiScale).thenReturn(1)
        Mockito.`when`(minecraft.window).thenReturn(window)
        minecraftMock.`when`<Minecraft> { Minecraft.getInstance() }.thenReturn(minecraft)
    }

    val screen: Screen = object : Screen(minecraft, Mockito.mock(Font::class.java), text { empty() }) {
        override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit

        override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
            this@GuiTestEnvironment.render(graphics, mouseX, mouseY, partialTick)
            events += "screen-end"
        }
    }

    init {
        minecraft.screen = screen
    }

    val graphics: GuiGraphicsExtractor = Mockito.spy(object : GuiGraphicsExtractor(minecraft, GuiRenderState(), 0, 0) {
        override fun fill(minX: Int, minY: Int, maxX: Int, maxY: Int, color: Int) {
            fills += IntRectangle(minX, minY, maxX - minX, maxY - minY)
            events += "fill"
        }

        override fun outline(x: Int, y: Int, width: Int, height: Int, color: Int) {
            onOutline()
            outlines += Outline(IntRectangle(x, y, width, height), color)
        }

        override fun text(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, dropShadow: Boolean) {
            events += "text"
        }

        override fun enableScissor(minX: Int, minY: Int, maxX: Int, maxY: Int) {
            super.enableScissor(minX, minY, maxX, maxY)
            scissors += IntRectangle(minX, minY, maxX - minX, maxY - minY)
        }

        override fun setTooltipForNextFrame(lines: List<FormattedCharSequence>, mouseX: Int, mouseY: Int) {
            if (pendingTooltip == null) pendingTooltip = lines.toList()
        }

        override fun extractDeferredElements(mouseX: Int, mouseY: Int, partialTick: Float) {
            val tooltip = pendingTooltip
            if (tooltip != null) {
                tooltips += tooltip
                events += "tooltip"
                pendingTooltip = null
            }
        }

        override fun blit(texture: Identifier, x1: Int, y1: Int, x2: Int, y2: Int, u1: Float, u2: Float, v1: Float, v2: Float) {
            val draws = texturedDraws ?: return
            val pose = pose()
            fun vertex(x: Int, y: Int, u: Float, v: Float) = TexturedVertex(pose.m00 * x + pose.m10 * y + pose.m20, pose.m01 * x + pose.m11 * y + pose.m21, u, v)
            val quad = listOf(vertex(x1, y1, u1, v1), vertex(x1, y2, u1, v2), vertex(x2, y2, u2, v2), vertex(x2, y1, u2, v1))
            val draw = draws.lastOrNull()
            if (draw?.texture == texture) {
                draws[draws.lastIndex] = TexturedDraw(texture, draw.quads + listOf(quad))
            } else {
                draws += TexturedDraw(texture, listOf(quad))
            }
        }
    })

    init {
        Mockito.doAnswer {
            val itemStack = it.getArgument<ItemStack>(1)
            if (pendingTooltip == null) pendingTooltip = Screen.getTooltipFromItem(minecraft, itemStack).map { line -> line.visualOrderText }
            null
        }.`when`(graphics).setTooltipForNextFrame(Mockito.nullable(Font::class.java), Mockito.any(ItemStack::class.java), Mockito.anyInt(), Mockito.anyInt())
        Mockito.doAnswer {
            val tooltip = it.getArgument<List<FormattedCharSequence>>(1)
            val replaceExisting = it.getArgument<Boolean>(5)
            if (replaceExisting || pendingTooltip == null) pendingTooltip = tooltip.toList()
            null
        }.`when`(graphics).setTooltipForNextFrame(Mockito.nullable(Font::class.java), Mockito.anyList<FormattedCharSequence>(), Mockito.any(ClientTooltipPositioner::class.java), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyBoolean())
    }


    data class Outline(val bounds: IntRectangle, val color: Int)

    data class TexturedVertex(val x: Float, val y: Float, val u: Float, val v: Float)

    data class TexturedDraw(val texture: Identifier, val quads: List<List<TexturedVertex>>)

    fun <T> withTexturedDraws(block: (MutableList<TexturedDraw>) -> T): T {
        val draws = mutableListOf<TexturedDraw>()
        texturedDraws = draws
        try {
            return block(draws)
        } finally {
            texturedDraws = null
        }
    }

    fun holdControl() {
        Mockito.`when`(minecraft.hasControlDown()).thenReturn(true)
        Mockito.`when`(minecraft.deltaTracker).thenReturn(DeltaTracker.ONE)
    }

    override fun close() {
        minecraftMock.close()
    }
}
