package miragefairy2024.mod.tool.items

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.mod.common.BlockPosesOutline
import miragefairy2024.mod.common.RenderBlockPosesOutlineContext
import miragefairy2024.mod.common.RenderBlockPosesOutlineListenerItem
import miragefairy2024.mod.enchantment.EnchantmentCard
import miragefairy2024.mod.enchantment.SCYTHE_ITEM_TAG
import miragefairy2024.mod.enchantment.contents.withStickyMining
import miragefairy2024.mod.magicplant.MagicPlantBlock
import miragefairy2024.mod.magicplant.PostTryPickHandlerItem
import miragefairy2024.mod.tool.FairyMiningToolConfiguration
import miragefairy2024.mod.tool.ToolMaterialCard
import miragefairy2024.mod.tool.effects.areaMining
import miragefairy2024.mod.tool.effects.enchantment
import miragefairy2024.util.Translation
import miragefairy2024.util.invoke
import miragefairy2024.util.lazySuccessInteractionResultOf
import miragefairy2024.util.spaceVisitor
import miragefairy2024.util.text
import miragefairy2024.util.toBox
import miragefairy2024.util.toRomanText
import miragefairy2024.util.yellow
import net.minecraft.core.BlockBox
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.server.level.ServerLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BlockTags
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.SwordItem
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.TooltipFlag
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.component.Weapon
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CaveVines
import net.minecraft.world.level.block.SweetBerryBushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import java.util.function.Consumer

open class FairyScytheConfiguration(
    override val toolMaterialCard: ToolMaterialCard,
    private val range: Int = 1
) : FairyMiningToolConfiguration() {
    override fun createItem(properties: Item.Properties) = FairyScytheItem(this, range, properties)

    init {
        this.attackDamage = 4.0F
        this.attackSpeed = -3.2F
        this.magicMiningDamage = 0.2
        this.attackDurabilityCost = 2
        this.areaMining(range, range, range)
        this.enchantment(EnchantmentCard.AREA_MINING_ACCELERATION.key, 3)
        this.tags += SCYTHE_ITEM_TAG
        this.superEffectiveBlocks += Blocks.COBWEB
        this.effectiveBlockTags += BlockTags.SWORD_EFFICIENT
    }
}

class FairyScytheItem(override val configuration: FairyScytheConfiguration, range: Int, settings: Properties) :
    ScytheItem(configuration.toolMaterialCard, configuration.attackDamage, configuration.attackSpeed, range, settings),
    FairyToolItem,
    ModifyItemEnchantmentsHandler {

    override fun mineBlock(stack: ItemStack, level: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        super.mineBlock(stack, level, state, pos, miner)
        postMineImpl(stack, level, state, pos, miner)
        return true
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        super.hurtEnemy(stack, target, attacker)
        postHitImpl(stack, target, attacker)
        // MIGRATION2612_0 ----- DELETE START ----- //
        return true
        // MIGRATION2612_0 ----- DELETE END ----- //
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slot: Int, selected: Boolean) {
        super.inventoryTick(stack, level, entity, slot, selected)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun inventoryTick(stack: ItemStack, level: ServerLevel, entity: Entity, slot: EquipmentSlot?) {
        super.inventoryTick(stack, level, entity, slot)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        inventoryTickImpl(stack, level, entity)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) = modifyItemEnchantmentsImpl(itemStack, mutableItemEnchantments, enchantmentLookup)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun modifyItemEnchantments(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) = modifyItemEnchantmentsImpl(itemInstance, mutableItemEnchantments, enchantmentLookup)
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun isFoil(stack: ItemStack) = super.isFoil(stack) || hasGlintImpl(stack)

}

// MIGRATION2612_0 ----- DELETE START ----- //
open class ScytheItem(toolMaterialCard: ToolMaterialCard, attackDamage: Float, attackSpeed: Float, private val range: Int, settings: Properties) : SwordItem(toolMaterialCard.tier, settings.attributes(createAttributes(toolMaterialCard.tier, attackDamage.toInt(), attackSpeed))), PostTryPickHandlerItem, RenderBlockPosesOutlineListenerItem {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
open class ScytheItem(toolMaterialCard: ToolMaterialCard, attackDamage: Float, attackSpeed: Float, private val range: Int, settings: Properties) : Item(settings.sword(toolMaterialCard.toolMaterial, attackDamage.toInt().toFloat(), attackSpeed).component(DataComponents.WEAPON, Weapon(2))), PostTryPickHandlerItem, RenderBlockPosesOutlineListenerItem {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val DESCRIPTION_TRANSLATION = Translation({ "item.${MirageFairy2024.identifier("scythe").toLanguageKey()}.description" }, "Perform area harvesting when used %s", "使用時、範囲収穫 %s")
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val builder = Consumer<Component> { tooltipComponents += it }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(itemStack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.accept(text { DESCRIPTION_TRANSLATION(range.toRomanText()).yellow })
    }

    private fun getHarvestHandler(level: Level, blockPos: BlockPos): ((Player, ItemStack, BlockHitResult) -> Boolean)? {
        val targetBlockState = level.getBlockState(blockPos)
        return when (val targetBlock = targetBlockState.block) {
            is MagicPlantBlock -> {
                { user, toolItemStack, _ ->
                    targetBlock.tryPick(level, blockPos, user, toolItemStack, true, false)
                }
            }

            is SweetBerryBushBlock, is CaveVines -> {
                { user, _, blockHitResult ->
                    val offset = blockPos.subtract(blockHitResult.blockPos)
                    val result = targetBlockState.useWithoutItem(level, user, BlockHitResult(blockHitResult.location.add(offset.x.toDouble(), offset.y.toDouble(), offset.z.toDouble()), blockHitResult.direction, blockPos, false))
                    result.consumesAction()
                }
            }

            else -> null
        }
    }

    override fun getBlockPoses(hand: InteractionHand, context: RenderBlockPosesOutlineContext): BlockPosesOutline? {
        val level = context.level
        if (context.player.isShiftKeyDown) return null // スニーク中は範囲収穫を行わないのだ～🌱

        val blockHitResult = getPlayerPOVHitResult(level, context.player, ClipContext.Fluid.NONE)
        val blockPos = blockHitResult.blockPos

        /**
         * 狙ったブロックを中心とする立方体のうち、遮蔽を越えずに辿り着けて、かつ収穫の対象になりうる位置を返すのだ～🌱
         * 範囲の求め方は、[miragefairy2024.mod.tool.items.ScytheItem.use]と揃えるのだ～🌱
         * ただし、実際に収穫が起こるかどうかは対象のブロックに尋ねるまで分からないから、まだ実っていないものも含むのだ～🌱
         */
        fun getHarvestBlockPoses(): Set<BlockPos> {
            val region = BlockBox.of(blockPos.offset(-range, -range, -range), blockPos.offset(range, range, range))
            return spaceVisitor(level, blockPos) { it in region }
                .map { it.second }
                .filter { getHarvestHandler(level, it) != null }
                .toSet()
        }

        return BlockPosesOutline(
            blockPos.relative(blockHitResult.direction),
            getHarvestBlockPoses(),
            0x00FF00,
        )
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult {
    // MIGRATION2612_0 +++++ ADD END +++++ */

        if (!user.isShiftKeyDown) {
            val itemStack = user.getItemInHand(hand)
            val blockHitResult = getPlayerPOVHitResult(level, user, ClipContext.Fluid.NONE)
            val blockPos = blockHitResult.blockPos
            val region = BlockBox.of(blockPos.offset(-range, -range, -range), blockPos.offset(range, range, range))
            var effective = false
            withStickyMining(level, blockPos.toBox().inflate(range.toDouble()), user, itemStack) {
                spaceVisitor(level, blockPos) { it in region }.forEach { (_, targetBlockPos) ->
                    val handler = getHarvestHandler(level, targetBlockPos)
                    if (handler != null) {
                        if (handler(user, itemStack, blockHitResult)) {
                            effective = true
                        }
                    }
                }
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (effective) return InteractionResultHolder(lazySuccessInteractionResultOf(level.isClientSide()), itemStack)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (effective) return lazySuccessInteractionResultOf(level.isClientSide())
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }

        return super.use(level, user, hand)
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    override fun postHurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        stack.hurtAndBreak(2, attacker, EquipmentSlot.MAINHAND)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    override fun mineBlock(stack: ItemStack, level: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        val tool = stack.get(DataComponents.TOOL) ?: return false
        if (!level.isClientSide() && tool.damagePerBlock > 0) {
            val damageRate = if (state.getDestroySpeed(level, pos) != 0.0F) 0.5F else 0.1F
            if (miner.random.nextFloat() < damageRate) {
                stack.hurtAndBreak(tool.damagePerBlock, miner, EquipmentSlot.MAINHAND)
            }
        }
        return true
    }

    override fun postTryPick(level: Level, blockPos: BlockPos, player: Player?, itemStack: ItemStack, succeed: Boolean) {
        if (level.isClientSide()) return
        if (player?.isShiftKeyDown == true) return
        val region = BlockBox.of(blockPos.offset(-range, -range, -range), blockPos.offset(range, range, range))
        withStickyMining(level, blockPos.toBox().inflate(range.toDouble()), player, itemStack) {
            spaceVisitor(level, blockPos, visitOrigins = false) { it in region }.forEach { (_, targetBlockPos) ->
                val targetBlockState = level.getBlockState(targetBlockPos)
                val targetBlock = targetBlockState.block
                if (targetBlock is MagicPlantBlock) {
                    targetBlock.tryPick(level, targetBlockPos, player, itemStack, true, false)
                }
            }
        }
    }
}
