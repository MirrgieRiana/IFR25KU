package miragefairy2024.mod.fairy

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.materials.MIRAGE_FLOUR_TAG
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCard
import miragefairy2024.mod.recipeviewer.view.Alignment
import miragefairy2024.mod.recipeviewer.view.ColorPair
import miragefairy2024.mod.recipeviewer.view.Sizing
import miragefairy2024.mod.recipeviewer.views.OutputSlotView
import miragefairy2024.mod.recipeviewer.views.TextView
import miragefairy2024.mod.recipeviewer.views.View
import miragefairy2024.mod.recipeviewer.views.XListView
import miragefairy2024.mod.recipeviewer.views.XSpaceView
import miragefairy2024.mod.recipeviewer.views.configure
import miragefairy2024.mod.recipeviewer.views.plusAssign
import miragefairy2024.mod.recipeviewer.views.tooltip
import miragefairy2024.util.BiomeCondition
import miragefairy2024.util.EnJa
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.invoke
import miragefairy2024.util.pathString
import miragefairy2024.util.text
import miragefairy2024.util.times
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.toIngredient
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.translate
import net.minecraft.core.RegistryAccess
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level
/* MIGRATION2612_0 +++++ ADD START +++++ //
import kotlin.jvm.optionals.getOrNull
// MIGRATION2612_0 +++++ ADD END +++++ */

val COMMON_MOTIF_RECIPES = mutableListOf<CommonMotifRecipe>()

class CommonMotifRecipe(val motif: Motif, val biomeCondition: BiomeCondition) {
    companion object {
        val CODEC: Codec<CommonMotifRecipe> = RecordCodecBuilder.create { instance ->
            instance.group(
                motifRegistry.byNameCodec().fieldOf("Motif").forGetter { it.motif },
                BiomeCondition.CODEC.fieldOf("BiomeCondition").forGetter { it.biomeCondition },
            ).apply(instance, ::CommonMotifRecipe)
        }
    }
}

context(_: ModContext)
fun initCommonMotifRecipe() {
    CommonMotifRecipeRecipeViewerCategoryCard.init()
}

object CommonMotifRecipeRecipeViewerCategoryCard : RecipeViewerCategoryCard<CommonMotifRecipe>() {
    override fun getId() = MirageFairy2024.identifier("common_motif_recipe")
    override fun getName() = EnJa("Common Fairy", "コモン妖精")
    override fun getIcon() = MotifCard.WATER.createFairyItemStack()
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getWorkstations() = MIRAGE_FLOUR_TAG.toIngredient().items.toList()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getWorkstations() = BuiltInRegistries.ITEM.get(MIRAGE_FLOUR_TAG).getOrNull()?.map { it.value().createItemStack() }.orEmpty()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getRecipeCodec(registryAccess: RegistryAccess) = CommonMotifRecipe.CODEC
    override fun getOutputs(recipeEntry: RecipeEntry<CommonMotifRecipe>) = listOf(recipeEntry.recipe.motif.createFairyItemStack())

    override fun createRecipeEntries(registryAccess: RegistryAccess): Iterable<RecipeEntry<CommonMotifRecipe>> {
        return COMMON_MOTIF_RECIPES
            .map {
                val prefix = when (val condition = it.biomeCondition) {
                    is BiomeCondition.Always -> "1_always"
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    is BiomeCondition.BiomeKey -> "2_biome/" + condition.biomeKey.location().pathString
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    is BiomeCondition.BiomeKey -> "2_biome/" + condition.biomeKey.identifier().pathString
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    is BiomeCondition.BiomeTag -> "3_biome_tag/" + condition.biomeTag.location().pathString
                }
                val syntheticIdentifier = "$prefix/" * it.motif.getIdentifier()!!
                Pair(it, syntheticIdentifier)
            }
            .sortedBy { it.second }
            .map { (recipe, id) -> RecipeEntry(registryAccess, id, recipe, true) }
    }

    override fun createView(recipeEntry: RecipeEntry<CommonMotifRecipe>, level: Level) = View {
        view += XListView().configure {
            view.sizingX = Sizing.FILL
            val condition = recipeEntry.recipe.biomeCondition
            val label = TextView(condition.getDisplayName()).configure {
                position.alignmentY = Alignment.CENTER
                position.weight = 1.0
                position.ignoreLayoutX = true
                view.sizingX = Sizing.FILL
                view.color = ColorPair.DARK_GRAY
                view.shadow = false
                view.scroll = true
            }
            view += when (condition) {
                is BiomeCondition.Always -> label
                // MIGRATION2612_0 ----- DELETE START ----- //
                is BiomeCondition.BiomeKey -> label.tooltip(text { translate(condition.biomeKey.location().toLanguageKey("biome")) })
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                is BiomeCondition.BiomeKey -> label.tooltip(text { translate(condition.biomeKey.identifier().toLanguageKey("biome")) })
                // MIGRATION2612_0 +++++ ADD END +++++ */
                is BiomeCondition.BiomeTag -> {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    val biomes = level.registryAccess().registryOrThrow(Registries.BIOME).getTagOrEmpty(condition.biomeTag).toList()
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    val biomes = level.registryAccess().lookupOrThrow(Registries.BIOME).getTagOrEmpty(condition.biomeTag).toList()
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    val lines = mutableListOf<Component>()
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    lines += biomes.sortedBy { it.unwrapKey().get().location() }.take(10).map {
                        text { translate(it.unwrapKey().get().location().toLanguageKey("biome")) }
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    lines += biomes.sortedBy { it.unwrapKey().get().identifier() }.take(10).map {
                        text { translate(it.unwrapKey().get().identifier().toLanguageKey("biome")) }
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    }
                    if (biomes.size > 10) lines += text { "..."() } // TODO 完全なリストGUI
                    label.tooltip(lines)
                }
            }
            view += XSpaceView(2)
            view += OutputSlotView(recipeEntry.recipe.motif.createFairyItemStack())
        }
    }
}
