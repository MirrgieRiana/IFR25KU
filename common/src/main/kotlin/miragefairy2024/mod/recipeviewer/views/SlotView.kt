package miragefairy2024.mod.recipeviewer.views

import com.mojang.datafixers.util.Either
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.view.ViewPlacer
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.mod.recipeviewer.view.sized
import miragefairy2024.util.IngredientStack
import mirrg.kotlin.helium.atLeast
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

abstract class SlotView : AbstractView(), PlaceableView {
    var drawBackground = true
    var margin = 1
    var additionalTooltip = emptyList<Component>()
    override val sizingX = Sizing.WRAP
    override val sizingY = Sizing.WRAP
    override fun evaluateContentSizeXImpl() = margin + 16 + margin atLeast 0
    override fun evaluateContentSizeYImpl() = margin + 16 + margin atLeast 0
    override fun attachTo(offset: IntPoint, viewPlacer: ViewPlacer<PlaceableView>) = viewPlacer.place(this, offset.sized(evaluateActualSize()))
}

fun <V : SlotView> V.noBackground() = this.apply { this.drawBackground = false }
fun <V : SlotView> V.margin(margin: Int) = this.apply { this.margin = margin }
fun <V : SlotView> V.noMargin() = this.margin(0)

class InputSlotView(val ingredientStack: IngredientStack?) : SlotView()
class CatalystSlotView private constructor(val stack: Either<IngredientStack, ItemStack>) : SlotView() {
    constructor(ingredientStack: IngredientStack) : this(Either.left(ingredientStack))
    constructor(itemStack: ItemStack) : this(Either.right(itemStack))
}
class OutputSlotView(val itemStack: ItemStack) : SlotView()
