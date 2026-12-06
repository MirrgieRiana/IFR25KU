package miragefairy2024.mod.recipeviewer.views

import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.util.IngredientStack
import net.minecraft.world.item.ItemStack

class GhostRecipeItemView(val itemStacks: List<ItemStack>) : FixedWidgetView(IntPoint(16, 16)) {
    constructor(ingredientStack: IngredientStack?) : this(
        if (ingredientStack == null) emptyList() else ingredientStack.ingredient.items.map { it.copyWithCount(ingredientStack.count) },
    )

    var showItemStack = true
    var overlayArgb = 0x00000000
    var showOverlay = false
}
