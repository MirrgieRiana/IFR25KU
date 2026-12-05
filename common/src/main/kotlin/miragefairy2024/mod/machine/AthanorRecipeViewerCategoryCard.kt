package miragefairy2024.mod.machine

import miragefairy2024.MirageFairy2024
import miragefairy2024.mod.recipeviewer.toSecondsTextAsTicks
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.ColorPair
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.view.ViewTexture
import miragefairy2024.mod.recipeviewer.view.grow
import miragefairy2024.mod.recipeviewer.view.minus
import miragefairy2024.mod.recipeviewer.view.offset
import miragefairy2024.mod.recipeviewer.view.size
import miragefairy2024.mod.recipeviewer.views.AbsoluteView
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
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

object AthanorRecipeViewerCategoryCard : SimpleMachineRecipeViewerCategoryCard<AthanorRecipe>() {
    override fun getId() = MirageFairy2024.identifier("athanor")
    override fun getName() = EnJa("Athanor", "アタノール")
    private fun getFuelItemStacks(level: Level): List<ItemStack> {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val items = level.registryAccess().registryOrThrow(Registries.ITEM)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val items = level.registryAccess().lookupOrThrow(Registries.ITEM)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        return items.mapNotNull { it.defaultInstance.takeIf { itemStack -> AthanorCard.getFuelValue(itemStack, level) != 0 } }
    }
    override fun getRecipeCard() = AthanorRecipeCard
    override fun getMachineCard() = AthanorCard
    override fun getScreenClickAreas() = listOf(Pair(getMachineCard().screenHandlerType.key, IntRectangle(85, 40, 24, 17)))

    override fun createView(recipeEntry: RecipeEntry<AthanorRecipe>, level: Level) = View {
        val imageBound = IntRectangle(17, 16, 142, 62)
        val bounds = imageBound.grow(6, 2)
        val p = bounds.offset
        view += AbsoluteView(bounds.size).configure {

            view += ImageView(getTexture(bounds))

            view += createInputSlot(recipeEntry, 0, IntPoint(40, 17) - p)
            view += createInputSlot(recipeEntry, 1, IntPoint(18, 39) - p)
            view += createInputSlot(recipeEntry, 2, IntPoint(62, 39) - p)
            view += createInputSlot(recipeEntry, 3, IntPoint(40, 61) - p)
            view += CatalystSlotView(getFuelItemStacks(level)).noBackground().noMargin().configure {
                position = AbsoluteView.Offset(IntPoint(40, 39) - p)
            }
            view += FuelView().configure {
                position = AbsoluteView.Offset(IntPoint(90, 64) - p)
            }

            view += TexturedArrowView(IntPoint(24, 16)).configure {
                position = AbsoluteView.Offset(IntPoint(84, 39) - p)
                view.backgroundTexture = ViewTexture(MirageFairy2024.identifier("textures/gui/sprites/athanor_progress.png"), IntPoint(32, 32), IntRectangle(0, 16, 24, 16))
                view.foregroundTexture = ViewTexture(MirageFairy2024.identifier("textures/gui/sprites/athanor_progress.png"), IntPoint(32, 32), IntRectangle(0, 0, 24, 16))
                view.durationMilliSeconds = recipeEntry.recipe.duration * 50
            }
            // 中央揃えは割り当てられた幅の中で文字列を寄せるものだから、幅を固定しないと文字列の幅と一致して効かないのだ～🌱
            val durationTextSizeX = 24
            view += TextView(recipeEntry.recipe.duration.toSecondsTextAsTicks()).configure {
                position = AbsoluteView.Offset(IntPoint(85 - durationTextSizeX / 2, 19) - p)
                view.sizingX = Sizing.FILL
                view.alignmentX = Alignment.CENTER
                view.color = ColorPair.DARK_GRAY
                view.shadow = false
            }.fixedContentSizeX(durationTextSizeX)

            getOutputs(recipeEntry).forEachIndexed { i, it ->
                view += OutputSlotView(it).noBackground().noMargin().configure {
                    position = AbsoluteView.Offset(IntPoint(120 + 18 * (i % 2), 30 + 18 * (i / 2)) - p)
                }
            }

        }
    }
}
