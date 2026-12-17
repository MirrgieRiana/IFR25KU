package miragefairy2024.mod.tool.items

import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.mod.tool.FairyMiningToolConfiguration
import miragefairy2024.mod.tool.ToolMaterialCard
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
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ShovelItem
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

open class FairyShovelConfiguration(
    override val toolMaterialCard: ToolMaterialCard,
) : FairyMiningToolConfiguration() {
    override fun createItem(properties: Item.Properties) = FairyShovelItem(this, properties)

    init {
        this.attackDamage = 1.5F
        this.attackSpeed = -3.0F
        this.tags += ItemTags.SHOVELS
        this.effectiveBlockTags += BlockTags.MINEABLE_WITH_SHOVEL
    }
}

class FairyShovelItem(override val configuration: FairyShovelConfiguration, settings: Properties) :
    // MIGRATION2612_0 ----- DELETE START ----- //
    ShovelItem(configuration.toolMaterialCard.tier, settings.attributes(createAttributes(configuration.toolMaterialCard.tier, configuration.attackDamage, configuration.attackSpeed))),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    ShovelItem(configuration.toolMaterialCard.toolMaterial, configuration.attackDamage, configuration.attackSpeed, settings),
    // MIGRATION2612_0 +++++ ADD END +++++ */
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
