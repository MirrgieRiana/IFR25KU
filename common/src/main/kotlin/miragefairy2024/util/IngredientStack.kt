package miragefairy2024.util

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient

data class IngredientStack(val ingredient: Ingredient, val count: Int, val getDisplayItemStacks: () -> List<ItemStack>)

fun ItemStack.toIngredientStack(amount: Int = 1) = listOf(this).toIngredientStack(amount)
fun Item.toIngredientStack(amount: Int = 1) = this.defaultInstance.toIngredientStack(amount)
fun TagKey<Item>.toIngredientStack(amount: Int = 1) = IngredientStack(this.toIngredient(), amount) { BuiltInRegistries.ITEM.getTagOrEmpty(this).map { ItemStack(it, amount) } }

@JvmName("toIngredientStackFromItems")
fun Iterable<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    val items = this.filter { it != Items.AIR }
    return IngredientStack(items.toIngredient(), amount) { items.map { ItemStack(it, amount) } }
}

@JvmName("toIngredientStackFromItemStacks")
fun Iterable<ItemStack>.toIngredientStack(amount: Int = 1): IngredientStack {
    val itemStacks = this.filter { it.isNotEmpty }.distinct()
    return IngredientStack(itemStacks.toIngredient(), amount) { itemStacks.map { it.copyWithCount(amount) } }
}

fun IngredientStack.toItemStacks() = this.getDisplayItemStacks()
