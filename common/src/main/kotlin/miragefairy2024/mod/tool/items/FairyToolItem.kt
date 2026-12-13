package miragefairy2024.mod.tool.items

import miragefairy2024.ModContext
import miragefairy2024.mod.tool.ToolConfiguration
import miragefairy2024.util.enJa
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.Tool
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.Weapon
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

context(_: ModContext)
fun initFairyToolItem() {
    ScytheItem.DESCRIPTION_TRANSLATION.enJa()
    ShootingStaffItem.NOT_ENOUGH_EXPERIENCE_TRANSLATION.enJa()
    ShootingStaffItem.DESCRIPTION_TRANSLATION.enJa()
    BuildersRodItem.DESCRIPTION_TRANSLATION.enJa()
    BuildersRodItem.NO_PLACEABLE_BLOCK_TRANSLATION.enJa()
    UncreationRodItem.DESCRIPTION_TRANSLATION.enJa()
    UncreationRodItem.DESCRIPTION_SNEAKING_USE_TRANSLATION.enJa()
}


// MIGRATION2612_0 ----- DELETE START ----- //
class FairyToolProperties(private val tool: Tool) : Item.Properties() {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class FairyToolProperties(private val rules: List<Tool.Rule>, private val miningDamage: Int, private val itemDamagePerAttackOverride: Int?) : Item.Properties() {
// MIGRATION2612_0 +++++ ADD END +++++ */
    override fun <T : Any> component(component: DataComponentType<T>, value: T): Item.Properties {
        // MIGRATION2612_0 ----- DELETE START ----- //
        return if (component == DataComponents.TOOL) {
            super.component(DataComponents.TOOL, tool)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return if (component == DataComponents.TOOL && value is Tool) {
            super.component(DataComponents.TOOL, Tool(rules, 1F, miningDamage, value.canDestroyBlocksInCreative()))
        } else if (component == DataComponents.WEAPON && value is Weapon && itemDamagePerAttackOverride != null) {
            super.component(DataComponents.WEAPON, Weapon(itemDamagePerAttackOverride, value.disableBlockingForSeconds()))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        } else {
            super.component(component, value)
        }
    }
}

interface FairyToolItem {
    val configuration: ToolConfiguration
}


fun <I> I.postMineImpl(stack: ItemStack, level: Level, state: BlockState, pos: BlockPos, miner: LivingEntity) where I : Item, I : FairyToolItem {
    configuration.onPostMineListeners.forEach {
        it(this, stack, level, state, pos, miner)
    }
}

fun <I> I.onAfterBreakBlock(level: Level, player: Player, pos: BlockPos, state: BlockState, blockEntity: BlockEntity?, tool: ItemStack) where I : Item, I : FairyToolItem {
    configuration.onAfterBreakBlockListeners.forEach {
        it(this, level, player, pos, state, blockEntity, tool)
    }
}

fun <I> I.postHitImpl(@Suppress("UNUSED_PARAMETER") stack: ItemStack, target: LivingEntity, attacker: LivingEntity) where I : Item, I : FairyToolItem {

}

fun <I> I.onKilled(entity: LivingEntity, attacker: LivingEntity, damageSource: DamageSource) where I : Item, I : FairyToolItem {
    configuration.onKilledListeners.forEach {
        it(this, entity, attacker, damageSource)
    }
}

fun <I> I.inventoryTickImpl(stack: ItemStack, level: Level, entity: Entity) where I : Item, I : FairyToolItem {
    configuration.onInventoryTickListeners.forEach {
        it(this, stack, level, entity)
    }
}

// MIGRATION2612_0 ----- DELETE START ----- //
fun <I> I.modifyItemEnchantmentsImpl(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) where I : Item, I : FairyToolItem {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun <I> I.modifyItemEnchantmentsImpl(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) where I : Item, I : FairyToolItem {
// MIGRATION2612_0 +++++ ADD END +++++ */
    configuration.modifyItemEnchantmentsHandlers.forEach {
        // MIGRATION2612_0 ----- DELETE START ----- //
        it.modifyItemEnchantments(itemStack, mutableItemEnchantments, enchantmentLookup)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        it.modifyItemEnchantments(itemInstance, mutableItemEnchantments, enchantmentLookup)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}

fun <I> I.hasGlintImpl(stack: ItemStack): Boolean where I : Item, I : FairyToolItem {
    return configuration.hasGlint
}
