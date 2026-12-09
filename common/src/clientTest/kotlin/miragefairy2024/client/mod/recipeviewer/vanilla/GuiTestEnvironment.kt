package miragefairy2024.client.mod.recipeviewer.vanilla

import com.mojang.blaze3d.platform.Window
// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.MeshData
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.VertexFormatElement
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.util.empty
import miragefairy2024.util.text
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.DeltaTracker
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.state.gui.GuiRenderState
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.resources.model.sprite.AtlasManager
import net.minecraft.data.AtlasIds
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.FormattedCharSequence
// MIGRATION2612_0 ----- DELETE START ----- //
import org.junit.jupiter.api.Assertions
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.mockito.MockedStatic
import org.mockito.Mockito
// MIGRATION2612_0 ----- DELETE START ----- //
import java.nio.ByteOrder
// MIGRATION2612_0 ----- DELETE END ----- //

/** GPU 呼び出しをモックに置き換え、クリッピングとツールチップ描画、新版ではテスト内でのツールチップ予約から抽出までを記録するのだ～🌱 */
internal class GuiTestEnvironment : AutoCloseable {
    private val minecraft: Minecraft = Mockito.mock(Minecraft::class.java)
    private val minecraftMock: MockedStatic<Minecraft> = Mockito.mockStatic(Minecraft::class.java)
    // MIGRATION2612_0 ----- DELETE START ----- //
    val renderSystem: MockedStatic<RenderSystem> = Mockito.mockStatic(RenderSystem::class.java)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val scissors = mutableListOf<IntRectangle>()
    private var pendingTooltip: List<FormattedCharSequence>? = null
    private var texturedDraws: MutableList<TexturedDraw>? = null
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val events = mutableListOf<String>()
    val fills = mutableListOf<IntRectangle>()
    val outlines = mutableListOf<Outline>()
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    var onOutline: () -> Unit = {}
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val tooltips = mutableListOf<List<FormattedCharSequence>>()
    var render: (GuiGraphicsExtractor, Int, Int, Float) -> Unit = { _, _, _, _ -> }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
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

    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    val screen: Screen = object : Screen(text { empty() }) {
        override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val screen: Screen = object : Screen(minecraft, Mockito.mock(Font::class.java), text { empty() }) {
        override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit

        override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
            this@GuiTestEnvironment.render(graphics, mouseX, mouseY, partialTick)
            events += "screen-end"
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    val graphics: GuiGraphicsExtractor = object : GuiGraphicsExtractor(minecraft, null) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    init {
        minecraft.screen = screen
    }

    val graphics: GuiGraphicsExtractor = Mockito.spy(object : GuiGraphicsExtractor(minecraft, GuiRenderState(), 0, 0) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        override fun fill(minX: Int, minY: Int, maxX: Int, maxY: Int, color: Int) {
            fills += IntRectangle(minX, minY, maxX - minX, maxY - minY)
            events += "fill"
        }

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun renderOutline(x: Int, y: Int, width: Int, height: Int, color: Int) {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun outline(x: Int, y: Int, width: Int, height: Int, color: Int) {
            onOutline()
        // MIGRATION2612_0 +++++ ADD END +++++ */
            outlines += Outline(IntRectangle(x, y, width, height), color)
        }

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun drawString(font: Font?, text: FormattedCharSequence, x: Int, y: Int, color: Int, dropShadow: Boolean): Int {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun text(font: Font, str: FormattedCharSequence, x: Int, y: Int, color: Int, dropShadow: Boolean) {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            events += "text"
            // MIGRATION2612_0 ----- DELETE START ----- //
            return 0
            // MIGRATION2612_0 ----- DELETE END ----- //
        }

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun renderTooltip(font: Font?, tooltipLines: List<FormattedCharSequence>, tooltipPositioner: ClientTooltipPositioner, mouseX: Int, mouseY: Int) {
            tooltips += tooltipLines.toList()
            events += "tooltip"
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun enableScissor(minX: Int, minY: Int, maxX: Int, maxY: Int) {
            super.enableScissor(minX, minY, maxX, maxY)
            scissors += IntRectangle(minX, minY, maxX - minX, maxY - minY)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    /* MIGRATION2612_0 +++++ ADD START +++++ //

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
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    init {
        val window: Window = Mockito.mock(Window::class.java)
        Mockito.`when`(window.height).thenReturn(300)
        Mockito.`when`(window.guiScale).thenReturn(1.0)
        Mockito.`when`(minecraft.window).thenReturn(window)
        minecraft.screen = screen
        minecraftMock.`when`<Minecraft> { Minecraft.getInstance() }.thenReturn(minecraft)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    data class Outline(val bounds: IntRectangle, val color: Int)

    data class TexturedVertex(val x: Float, val y: Float, val u: Float, val v: Float)

    data class TexturedDraw(val texture: Identifier, val quads: List<List<TexturedVertex>>)

    fun <T> withTexturedDraws(block: (MutableList<TexturedDraw>) -> T): T {
        // MIGRATION2612_0 ----- DELETE START ----- //
        return ByteBufferBuilder(1024).use { buffer ->
            val tesselator: Tesselator = Mockito.mock(Tesselator::class.java)
            val mode = VertexFormat.Mode.QUADS
            val format = DefaultVertexFormat.POSITION_TEX
            Mockito.`when`(tesselator.begin(mode, format)).thenAnswer { BufferBuilder(buffer, mode, format) }
            Mockito.mockStatic(Tesselator::class.java).use { tesselators ->
                tesselators.`when`<Tesselator> { Tesselator.getInstance() }.thenReturn(tesselator)
                Mockito.mockStatic(BufferUploader::class.java).use { uploader ->
                    val draws = mutableListOf<TexturedDraw>()
                    var texture: Identifier? = null
                    renderSystem.`when`<Unit> { RenderSystem.setShaderTexture(Mockito.eq(0), Mockito.any(Identifier::class.java)) }.thenAnswer {
                        texture = it.getArgument(1)
                        null
                    }
                    uploader.`when`<Unit> { BufferUploader.drawWithShader(Mockito.any(MeshData::class.java)) }.thenAnswer {
                        it.getArgument<MeshData>(0).use { mesh ->
                            val state = mesh.drawState()
                            Assertions.assertEquals(mode, state.mode())
                            Assertions.assertEquals(format, state.format())
                            val data = mesh.vertexBuffer().order(ByteOrder.nativeOrder())
                            val vertices = (0 until state.vertexCount()).map { index ->
                                val offset = index * format.vertexSize
                                val position = offset + format.getOffset(VertexFormatElement.POSITION)
                                val uv = offset + format.getOffset(VertexFormatElement.UV0)
                                TexturedVertex(
                                    data.getFloat(position), data.getFloat(position + Float.SIZE_BYTES),
                                    data.getFloat(uv), data.getFloat(uv + Float.SIZE_BYTES),
                                )
                            }
                            val quads = vertices.chunked(4)
                            Assertions.assertTrue(quads.all { quad -> quad.size == 4 })
                            draws += TexturedDraw(checkNotNull(texture), quads)
                        }
                        null
                    }
                    block(draws)
                }
            }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val draws = mutableListOf<TexturedDraw>()
        texturedDraws = draws
        try {
            return block(draws)
        } finally {
            texturedDraws = null
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun holdControl() {
        Mockito.`when`(minecraft.hasControlDown()).thenReturn(true)
        Mockito.`when`(minecraft.deltaTracker).thenReturn(DeltaTracker.ONE)
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun close() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        try {
            renderSystem.close()
        } finally {
            minecraftMock.close()
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        minecraftMock.close()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
