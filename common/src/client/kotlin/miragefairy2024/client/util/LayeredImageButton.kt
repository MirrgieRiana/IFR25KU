package miragefairy2024.client.util

import miragefairy2024.util.EventRegistry
import miragefairy2024.util.fire
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor // MIGRATION2612_868_ReplaceImport net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.network.chat.Component

class LayeredImageButton(
    width: Int,
    height: Int,
    private val backgroundSprites: WidgetSprites?,
    private val foregroundSprites: WidgetSprites?,
) : Button.Plain(0, 0, width, height, Component.empty(), {
    (it as LayeredImageButton).onClick.fire()
}, DEFAULT_NARRATION) {
    val onClick = EventRegistry<() -> Unit>()
    var selected = false

    override fun extractContents(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractContents(guiGraphics, mouseX, mouseY, partialTick)
        if (backgroundSprites != null) guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, backgroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
        if (foregroundSprites != null) guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, foregroundSprites.get(selected, isHoveredOrFocused), x, y, width, height)
    }
}
