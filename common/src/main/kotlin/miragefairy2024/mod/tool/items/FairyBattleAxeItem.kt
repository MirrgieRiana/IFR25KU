package miragefairy2024.mod.tool.items

import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.mod.tool.FairyMiningToolConfiguration
import miragefairy2024.mod.tool.ToolMaterialCard
import mirrg.kotlin.helium.atLeast
import mirrg.kotlin.helium.atMost
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.server.level.ServerLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

open class FairyBattleAxeConfiguration(
    override val toolMaterialCard: ToolMaterialCard,
) : FairyMiningToolConfiguration() {
    override fun createItem(properties: Item.Properties) = FairyBattleAxeItem(this, properties)

    init {
        this.attackDamage = -toolMaterialCard.attackDamageBonus + 7F + toolMaterialCard.axeAttackDamageBonus
        // 素材の採掘速度が4のとき-3.2、8のとき-3.0で線形補間
        // それ以外は平坦
        val a = ((toolMaterialCard.speed atLeast 4F atMost 8F) - 4F) / 4F
        this.attackSpeed = -3.2F + 0.2F * a
        this.miningDamage = 2
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        this.itemDamagePerAttackOverride = 1
        // MIGRATION2612_0 +++++ ADD END +++++ */
        this.tags += ItemTags.AXES
        this.tags += ConventionalItemTags.MELEE_WEAPON_TOOLS
        this.effectiveBlockTags += BlockTags.MINEABLE_WITH_AXE
    }
}

class FairyBattleAxeItem(override val configuration: FairyBattleAxeConfiguration, settings: Properties) :
    BattleAxeItem(configuration.toolMaterialCard, configuration.attackDamage, configuration.attackSpeed, settings),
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
open class BattleAxeItem(toolMaterialCard: ToolMaterialCard, attackDamage: Float, attackSpeed: Float, settings: Properties) : AxeItem(toolMaterialCard.tier, settings.attributes(createAttributes(toolMaterialCard.tier, attackDamage, attackSpeed))) {
    override fun postHurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND)
    }
}
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
open class BattleAxeItem(toolMaterialCard: ToolMaterialCard, attackDamage: Float, attackSpeed: Float, settings: Properties) : AxeItem(toolMaterialCard.toolMaterial, attackDamage, attackSpeed, settings)
// MIGRATION2612_0 +++++ ADD END +++++ */
