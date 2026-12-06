package miragefairy2024.mod.materials.contents

import miragefairy2024.MirageFairy2024
import miragefairy2024.util.Translation
import miragefairy2024.util.createItemStack
import miragefairy2024.util.invoke
import miragefairy2024.util.obtain
import miragefairy2024.util.plus
import miragefairy2024.util.red
import miragefairy2024.util.text
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.util.StringUtil
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.Items
import net.minecraft.world.item.TooltipFlag
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.UseAnim as ItemUseAnimation
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemUseAnimation
// MIGRATION2612_0 +++++ ADD END +++++ */
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.TooltipDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
/* MIGRATION2612_0 +++++ ADD START +++++ //
import java.util.function.Consumer
// MIGRATION2612_0 +++++ ADD END +++++ */

class DrinkItem(settings: Properties, private val flaming: Int? = null) : FoodItem(settings) {
    companion object {
        val FLAMING_TRANSLATION = Translation({ "item.${MirageFairy2024.identifier("drink").toLanguageKey()}.burning" }, "Flaming", "炎上")
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        if (flaming != null) tooltipComponents += text { (FLAMING_TRANSLATION() + " (${StringUtil.formatTickDuration(flaming * 20, context.tickRate())}"() + ")"()).red }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(itemStack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag)

        if (flaming != null) builder.accept(text { (FLAMING_TRANSLATION() + " (${StringUtil.formatTickDuration(flaming * 20, context.tickRate())}"() + ")"()).red })
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun finishUsingItem(stack: ItemStack, level: Level, user: LivingEntity): ItemStack {
        super.finishUsingItem(stack, level, user)
        if (user is ServerPlayer) CriteriaTriggers.CONSUME_ITEM.trigger(user, stack)
        if (user is Player) user.awardStat(Stats.ITEM_USED.get(this))
        user.gameEvent(GameEvent.DRINK)
        if (!level.isClientSide) {
            if (flaming != null) user.igniteForSeconds(flaming.toFloat())
        }
        return if (stack.isEmpty) {
            Items.GLASS_BOTTLE.createItemStack()
        } else {
            if (user !is Player || !user.abilities.instabuild) user.obtain(Items.GLASS_BOTTLE.createItemStack())
            stack
        }
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32
    override fun getUseAnimation(stack: ItemStack) = ItemUseAnimation.DRINK
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> = ItemUtils.startUsingInstantly(level, user, hand)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult = ItemUtils.startUsingInstantly(level, user, hand)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
