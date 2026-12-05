package miragefairy2024.client.migration

import net.minecraft.client.gui.Font
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.FormattedCharSequence

fun GuiGraphicsExtractor.drawCenteredString__MIGRATION2612_886_ReplaceMethod(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int) = /* MIGRATION2612_886_ReplaceMethod this.centeredText(font, text, x, y, color) */ this.drawCenteredString(font, text, x, y, color)
