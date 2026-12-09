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
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.entity.EquipmentSlot
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

/**
 * @param attackDamage wood: 6.0, stone: 7.0, gold: 6.0, iron: 6.0, diamond: 5.0, netherite: 5.0
 * @param attackSpeed wood: -3.2, stone: -3.2, gold: -3.0, iron: -3.1, diamond: -3.0, netherite: -3.0
 */
open class FairyAxeConfiguration(
    override val toolMaterialCard: ToolMaterialCard,
) : FairyMiningToolConfiguration() {
    override fun createItem(properties: Item.Properties) = FairyAxeItem(this, properties)

    init {
        // MIGRATION2612_0 ----- DELETE START ----- //
        this.attackDamage = -toolMaterialCard.toolMaterial.attackDamageBonus + 6F + toolMaterialCard.axeAttackDamageBonus
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        this.attackDamage = -toolMaterialCard.toolMaterial.attackDamageBonus() + 6F + toolMaterialCard.axeAttackDamageBonus
        // MIGRATION2612_0 +++++ ADD END +++++ */
        // 素材の採掘速度が4のとき-3.2、8のとき-3.0で線形補間
        // それ以外は平坦
        // MIGRATION2612_0 ----- DELETE START ----- //
        val a = ((toolMaterialCard.toolMaterial.speed atLeast 4F atMost 8F) - 4F) / 4F
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val a = ((toolMaterialCard.toolMaterial.speed() atLeast 4F atMost 8F) - 4F) / 4F
        // MIGRATION2612_0 +++++ ADD END +++++ */
        this.attackSpeed = -3.2F + 0.2F * a
        this.tags += ItemTags.AXES
        this.tags += ConventionalItemTags.MELEE_WEAPON_TOOLS
        this.effectiveBlockTags += BlockTags.MINEABLE_WITH_AXE
    }
}

class FairyAxeItem(override val configuration: FairyAxeConfiguration, settings: Properties) :
    // MIGRATION2612_0 ----- DELETE START ----- //
    AxeItem(configuration.toolMaterialCard.toolMaterial, settings.attributes(createAttributes(configuration.toolMaterialCard.toolMaterial, configuration.attackDamage, configuration.attackSpeed))),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    AxeItem(configuration.toolMaterialCard.toolMaterial, configuration.attackDamage, configuration.attackSpeed, settings),
    // MIGRATION2612_0 +++++ ADD END +++++ */
    FairyToolItem,
    ModifyItemEnchantmentsHandler {

    override fun mineBlock(stack: ItemStack, level: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        super.mineBlock(stack, level, state, pos, miner)
        postMineImpl(stack, level, state, pos, miner)
        return true
    }

    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
        super.hurtEnemy(stack, target, attacker)
        postHitImpl(stack, target, attacker)
        return true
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

    override fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) = modifyItemEnchantmentsImpl(itemStack, mutableItemEnchantments, enchantmentLookup)

    override fun isFoil(stack: ItemStack) = super.isFoil(stack) || hasGlintImpl(stack)

}
