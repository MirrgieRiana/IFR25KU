package miragefairy2024

import com.google.gson.JsonElement
import miragefairy2024.util.ResourceLocation
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider as FabricBlockLootSubProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.data.BlockFamily
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import java.util.function.Consumer

object ModEvents {
    val onConstruction = InitializationEventRegistry<() -> Unit>()
    val onInitialize = InitializationEventRegistry<() -> Unit>()
    val onClientInit = InitializationEventRegistry<() -> Unit>()
    val onTerraBlenderInitialized = InitializationEventRegistry<() -> Unit>()
}

internal val isModelDataGeneration get() = System.getProperty("fabric-api.datagen") != null

object DataGenerationEvents {
    val onInitializeDataGenerator = InitializationEventRegistry<() -> Unit>()

    val onGenerateBlockModel = InitializationEventRegistry<() -> Pair<Identifier, () -> JsonElement>>()
    val onGenerateCrossBlockModel = InitializationEventRegistry<() -> Pair<Identifier, Identifier>>()
    val onGenerateCubeAllBlockModel = InitializationEventRegistry<() -> Pair<Identifier, Identifier>>()
    val onGenerateCubeBottomTopBlockModel = InitializationEventRegistry<() -> Pair<Identifier, Triple<Identifier, Identifier, Identifier>>>()
    val onGenerateCubeColumnBlockModel = InitializationEventRegistry<() -> Triple<Identifier, Identifier, Identifier>>()
    val onGenerateCubeColumnHorizontalBlockModel = InitializationEventRegistry<() -> Triple<Identifier, Identifier, Identifier>>()
    val onGenerateCubeOrientableBlockModel = InitializationEventRegistry<() -> Pair<Identifier, Triple<Identifier, Identifier, Identifier>>>()
    val onGenerateBlockFamilyBlockModel = InitializationEventRegistry<() -> Pair<BlockFamily, Boolean>>()
    val onGenerateLogWithHorizontalBlockModel = InitializationEventRegistry<() -> Block>()
    val onGenerateWoodBlockModel = InitializationEventRegistry<() -> Pair<Block, Block>>()
    val onGenerateBlockState = InitializationEventRegistry<((Block, () -> JsonElement) -> Unit) -> Unit>()
    val onGenerateItemModel = InitializationEventRegistry<() -> Pair<Item, () -> JsonElement>>()
    val onGenerateFlatItemModel = InitializationEventRegistry<() -> Pair<Item, Identifier>>()
    val onGenerateBlockLootTable = InitializationEventRegistry<(FabricBlockLootSubProvider, HolderLookup.Provider) -> Unit>()
    val onGenerateChestLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateArchaeologyLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateEntityLootTable = InitializationEventRegistry<((EntityType<*>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateAdvancementRewardLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateRecipe = InitializationEventRegistry<(ModRecipeProvider) -> Unit>()
    val onGenerateEnglishTranslation = InitializationEventRegistry<(FabricLanguageProvider.TranslationBuilder) -> Unit>()
    val onGenerateJapaneseTranslation = InitializationEventRegistry<(FabricLanguageProvider.TranslationBuilder) -> Unit>()
    val onGenerateSound = InitializationEventRegistry<((path: String, subtitle: String?, sounds: List<Identifier>) -> Unit) -> Unit>()
    val onGenerateParticles = InitializationEventRegistry<((identifier: Identifier, jsonElement: JsonElement) -> Unit) -> Unit>()
    val onGenerateAdvancement = InitializationEventRegistry<suspend (HolderLookup.Provider, Consumer<AdvancementHolder>) -> Unit>()
    val onGenerateDataMap = InitializationEventRegistry<(DataMapConsumer, HolderLookup.Provider) -> Unit>()

    val onBuildRegistry = InitializationEventRegistry<(RegistrySetBuilder) -> Unit>()

    val dynamicGenerationRegistries = mutableSetOf<ResourceKey<out Registry<*>>>()
}

class ModRecipeProvider(registries: HolderLookup.Provider, val recipeOutput: RecipeOutput) : RecipeProvider(registries, recipeOutput) {
    val items = registries.lookupOrThrow(Registries.ITEM)

    override fun buildRecipes() = DataGenerationEvents.onGenerateRecipe.fire { it(this) }

    fun generateBlockFamily(family: BlockFamily, features: FeatureFlagSet) = generateRecipes(family, features)
}

interface DataMapConsumer {
    fun <T : Any> accept(registry: ResourceKey<Registry<T>>, type: Identifier, target: ResourceKey<T>, data: JsonElement)
}

object MirageFairy2024 {
    const val MOD_ID = "miragefairy2024"
    fun identifier(path: String) = Identifier(MOD_ID, path)
}
