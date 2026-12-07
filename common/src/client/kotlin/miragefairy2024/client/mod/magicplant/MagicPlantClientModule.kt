package miragefairy2024.client.mod.magicplant

import miragefairy2024.ModContext
import miragefairy2024.client.mixins.api.RenderingEvent
import miragefairy2024.client.util.stack
import miragefairy2024.mod.magicplant.CreativeGeneAmpouleItem
import miragefairy2024.mod.magicplant.MagicPlantSeedItem
import miragefairy2024.mod.magicplant.getTraitStacks
import miragefairy2024.mod.magicplant.minus
import miragefairy2024.mod.magicplant.negativeBitCount
import miragefairy2024.mod.magicplant.positiveBitCount
import miragefairy2024.mod.magicplant.texture
import miragefairy2024.util.register
import mirrg.kotlin.hydrogen.argbOf
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.RenderType
// MIGRATION2612_0 ----- DELETE END ----- //

context(_: ModContext)
fun initMagicPlantClientModule() {
    RenderingEvent.RENDER_ITEM_DECORATIONS.register { graphics, font, stack, x, y, text ->
        if (stack.item !is CreativeGeneAmpouleItem) return@register

        val traitStacks = stack.getTraitStacks() ?: return@register
        val traitStack = traitStacks.traitStackList.firstOrNull() ?: return@register
        val texture = traitStack.trait.texture

        graphics.pose().stack {
            graphics.pose().translate(x.toFloat() + 8.0F, y.toFloat() + 8.0F, 200.0F)
            graphics.pose().scale(0.25F, 0.25F, 1.0F)
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.blit(texture, 0, 0, 0F, 0F, 32, 32, 32, 32)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0F, 0F, 32, 32, 32, 32)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    RenderingEvent.RENDER_ITEM_DECORATIONS.register { graphics, font, stack, x, y, text ->
        if (stack.item !is MagicPlantSeedItem) return@register

        val player = Minecraft.getInstance().player ?: return@register
        val otherItemStack = player.mainHandItem
        if (otherItemStack === stack) return@register

        val traitStacks = stack.getTraitStacks() ?: return@register
        val otherTraitStacks = if (otherItemStack.item is MagicPlantSeedItem) otherItemStack.getTraitStacks() ?: return@register else return@register
        val plusBitCount = (traitStacks - otherTraitStacks).positiveBitCount + (otherTraitStacks - traitStacks).negativeBitCount
        val minusBitCount = (otherTraitStacks - traitStacks).positiveBitCount + (traitStacks - otherTraitStacks).negativeBitCount

        graphics.pose().stack {
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.fill(RenderType.guiOverlay(), x, y, x + 16, y + 8, 0x888B8B8B.toInt())
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.fill(x, y, x + 16, y + 8, 0x888B8B8B.toInt())
            // MIGRATION2612_0 +++++ ADD END +++++ */
            graphics.pose().translate(0.0F, 0.0F, 200.0F)
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (plusBitCount > 0) graphics.drawString(font, "$plusBitCount", x, y, argbOf(0xFF, ChatFormatting.GREEN.color!!), false)
            if (minusBitCount > 0) graphics.drawString(font, "$minusBitCount", x + 19 - 2 - font.width("$minusBitCount"), y, argbOf(0xFF, ChatFormatting.DARK_RED.color!!), false)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (plusBitCount > 0) graphics.text(font, "$plusBitCount", x, y, argbOf(0xFF, ChatFormatting.GREEN.color!!), false)
            if (minusBitCount > 0) graphics.text(font, "$minusBitCount", x + 19 - 2 - font.width("$minusBitCount"), y, argbOf(0xFF, ChatFormatting.DARK_RED.color!!), false)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }
}
