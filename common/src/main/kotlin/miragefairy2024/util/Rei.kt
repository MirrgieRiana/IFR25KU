package miragefairy2024.util

import com.mojang.datafixers.util.Either
import me.shedaniel.math.Dimension
import me.shedaniel.math.Point
import me.shedaniel.math.Rectangle
import me.shedaniel.rei.api.common.entry.EntryIngredient
import me.shedaniel.rei.api.common.entry.EntryStack
import me.shedaniel.rei.api.common.util.EntryIngredients
import me.shedaniel.rei.api.common.util.EntryStacks
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import mirrg.kotlin.helium.atLeast
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient


fun ItemStack.toEntryStack(): EntryStack<ItemStack> = EntryStacks.of(this)

fun Ingredient.toEntryIngredient(): EntryIngredient = EntryIngredients.ofIngredient(this)
fun EntryStack<*>.toEntryIngredient(): EntryIngredient = EntryIngredient.of(this)
fun ItemStack.toEntryIngredient(): EntryIngredient = this.toEntryStack().toEntryIngredient()
fun Iterable<EntryStack<*>>.toEntryIngredient(): EntryIngredient = EntryIngredient.of(this)

fun IngredientStack.toEntryIngredient(): EntryIngredient {
    if (ingredient.isEmpty) return EntryIngredient.empty()
    val itemStacks = ingredient.items
    if (itemStacks.size == 0) return EntryIngredient.empty()
    if (itemStacks.size == 1) return itemStacks.single().copyWithCount(count).toEntryIngredient()
    return itemStacks
        .filter { it.isNotEmpty }
        .mapNotNull { it.copyWithCount(count).toEntryStack() }
        .toEntryIngredient()
}

fun Either<IngredientStack, ItemStack>.toEntryIngredient(): EntryIngredient = this.map({ it.toEntryIngredient() }, { it.toEntryIngredient() })

fun IntPoint.toReiPoint() = Point(x, y)
fun IntPoint.toReiDimension() = Dimension(x, y)
fun Point.toIntPoint() = IntPoint(x, y)
fun Dimension.toIntPoint() = IntPoint(width, height)
fun IntRectangle.toReiRectangle() = Rectangle(x, y, sizeX, sizeY)
fun Rectangle.toIntRectangle() = IntRectangle(this.x, this.y, this.width atLeast 0, this.height atLeast 0)


operator fun Point.plus(other: Point) = Point(this.x + other.x, this.y + other.y)
operator fun Point.minus(other: Point) = Point(this.x - other.x, this.y - other.y)
