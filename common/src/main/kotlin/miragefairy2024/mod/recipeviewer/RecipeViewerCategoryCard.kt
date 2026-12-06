package miragefairy2024.mod.recipeviewer

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.ModContext
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.util.EnJa
import miragefairy2024.util.IngredientStack
import miragefairy2024.util.Translation
import miragefairy2024.util.enJa
import miragefairy2024.util.invoke
import miragefairy2024.util.plusAssign
import miragefairy2024.util.text
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

abstract class RecipeViewerCategoryCard<R> {

    abstract fun getId(): Identifier

    abstract fun getName(): EnJa
    val translation = Translation({ getId().toLanguageKey("category.rei") }, getName().en, getName().ja)
    val displayName = text { translation() }

    abstract fun getIcon(): ItemStack
    open fun getWorkstations(): List<ItemStack> = listOf()

    class RecipeEntry<R>(val registryAccess: RegistryAccess, val id: Identifier, val recipe: R, val isSynthetic: Boolean) {
        companion object {
            fun <R> getCodec(registryAccess: RegistryAccess, recipeCodec: Codec<R>): Codec<RecipeEntry<R>> = RecordCodecBuilder.create { instance ->
                instance.group(
                    Identifier.CODEC.fieldOf("Id").forGetter { it.id },
                    recipeCodec.fieldOf("Recipe").forGetter { it.recipe },
                    Codec.BOOL.fieldOf("IsSynthetic").forGetter { it.isSynthetic },
                ).apply(instance) { id, recipe, isSynthetic -> RecipeEntry(registryAccess, id, recipe, isSynthetic) }
            }
        }
    }

    abstract fun getRecipeCodec(registryAccess: RegistryAccess): Codec<R>
    fun getRecipeEntryCodec(registryAccess: RegistryAccess): Codec<RecipeEntry<R>> = RecipeEntry.getCodec(registryAccess, getRecipeCodec(registryAccess))

    class Input(val itemStacks: List<ItemStack>, val isCatalyst: Boolean) {
        constructor(ingredientStack: IngredientStack, isCatalyst: Boolean) : this(ingredientStack.ingredient.items.map { it.copyWithCount(ingredientStack.count) }, isCatalyst)
    }

    open fun getInputs(recipeEntry: RecipeEntry<R>): List<Input> = listOf()
    open fun getOutputs(recipeEntry: RecipeEntry<R>): List<ItemStack> = listOf()

    open fun createRecipeEntries(registryAccess: RegistryAccess): Iterable<RecipeEntry<R>> = listOf()

    open fun getScreenClickAreas(): List<Pair<ResourceKey<MenuType<*>>, IntRectangle>> = listOf()

    abstract fun createView(recipeEntry: RecipeEntry<R>, level: Level): View

    context(_: ModContext)
    open fun init() {
        RecipeViewerEvents.recipeViewerCategoryCards += this
        translation.enJa()
    }

}
