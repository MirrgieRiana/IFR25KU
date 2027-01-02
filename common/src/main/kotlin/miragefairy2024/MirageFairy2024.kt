package miragefairy2024

import com.google.gson.JsonElement
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.ItemTint
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.identifierOf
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
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import java.util.function.Consumer

object ModEvents {
    val onConstruction = InitializationEventRegistry<() -> Unit>()
    val onInitialize = InitializationEventRegistry<() -> Unit>()
    val onClientInit = InitializationEventRegistry<() -> Unit>()
    val onRegisterAdditionalBlockModel = ReusableInitializationEventRegistry<() -> Identifier>()
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val onRegisterBlockColorProvider = InitializationEventRegistry<() -> Pair<Block, BlockColorProvider>>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val onTerraBlenderInitialized = InitializationEventRegistry<() -> Unit>()
}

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
    // MIGRATION2612_0 ----- DELETE START ----- //
    val onGenerateItemModel = InitializationEventRegistry<() -> Pair<Item, () -> JsonElement>>()
    val onGenerateFlatItemModel = InitializationEventRegistry<() -> Pair<Item, Identifier>>()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val onGenerateItemModel = InitializationEventRegistry<() -> Triple<Item, List<ItemTint>, () -> JsonElement>>()
    val onGenerateFlatItemModel = InitializationEventRegistry<() -> Triple<Item, List<ItemTint>, Identifier>>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val onGenerateBlockLootTable = InitializationEventRegistry<(FabricBlockLootSubProvider, HolderLookup.Provider) -> Unit>()
    val onGenerateChestLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateArchaeologyLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateEntityLootTable = InitializationEventRegistry<((EntityType<*>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateAdvancementRewardLootTable = InitializationEventRegistry<((ResourceKey<LootTable>, LootTable.Builder) -> Unit, HolderLookup.Provider) -> Unit>()
    val onGenerateRecipe = InitializationEventRegistry<(RecipeOutput, HolderLookup.Provider, (BlockFamily, FeatureFlagSet) -> Unit) -> Unit>()
    val onGenerateEnglishTranslation = InitializationEventRegistry<(FabricLanguageProvider.TranslationBuilder) -> Unit>()
    val onGenerateJapaneseTranslation = InitializationEventRegistry<(FabricLanguageProvider.TranslationBuilder) -> Unit>()
    val onGenerateSound = InitializationEventRegistry<((path: String, subtitle: String?, sounds: List<Identifier>) -> Unit) -> Unit>()
    val onGenerateParticles = InitializationEventRegistry<((identifier: Identifier, jsonElement: JsonElement) -> Unit) -> Unit>()
    val onGenerateAdvancement = InitializationEventRegistry<suspend (HolderLookup.Provider, Consumer<AdvancementHolder>) -> Unit>()
    val onGenerateDataMap = InitializationEventRegistry<(DataMapConsumer, HolderLookup.Provider) -> Unit>()

    val onBuildRegistry = InitializationEventRegistry<(RegistrySetBuilder) -> Unit>()

    val dynamicGenerationRegistries = mutableSetOf<ResourceKey<out Registry<*>>>()
}

interface DataMapConsumer {
    fun <T : Any> accept(registry: ResourceKey<Registry<T>>, type: Identifier, target: ResourceKey<T>, data: JsonElement)
}

object MirageFairy2024 {
    const val MOD_ID = "miragefairy2024"
    fun identifier(path: String) = identifierOf(MOD_ID, path)
}
