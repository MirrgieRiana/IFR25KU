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

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: String?, x: Int, y: Int, color: Int, shadow: Boolean): Int = /* MIGRATION2612_886_ReplaceMethod this.text(font, text, x, y, color, shadow) */ this.drawString(font, text, x, y, color, shadow)

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int): Int = /* MIGRATION2612_886_ReplaceMethod this.text(font, text, x, y, color) */ this.drawString(font, text, x, y, color)

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, shadow: Boolean): Int = /* MIGRATION2612_886_ReplaceMethod this.text(font, text, x, y, color, shadow) */ this.drawString(font, text, x, y, color, shadow)

fun GuiGraphicsExtractor.drawString__MIGRATION2612_886_ReplaceMethod(font: Font, text: Component, x: Int, y: Int, color: Int, shadow: Boolean): Int = /* MIGRATION2612_886_ReplaceMethod this.text(font, text, x, y, color, shadow) */ this.drawString(font, text, x, y, color, shadow)

fun GuiGraphicsExtractor.drawCenteredString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int) = /* MIGRATION2612_886_ReplaceMethod this.centeredText(font, text, x, y, color) */ this.drawCenteredString(font, text, x, y, color)

fun GuiGraphicsExtractor.renderOutline__MIGRATION2612_886_ReplaceMethod(x: Int, y: Int, width: Int, height: Int, color: Int) = /* MIGRATION2612_886_ReplaceMethod this.outline(x, y, width, height, color) */ this.renderOutline(x, y, width, height, color)

fun GuiGraphicsExtractor.renderFakeItem__MIGRATION2612_886_ReplaceMethod(stack: ItemStack, x: Int, y: Int) = /* MIGRATION2612_886_ReplaceMethod this.fakeItem(stack, x, y) */ this.renderFakeItem(stack, x, y)

fun GuiGraphicsExtractor.renderItemDecorations__MIGRATION2612_886_ReplaceMethod(font: Font?, stack: ItemStack, x: Int, y: Int) = /* MIGRATION2612_886_ReplaceMethod this.itemDecorations(font, stack, x, y) */ this.renderItemDecorations(font, stack, x, y)

fun GuiGraphicsExtractor.renderTooltip__MIGRATION2612_886_ReplaceMethod(font: Font, lines: List<Component>, tooltip: Optional<TooltipComponent>, x: Int, y: Int) = /* MIGRATION2612_886_ReplaceMethod this.setTooltipForNextFrame(font, lines, tooltip, x, y) */ this.renderTooltip(font, lines, tooltip, x, y)

fun GuiGraphicsExtractor.blit__MIGRATION2612_886_ReplaceMethod(texture: Identifier, x: Int, y: Int, u: Float, v: Float, width: Int, height: Int, textureWidth: Int, textureHeight: Int) = /* MIGRATION2612_886_ReplaceMethod this.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight) */ this.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight)
