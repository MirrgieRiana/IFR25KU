package miragefairy2024.client.migration

import net.minecraft.client.gui.Font
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.ItemStack
import java.util.Optional

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: String?, x: Int, y: Int, color: Int, shadow: Boolean) {
    if (text == null) return
    this.text(font, text, x, y, color, shadow)
}

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int) = this.text(font, text, x, y, color)

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, shadow: Boolean) = this.text(font, text, x, y, color, shadow)

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: Component, x: Int, y: Int, color: Int, shadow: Boolean) = this.text(font, text, x, y, color, shadow)

fun GuiGraphicsExtractor.drawCenteredString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int) = this.centeredText(font, text, x, y, color)

fun GuiGraphicsExtractor.renderOutline__MIGRATION2612_886_ReplaceMethod(x: Int, y: Int, width: Int, height: Int, color: Int) = this.outline(x, y, width, height, color)

fun GuiGraphicsExtractor.renderFakeItem__MIGRATION2612_886_ReplaceMethod(stack: ItemStack, x: Int, y: Int) = this.fakeItem(stack, x, y)

fun GuiGraphicsExtractor.renderItemDecorations__MIGRATION2612_886_ReplaceMethod(font: Font, stack: ItemStack, x: Int, y: Int) = this.itemDecorations(font, stack, x, y)

fun GuiGraphicsExtractor.renderTooltip__MIGRATION2612_886_ReplaceMethod(font: Font, lines: List<Component>, tooltip: Optional<TooltipComponent>, x: Int, y: Int) = this.setTooltipForNextFrame(font, lines, tooltip, x, y)

fun GuiGraphicsExtractor.blit__MIGRATION2612_886_ReplaceMethod(texture: Identifier, x: Int, y: Int, u: Float, v: Float, width: Int, height: Int, textureWidth: Int, textureHeight: Int) = this.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight)
