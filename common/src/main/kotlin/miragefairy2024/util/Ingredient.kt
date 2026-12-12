package miragefairy2024.util

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
import net.minecraft.core.HolderGetter
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient

fun Item.toIngredient(): Ingredient = Ingredient.of(this)
fun ItemStack.toIngredient(): Ingredient = Ingredient.of(this.item)
fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(items.getOrThrow(this))

@JvmName("toIngredientFromItems")
fun Iterable<Item>.toIngredient(): Ingredient = Ingredient.of(*this.toList().toTypedArray())

@JvmName("toIngredientFromItemStacks")
fun Iterable<ItemStack>.toIngredient(): Ingredient = Ingredient.of(*this.map { it.item }.toTypedArray())

context(_: ModContext)
fun CustomIngredientSerializer<*>.register() {
    ModEvents.onInitialize {
        CustomIngredientSerializer.register(this)
    }
}
