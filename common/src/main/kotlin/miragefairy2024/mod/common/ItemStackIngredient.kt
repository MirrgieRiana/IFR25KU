package miragefairy2024.mod.common

import com.mojang.serialization.DataResult
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.CustomIngredient
import miragefairy2024.util.CustomIngredientType
import miragefairy2024.util.hasSameItemAndComponents
import miragefairy2024.util.isNotEmpty
import miragefairy2024.util.list
import miragefairy2024.util.validateNonEmptyList
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
import net.minecraft.world.item.Item
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

class ItemStackIngredient(itemStacks: List<ItemStack>) : CustomIngredient {
    companion object {
        private val itemStackCodec = ItemStack.CODEC.validate { itemStack ->
            if (itemStack.count != 1) return@validate DataResult.error { "Ingredient candidate stacks must have a count of 1." }
            DataResult.success(itemStack)
        }
        val TYPE = CustomIngredientType(
            MirageFairy2024.identifier("item_stack"),
            itemStackCodec.listOf().validateNonEmptyList().fieldOf("stacks").xmap(::ItemStackIngredient, ItemStackIngredient::itemStacksCache),
            ItemStack.STREAM_CODEC.list().map(::ItemStackIngredient, ItemStackIngredient::itemStacksCache),
        )
    }

    private val itemStacksCache = itemStacks.map {
        require(it.count == 1) { "Ingredient candidate stacks must have a count of 1." }
        it.copy()
    }

    init {
        require(itemStacksCache.isNotEmpty()) { "Ingredient must have at least one candidate stack." }
    }

    override fun test(stack: ItemStack) = stack.isNotEmpty && itemStacksCache.any { it hasSameItemAndComponents stack }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = itemStacksCache.map { it.copy() }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = itemStacksCache.stream().map<Holder<Item>> { it.item.builtInRegistryHolder() }.distinct()
    override fun display(): SlotDisplay = SlotDisplay.Composite(itemStacksCache.map { SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(it)) })
    // MIGRATION2612_0 +++++ ADD END +++++ */
    fun toVanilla() = TYPE.toVanilla(this)
}
