package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import miragefairy2024.ModContext
import miragefairy2024.mod.recipeviewer.CONSUMPTION_CHANCE_TRANSLATION
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCard
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCardRecipeManagerBridge
import miragefairy2024.mod.recipeviewer.RecipeViewerEvents
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.view.ViewTexture
import miragefairy2024.mod.recipeviewer.views.AbsoluteView
import miragefairy2024.mod.recipeviewer.views.Child
import miragefairy2024.mod.recipeviewer.views.FilledRectangleView
import miragefairy2024.mod.recipeviewer.views.InputSlotView
import miragefairy2024.mod.recipeviewer.views.ParentView
import miragefairy2024.mod.recipeviewer.views.StackView
import miragefairy2024.mod.recipeviewer.views.configure
import miragefairy2024.mod.recipeviewer.views.noBackground
import miragefairy2024.mod.recipeviewer.views.noMargin
import miragefairy2024.mod.recipeviewer.views.plusAssign
import miragefairy2024.util.createItemStack
import miragefairy2024.util.gold
import miragefairy2024.util.invoke
import miragefairy2024.util.isNotEmpty
import miragefairy2024.util.plus
import miragefairy2024.util.plusAssign
import miragefairy2024.util.text
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.helium.stripTrailingZeros
import mirrg.kotlin.hydrogen.argbOf
import mirrg.kotlin.hydrogen.formatAs
import net.minecraft.core.RegistryAccess
import net.minecraft.world.item.ItemStack
import kotlin.math.roundToInt

abstract class SimpleMachineRecipeViewerCategoryCard<R : SimpleMachineRecipe> : RecipeViewerCategoryCard<R>() {
    override fun getIcon() = getRecipeCard().getIcon()
    override fun getWorkstations() = listOf(getMachineCard().item().createItemStack())
    override fun getRecipeCodec(registryAccess: RegistryAccess): Codec<R> = getRecipeCard().serializer.codec().codec()
    override fun getInputs(recipeEntry: RecipeEntry<R>) = recipeEntry.recipe.inputs.map { input -> Input(input.ingredientStack.getDisplayItemStacks(recipeEntry.registryAccess), false) }
    override fun getOutputs(recipeEntry: RecipeEntry<R>): List<ItemStack> {
        val remainingItemStacks = mutableListOf<ItemStack>()
        recipeEntry.recipe.inputs.forEach { input ->
            if (input.consumptionChance > 0.0) { // TODO 半端な確率で生成される容器の表示方法
                // MIGRATION2612_0 ----- DELETE START ----- //
                val inputItemStack = input.ingredient.items.firstOrNull() ?: return@forEach // TODO 複数マッチする場合の表示方法
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val inputItemStack = input.ingredientStack.getDisplayItemStacks(recipeEntry.registryAccess).firstOrNull()?.copyWithCount(1) ?: return@forEach // TODO 複数マッチする場合の表示方法
                // MIGRATION2612_0 +++++ ADD END +++++ */
                val remainingItemStackSample = recipeEntry.recipe.getCustomizedRemainder(inputItemStack)
                if (remainingItemStackSample.isNotEmpty) {
                    var remainingItemStackCount = remainingItemStackSample.count * input.count
                    while (remainingItemStackCount > 0) {
                        val count = remainingItemStackCount atMost remainingItemStackSample.maxStackSize
                        remainingItemStacks += remainingItemStackSample.copyWithCount(count)
                        remainingItemStackCount -= count
                    }
                }
            }
        }
        return recipeEntry.recipe.outputs + remainingItemStacks
    }

    abstract fun getRecipeCard(): SimpleMachineRecipeCard<R>
    abstract fun getMachineCard(): SimpleMachineCard<*, *, *, R>

    protected fun getTexture(bounds: IntRectangle) = ViewTexture(getMachineCard().backgroundTexture, getMachineCard().backgroundTextureSize, bounds)

    context(_: ModContext)
    override fun init() {
        super.init()
        RecipeViewerEvents.recipeViewerCategoryCardRecipeManagerBridges += RecipeViewerCategoryCardRecipeManagerBridge(getRecipeCard().recipeClass, getRecipeCard().type, this)
    }

    context(_: Child<*, out ParentView<AbsoluteView.Position>>)
    protected fun createInputSlot(recipeEntry: RecipeEntry<R>, index: Int, offset: IntPoint): Child<AbsoluteView.Position, StackView> {
        val input = recipeEntry.recipe.inputs.getOrNull(index)
        return StackView().configure {
            position = AbsoluteView.Offset(offset)
            view.sizingX = Sizing.FILL
            view.sizingY = Sizing.FILL

            // 消費されないアイテムの背景色を緑に
            if (input != null && input.consumptionChance < 1.0) {
                val alpha = if (input.consumptionChance <= 0.0) {
                    255
                } else {
                    ((0.8 - input.consumptionChance * 0.6) * 255.0).roundToInt()
                }
                val color = argbOf(alpha, 0x00D000)
                view += FilledRectangleView().also { it.color.value = color }
            }

            // アイテム
            view += InputSlotView(input?.ingredientStack).noBackground().noMargin().configure {
                if (input != null && input.consumptionChance < 1.0) {
                    view.additionalTooltip = listOf(text { (CONSUMPTION_CHANCE_TRANSLATION() + ": ${(input.consumptionChance * 100.0 formatAs "%.8f").stripTrailingZeros()}%"()).gold })
                }
            }

        }
    }
}
