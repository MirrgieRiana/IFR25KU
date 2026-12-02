package miragefairy2024.util

import com.mojang.datafixers.util.Either
import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import dev.emi.emi.api.widget.Bounds
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import mirrg.kotlin.helium.atLeast
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient

fun ItemStack.toEmiStack(): EmiStack = EmiStack.of(this)

fun Ingredient.toEmiIngredient(): EmiIngredient = EmiIngredient.of(this)
fun ItemStack.toEmiIngredient(): EmiIngredient = this.toIngredient().toEmiIngredient()
fun Iterable<ItemStack>.toEmiIngredient(): EmiIngredient = EmiIngredient.of(this.map { it.toEmiStack() })
fun IngredientStack.toEmiIngredient(): EmiIngredient = EmiIngredient.of(this.ingredient, this.count.toLong())
fun Either<IngredientStack, ItemStack>.toEmiIngredient(): EmiIngredient = this.map({ it.toEmiIngredient() }, { it.toEmiStack() })


fun IntRectangle.toEmiBounds() = Bounds(x, y, sizeX, sizeY)
fun Bounds.toIntRectangle() = IntRectangle(this.x, this.y, this.width atLeast 0, this.height atLeast 0)
