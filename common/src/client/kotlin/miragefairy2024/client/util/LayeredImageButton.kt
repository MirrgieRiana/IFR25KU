package miragefairy2024.client.util

import miragefairy2024.util.EventRegistry
import miragefairy2024.util.fire
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.WidgetSprites
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component

class LayeredImageButton(
    width: Int,
    height: Int,
    private val backgroundSprites: WidgetSprites?,
    private val foregroundSprites: WidgetSprites?,
// MIGRATION2612_0 ----- DELETE START ----- //
) : Button(0, 0, width, height, Component.empty(), {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
) : Button.Plain(0, 0, width, height, Component.empty(), {
// MIGRATION2612_0 +++++ ADD END +++++ */
    (it as LayeredImageButton).onClick.fire()
}, DEFAULT_NARRATION) {
    val onClick = EventRegistry<() -> Unit>()
    var selected = false

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderWidget(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick)
        if (backgroundSprites != null) guiGraphics.blitSprite(backgroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
        if (foregroundSprites != null) guiGraphics.blitSprite(foregroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractContents(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractContents(guiGraphics, mouseX, mouseY, partialTick)
        if (backgroundSprites != null) guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, backgroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
        if (foregroundSprites != null) guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, foregroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
