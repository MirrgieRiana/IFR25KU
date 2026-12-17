package miragefairy2024.mod.fairy

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.materials.APPEARANCE_RATE_BONUS_TRANSLATION
import miragefairy2024.util.Chance
import miragefairy2024.util.CondensedItem
import miragefairy2024.util.Translation
import miragefairy2024.util.blue
import miragefairy2024.util.compressWeight
import miragefairy2024.util.enJa
import miragefairy2024.util.filled
import miragefairy2024.util.getOrCreate
import miragefairy2024.util.invoke
import miragefairy2024.util.mutate
import miragefairy2024.util.obtain
import miragefairy2024.util.plus
import miragefairy2024.util.randomInt
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerLegacyAttachmentSync
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.removeItemStackFromMainInventoryAndOffhand
import miragefairy2024.util.text
import miragefairy2024.util.weightedRandom
import miragefairy2024.util.yellow
import mirrg.kotlin.helium.Single
import mirrg.kotlin.helium.cmp
import mirrg.kotlin.hydrogen.formatAs
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory as ExtendedMenuProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.UseAnim as ItemUseAnimation
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.world.item.component.TooltipDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.Level
import java.math.BigInteger
import java.math.RoundingMode
import java.util.function.Consumer
import kotlin.math.pow

private val identifier = MirageFairy2024.identifier("mirage_flour")
val MIRAGE_FLOUR_DESCRIPTION_USE_TRANSLATION = Translation({ "item.${identifier.toLanguageKey()}.description.use" }, "Use and hold to summon fairies", "使用時、長押しで妖精を連続召喚")
val MIRAGE_FLOUR_DESCRIPTION_SNEAKING_USE_TRANSLATION = Translation({ "item.${identifier.toLanguageKey()}.description.sneaking_use" }, "Use while sneaking to show loot table", "スニーク中に使用時、提供割合を表示")

val FAIRY_HISTORY_CONTAINER_ATTACHMENT_TYPE: AttachmentType<FairyHistoryContainer> = AttachmentRegistry.create(MirageFairy2024.identifier("fairy_history_container")) {
    it.persistent(FairyHistoryContainer.CODEC)
    it.initializer(::FairyHistoryContainer)
    it.syncWith(FairyHistoryContainer.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
    it.copyOnDeath()
}

context(_: ModContext)
fun initRandomFairySummoning() {
    MIRAGE_FLOUR_DESCRIPTION_USE_TRANSLATION.enJa()
    MIRAGE_FLOUR_DESCRIPTION_SNEAKING_USE_TRANSLATION.enJa()
    // MIGRATION2612_0 ----- DELETE START ----- //
    FAIRY_HISTORY_CONTAINER_ATTACHMENT_TYPE.registerLegacyAttachmentSync()
    // MIGRATION2612_0 ----- DELETE END ----- //
}

class RandomFairySummoningItem(val appearanceRateBonus: Double, settings: Properties) : Item(settings) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val builder = Consumer<Component> { tooltipComponents += it }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(itemStack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.accept(text { (APPEARANCE_RATE_BONUS_TRANSLATION() + ": x"() + (appearanceRateBonus formatAs "%.3f").replace("""\.?0+$""".toRegex(), "")()).blue })
        builder.accept(text { MIRAGE_FLOUR_DESCRIPTION_USE_TRANSLATION().yellow })
        builder.accept(text { MIRAGE_FLOUR_DESCRIPTION_SNEAKING_USE_TRANSLATION().yellow })
    }

    override fun getUseAnimation(stack: ItemStack) = ItemUseAnimation.BOW
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 72000 // 1時間

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val itemStack = user.getItemInHand(hand)
        if (!user.isShiftKeyDown) {

            // 使用開始
            user.startUsingItem(hand)

            // MIGRATION2612_0 ----- DELETE START ----- //
            return InteractionResultHolder.consume(itemStack)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return InteractionResult.CONSUME
            // MIGRATION2612_0 +++++ ADD END +++++ */
        } else {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (level.isClientSide()) return InteractionResultHolder.success(itemStack)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (level.isClientSide()) return InteractionResult.SUCCESS
            // MIGRATION2612_0 +++++ ADD END +++++ */

            val motifSet: Set<Motif> = getCommonMotifSet(user) + user.fairyDreamContainer.getOrCreate().entries
            val chanceTable = motifSet.toChanceTable(appearanceRateBonus)
                .compressWeight()
                .map { CondensedMotifChance(it.item.item.createFairyItemStack(), it) }
                .sortedWith(CondensedMotifChanceComparator.reversed())

            user.openMenu(object : ExtendedMenuProvider<List<CondensedMotifChance>> {
                override fun createMenu(syncId: Int, playerInventory: Inventory, player: Player) = MotifTableScreenHandler(syncId, chanceTable)
                override fun getDisplayName() = itemStack.hoverName
                override fun getScreenOpeningData(player: ServerPlayer) = chanceTable
            })
            // MIGRATION2612_0 ----- DELETE START ----- //
            return InteractionResultHolder.consume(itemStack)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return InteractionResult.CONSUME
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun onUseTick(level: Level, user: LivingEntity, stack: ItemStack, remainingUseTicks: Int) {
        if (level.isClientSide()) return
        if (user !is ServerPlayer) return

        run {
            var t = 72000 - remainingUseTicks

            if (t < 40) {
                return@run
            }
            t -= 40

            if (t < 8 * 4) {
                if (t % 8 == 0) craft(user, stack)
                return@run
            }
            t -= 8 * 4

            if (t < 4 * 8) {
                if (t % 4 == 0) craft(user, stack)
                return@run
            }
            t -= 4 * 8

            if (t < 2 * 16) {
                if (t % 2 == 0) craft(user, stack)
                return@run
            }
            t -= 2 * 16

            craft(user, stack)
        }

        if (stack.isEmpty) user.stopUsingItem()

    }

    private fun craft(player: ServerPlayer, itemStack: ItemStack) {
        val level = player.level()

        // 消費
        if (!player.isCreative) {
            val sampleItemStack = itemStack.copy()
            itemStack.shrink(1)
            if (itemStack.isEmpty) {
                val foundItemStack = player.removeItemStackFromMainInventoryAndOffhand(sampleItemStack)
                if (foundItemStack != null) itemStack.count = foundItemStack.count
            }
        }

        // モチーフの判定
        val motifSet: Set<Motif> = getCommonMotifSet(player) + player.fairyDreamContainer.getOrCreate().entries

        // 抽選
        val result = getRandomFairy(level.random, motifSet, appearanceRateBonus) ?: return

        // 入手
        player.obtain(result.motif.createFairyItemStack(condensation = result.condensation, count = result.count))

        // 妖精召喚履歴に追加
        player.fairyHistoryContainer.mutate(FairyHistoryContainer::copy) { it[result.motif] += result.condensation * result.count.toBigInteger() }

        // エフェクト
        level.playSound(null, player.x, player.y, player.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F)

    }
}

class RandomFairyResult(val motif: Motif, val condensation: BigInteger, val count: Int)

fun getRandomFairy(random: RandomSource, motifSet: Set<Motif>, appearanceRateBonus: Double): RandomFairyResult? {

    // 提供割合の生成
    val chanceTable = motifSet.toChanceTable(appearanceRateBonus)
        .compressWeight()
        .map { Chance(it.weight, Single(CondensedMotifChance(it.item.item.createFairyItemStack(), it))) }
        .filled { Single(null) }

    // ガチャ
    val condensedMotif = chanceTable.weightedRandom(random)?.first ?: return null

    // actualCondensation は condensation を超えない最大の3の整数乗
    // condensation = 11.46 の場合、 actualCondensation = 9
    val actualCondensation = getNiceCondensation(condensedMotif.item.item.count).second

    // 上の場合、 count ≒ 1.27
    val count = condensedMotif.item.item.count / actualCondensation.toDouble()
    val actualCount = random.randomInt(count)

    return RandomFairyResult(
        motif = condensedMotif.item.item.item,
        condensation = actualCondensation,
        count = actualCount,
    )
}

fun getCommonMotifSet(player: Player): Set<Motif> {
    val biome = player.level().getBiome(player.blockPosition())
    return COMMON_MOTIF_RECIPES.filter { it.biomeCondition.test(biome) }.map { it.motif }.toSet()
}

fun Iterable<Motif>.toChanceTable(amplifier: Double = 1.0) = this.map { Chance((1.0 / 3.0).pow(it.rare - 1) * amplifier, it) } // 通常花粉・レア度1で100%になる

class CondensedMotifChance(val showingItemStack: ItemStack, val item: Chance<CondensedItem<Motif>>)

object CondensedMotifChanceComparator : Comparator<CondensedMotifChance> {
    override fun compare(o1: CondensedMotifChance, o2: CondensedMotifChance): Int {
        (o1.item.weight cmp o2.item.weight).let { if (it != 0) return it }
        (o1.item.item.count cmp o2.item.item.count).let { if (it != 0) return it }
        (o1.item.item.item.getIdentifier()!! cmp o2.item.item.item.getIdentifier()!!).let { if (it != 0) return it }
        return 0
    }
}

fun getNiceCondensation(value: Double) = getNiceCondensation(value.toBigDecimal().setScale(0, RoundingMode.FLOOR).toBigIntegerExact())

/** (power, niceCondensation) */
fun getNiceCondensation(value: BigInteger): Pair<Int, BigInteger> {
    if (value < BigInteger.ONE) return Pair(0, BigInteger.ONE)

    var power = 0
    var t = BigInteger.ONE
    while (true) {
        val nextT = t * 3.toBigInteger()
        if (nextT > value) return Pair(power, t)
        power++
        t = nextT
    }
}
