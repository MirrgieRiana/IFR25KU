package miragefairy2024.mod.machine

import miragefairy2024.MirageFairy2024
import miragefairy2024.mod.recipeviewer.toSecondsTextAsTicks
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.ColorPair
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.view.grow
import miragefairy2024.mod.recipeviewer.view.minus
import miragefairy2024.mod.recipeviewer.view.offset
import miragefairy2024.mod.recipeviewer.view.size
import miragefairy2024.mod.recipeviewer.views.AbsoluteView
import miragefairy2024.mod.recipeviewer.views.ArrowView
import miragefairy2024.mod.recipeviewer.views.CatalystSlotView
import miragefairy2024.mod.recipeviewer.views.ImageView
import miragefairy2024.mod.recipeviewer.views.OutputSlotView
import miragefairy2024.mod.recipeviewer.views.TextView
import miragefairy2024.mod.recipeviewer.views.View
import miragefairy2024.mod.recipeviewer.views.configure
import miragefairy2024.mod.recipeviewer.views.fixedContentSizeX
import miragefairy2024.mod.recipeviewer.views.noBackground
import miragefairy2024.mod.recipeviewer.views.noMargin
import miragefairy2024.mod.recipeviewer.views.plusAssign
import miragefairy2024.util.EnJa
import miragefairy2024.util.get
import miragefairy2024.util.toIngredientStack
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.Level

object AuraReflectorFurnaceRecipeViewerCategoryCard : SimpleMachineRecipeViewerCategoryCard<AuraReflectorFurnaceRecipe>() {
    override fun getId() = MirageFairy2024.identifier("aura_reflector_furnace")
    override fun getName() = EnJa("Aura Reflector Furnace", "オーラ反射炉")
    private fun getFuelIngredientStack(level: Level) = AuraReflectorFurnaceRecipe.FUELS.map { level.registryAccess()[Registries.ITEM, it.key].value() }.toIngredientStack()
    override fun getRecipeCard() = AuraReflectorFurnaceRecipeCard
    override fun getMachineCard() = AuraReflectorFurnaceCard
    override fun getScreenClickAreas() = listOf(Pair(getMachineCard().screenHandlerType.key, IntRectangle(88, 34, 24, 17)))

    override fun createView(recipeEntry: RecipeEntry<AuraReflectorFurnaceRecipe>, level: Level) = View {
        val imageBound = IntRectangle(28, 16, 116, 54)
        val bounds = imageBound.grow(6, 2)
        val p = bounds.offset
        view += AbsoluteView(bounds.size).configure {

            view += ImageView(getTexture(bounds))

            view += createInputSlot(recipeEntry, 0, IntPoint(29, 17) - p)
            view += createInputSlot(recipeEntry, 1, IntPoint(47, 17) - p)
            view += createInputSlot(recipeEntry, 2, IntPoint(65, 17) - p)
            val fuelIngredientStack = getFuelIngredientStack(level)
            val fuelItemStacks = fuelIngredientStack.ingredient.items.map { it.copyWithCount(fuelIngredientStack.count) }
            view += CatalystSlotView(fuelItemStacks).noBackground().noMargin().configure {
                position = AbsoluteView.Offset(IntPoint(47, 53) - p)
            }
            view += BlueFuelView().configure {
                position = AbsoluteView.Offset(IntPoint(48, 37) - p)
            }

            view += ArrowView().configure {
                position = AbsoluteView.Offset(IntPoint(88, 34) - p)
                view.durationMilliSeconds = recipeEntry.recipe.duration * 50
            }
            // 中央揃えは割り当てられた幅の中で文字列を寄せるものだから、幅を固定しないと文字列の幅と一致して効かないのだ～🌱
            val durationTextSizeX = 24
            view += TextView(recipeEntry.recipe.duration.toSecondsTextAsTicks()).configure {
                position = AbsoluteView.Offset(IntPoint(108 - durationTextSizeX / 2, 18) - p)
                view.sizingX = Sizing.FILL
                view.alignmentX = Alignment.CENTER
                view.color = ColorPair.DARK_GRAY
                view.shadow = false
            }.fixedContentSizeX(durationTextSizeX)

            getOutputs(recipeEntry).forEachIndexed { i, it ->
                view += OutputSlotView(it).noBackground().noMargin().configure {
                    position = AbsoluteView.Offset(IntPoint(123 + 18 * i, 35) - p)
                }
            }

        }
    }
}
