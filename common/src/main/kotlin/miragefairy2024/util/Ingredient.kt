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
// MIGRATION2612_0 ----- DELETE START ----- //
fun ItemStack.toIngredient(): Ingredient = Ingredient.of(this)
fun TagKey<Item>.toIngredient(): Ingredient = Ingredient.of(this)
fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun ItemStack.toIngredient(): Ingredient = this.item.toIngredient()
fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(items.getOrThrow(this))
// MIGRATION2612_0 +++++ ADD END +++++ */

@JvmName("toIngredientFromItems")
fun Iterable<Item>.toIngredient(): Ingredient = Ingredient.of(*this.toList().toTypedArray())

@JvmName("toIngredientFromItemStacks")
// MIGRATION2612_0 ----- DELETE START ----- //
fun Iterable<ItemStack>.toIngredient(): Ingredient = Ingredient.of(*this.toList().toTypedArray())
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Iterable<ItemStack>.toIngredient(): Ingredient = this.filter { it.isNotEmpty }.map { it.item }.toIngredient()
// MIGRATION2612_0 +++++ ADD END +++++ */

context(_: ModContext)
fun CustomIngredientSerializer<*>.register() {
    ModEvents.onInitialize {
        CustomIngredientSerializer.register(this)
    }
}
