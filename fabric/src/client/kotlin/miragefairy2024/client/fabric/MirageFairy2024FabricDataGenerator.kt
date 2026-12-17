package miragefairy2024.client.fabric

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mojang.serialization.JsonOps
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import miragefairy2024.DataGenerationEvents
import miragefairy2024.DataMapConsumer
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.fabric.mixins.api.TagsProviderApi
import miragefairy2024.util.BlockLootGeneration
import miragefairy2024.util.TagGenerator
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.string
import miragefairy2024.util.times
import miragefairy2024.util.toIdentifier
import mirrg.kotlin.gson.hydrogen.jsonArray
import mirrg.kotlin.gson.hydrogen.jsonElement
import mirrg.kotlin.gson.hydrogen.jsonObject
import mirrg.kotlin.gson.hydrogen.jsonObjectNotNull
import mirrg.kotlin.gson.hydrogen.toJsonElement
import mirrg.kotlin.gson.hydrogen.toJsonWrapper
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput as FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider as FabricBlockLootSubProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider as SimpleFabricLootTableSubProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.component.DataComponentMap
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.Registries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.data.advancements.AdvancementProvider
import net.minecraft.data.advancements.AdvancementSubProvider
import net.minecraft.data.info.BlockListReport
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.blockstates.BlockStateGenerator as BlockModelDefinitionGenerator
import net.minecraft.data.models.model.ModelTemplates
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.model.TextureSlot
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator
import net.minecraft.client.data.models.model.ItemModelUtils
import net.minecraft.client.data.models.model.ModelTemplates
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher
import net.minecraft.client.renderer.block.dispatch.Variant
import net.minecraft.client.resources.model.sprite.Material
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.StringRepresentable
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.biome.FeatureSorter
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import java.util.concurrent.CompletableFuture
import java.util.function.BiConsumer
import java.util.function.Consumer

object MirageFairy2024FabricDataGenerator : DataGeneratorEntrypoint {
    override fun onInitializeDataGenerator(fabricDataGenerator: FabricDataGenerator) {
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(fabricDataGenerator.registries.join()).forEach {
            it.apply()
        }

        // MIGRATION2612_0 +++++ ADD END +++++ */
        DataGenerationEvents.onInitializeDataGenerator.fire { it() }

        val pack = fabricDataGenerator.createPack()
        when (val platform = System.getProperty("miragefairy2024.datagen.platform")) {
            "common" -> common(pack)
            "neoforge" -> neoForge(pack)
            else -> throw IllegalArgumentException("Unknown platform: $platform")
        }

        TagsProviderApi.sorting = true
    }

    private fun common(pack: FabricDataGenerator.Pack) {

        // モデル
        pack.addProvider { output: FabricPackOutput ->
            object : FabricModelProvider(output) {
                override fun generateBlockStateModels(blockStateModelGenerator: BlockModelGenerators) {
                    DataGenerationEvents.onGenerateBlockModel.fire {
                        val (identifier, creator) = it()
                        blockStateModelGenerator.modelOutput.accept(identifier) { creator() }
                    }
                    DataGenerationEvents.onGenerateCrossBlockModel.fire {
                        val (identifier, texture) = it()
                        ModelTemplates.CROSS.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.CROSS, texture),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.CROSS, Material(texture)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateCubeAllBlockModel.fire {
                        val (identifier, texture) = it()
                        ModelTemplates.CUBE_ALL.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.ALL, texture),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.ALL, Material(texture)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateCubeBottomTopBlockModel.fire {
                        val (identifier, textures) = it()
                        val (top, bottom, side) = textures
                        ModelTemplates.CUBE_BOTTOM_TOP.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.TOP, top)
                                .put(TextureSlot.BOTTOM, bottom)
                                .put(TextureSlot.SIDE, side),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.TOP, Material(top))
                                .put(TextureSlot.BOTTOM, Material(bottom))
                                .put(TextureSlot.SIDE, Material(side)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateCubeColumnBlockModel.fire {
                        val (identifier, side, end) = it()
                        ModelTemplates.CUBE_COLUMN.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.SIDE, side)
                                .put(TextureSlot.END, end),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.SIDE, Material(side))
                                .put(TextureSlot.END, Material(end)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateCubeColumnHorizontalBlockModel.fire {
                        val (identifier, side, end) = it()
                        ModelTemplates.CUBE_COLUMN_HORIZONTAL.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.SIDE, side)
                                .put(TextureSlot.END, end),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.SIDE, Material(side))
                                .put(TextureSlot.END, Material(end)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateCubeOrientableBlockModel.fire {
                        val (identifier, textures) = it()
                        val (top, side, front) = textures
                        ModelTemplates.CUBE_ORIENTABLE.create(
                            identifier,
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.TOP, top)
                                .put(TextureSlot.SIDE, side)
                                .put(TextureSlot.FRONT, front),
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.TOP, Material(top))
                                .put(TextureSlot.SIDE, Material(side))
                                .put(TextureSlot.FRONT, Material(front)),
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            blockStateModelGenerator.modelOutput,
                        )
                    }
                    DataGenerationEvents.onGenerateBlockFamilyBlockModel.fire {
                        val (family, hasSeparateSideTexture) = it()
                        val fullBlock = "block/" * family.baseBlock.getIdentifier()
                        val textureMapping = if (hasSeparateSideTexture) {
                            TextureMapping()
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                .put(TextureSlot.TOP, fullBlock)
                                .put(TextureSlot.BOTTOM, fullBlock)
                                .put(TextureSlot.SIDE, fullBlock * "_side")
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                .put(TextureSlot.TOP, Material(fullBlock))
                                .put(TextureSlot.BOTTOM, Material(fullBlock))
                                .put(TextureSlot.SIDE, Material(fullBlock * "_side"))
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                        } else {
                            // MIGRATION2612_0 ----- DELETE START ----- //
                            TextureMapping().put(TextureSlot.ALL, fullBlock)
                            // MIGRATION2612_0 ----- DELETE END ----- //
                            /* MIGRATION2612_0 +++++ ADD START +++++ //
                            TextureMapping().put(TextureSlot.ALL, Material(fullBlock))
                            // MIGRATION2612_0 +++++ ADD END +++++ */
                        }
                        val blockFamilyProvider = blockStateModelGenerator.BlockFamilyProvider(textureMapping)
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        blockFamilyProvider.fullBlock = fullBlock
                        // MIGRATION2612_0 ----- DELETE END ----- //
                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                        blockFamilyProvider.fullBlock = Variant(fullBlock)
                        // MIGRATION2612_0 +++++ ADD END +++++ */
                        blockFamilyProvider.generateFor(family)
                    }
                    DataGenerationEvents.onGenerateLogWithHorizontalBlockModel.fire {
                        val block = it()
                        blockStateModelGenerator.woodProvider(block).logWithHorizontal(block)
                    }
                    DataGenerationEvents.onGenerateWoodBlockModel.fire {
                        val (textureSource, block) = it()
                        blockStateModelGenerator.woodProvider(textureSource).wood(block)
                    }
                    DataGenerationEvents.onGenerateBlockState.fire {
                        it { block, creator ->
                            blockStateModelGenerator.blockStateOutput.accept(object : BlockModelDefinitionGenerator {
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                override fun get() = creator()
                                override fun getBlock() = block
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                override fun create(): BlockStateModelDispatcher = BlockStateModelDispatcher.CODEC.parse(JsonOps.INSTANCE, creator()).getOrThrow()
                                override fun block() = block
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            })
                        }
                    }
                }

                override fun generateItemModels(itemModelGenerator: ItemModelGenerators) {
                    DataGenerationEvents.onGenerateItemModel.fire {
                        val (item, creator) = it()
                        val modelIdentifier = "item/" * item.getIdentifier()
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        itemModelGenerator.output.accept(modelIdentifier) { creator() }
                        // MIGRATION2612_0 ----- DELETE END ----- //
                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                        itemModelGenerator.modelOutput.accept(modelIdentifier) { creator() }
                        itemModelGenerator.itemModelOutput.accept(item, ItemModelUtils.plainModel(modelIdentifier))
                        // MIGRATION2612_0 +++++ ADD END +++++ */
                    }
                    DataGenerationEvents.onGenerateFlatItemModel.fire {
                        val (item, texture) = it()
                        val modelIdentifier = "item/" * item.getIdentifier()
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        ModelTemplates.FLAT_ITEM.create(modelIdentifier, TextureMapping().put(TextureSlot.LAYER0, texture), itemModelGenerator.output)
                        // MIGRATION2612_0 ----- DELETE END ----- //
                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                        ModelTemplates.FLAT_ITEM.create(modelIdentifier, TextureMapping().put(TextureSlot.LAYER0, Material(texture)), itemModelGenerator.modelOutput)
                        itemModelGenerator.itemModelOutput.accept(item, ItemModelUtils.plainModel(modelIdentifier))
                        // MIGRATION2612_0 +++++ ADD END +++++ */
                    }
                }
            }
        }

        // タグ
        fun <T : Any> addTagProvider(generator: TagGenerator<T>) {
            pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
                object : TagsProvider<T>(output, generator.registryKey, registriesFuture) {
                    override fun addTags(provider: HolderLookup.Provider) {
                        val keysByValue by lazy {
                            provider.lookupOrThrow(generator.registryKey).listElements().toList().associate { it.value() to it.key() }
                        }
                        generator.eventRegistry.fire { listener ->
                            listener({ tag -> getOrCreateRawBuilder(tag) }, keysByValue::getValue)
                        }
                    }
                }
            }
        }
        TagGenerator.entries.forEach { generator ->
            addTagProvider(generator)
        }

        // 戦利品
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val registries = registriesFuture.join()
            object : FabricBlockLootSubProvider(output, registriesFuture) {
                override fun generate() {
                    val provider = this
                    val generation: BlockLootGeneration = object : BlockLootGeneration {
                        override fun hasSilkTouch(): LootItemCondition.Builder = provider.hasSilkTouch()
                        override fun doesNotHaveSilkTouch(): LootItemCondition.Builder = provider.doesNotHaveSilkTouch()
                        override fun doesNotHaveShearsOrSilkTouch(): LootItemCondition.Builder = provider.doesNotHaveShearsOrSilkTouch()
                        override fun add(block: Block, builder: LootTable.Builder) = provider.add(block, builder)
                        override fun createSingleItemTable(item: ItemLike): LootTable.Builder = provider.createSingleItemTable(item)
                        override fun createSilkTouchOnlyTable(item: ItemLike): LootTable.Builder = provider.createSilkTouchOnlyTable(item)
                        override fun createSilkTouchDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder = provider.createSilkTouchDispatchTable(block, builder)
                        override fun createShearsDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder = provider.createShearsDispatchTable(block, builder)
                        override fun createSlabItemTable(block: Block): LootTable.Builder = provider.createSlabItemTable(block)
                        override fun createDoorTable(doorBlock: Block): LootTable.Builder = provider.createDoorTable(doorBlock)
                        override fun createGrassDrops(block: Block): LootTable.Builder = provider.createGrassDrops(block)
                        override fun createLeavesDrops(leavesBlock: Block, saplingBlock: Block, vararg chances: Float): LootTable.Builder = provider.createLeavesDrops(leavesBlock, saplingBlock, *chances)
                        override fun <T> createSinglePropConditionTable(block: Block, property: Property<T>, value: T): LootTable.Builder where T : Comparable<T>, T : StringRepresentable = provider.createSinglePropConditionTable(block, property, value)
                        override fun <T : FunctionUserBuilder<T>> applyExplosionDecay(item: ItemLike, functionBuilder: FunctionUserBuilder<T>): T = provider.applyExplosionDecay(item, functionBuilder)
                        override fun <T : ConditionUserBuilder<T>> applyExplosionCondition(item: ItemLike, conditionBuilder: ConditionUserBuilder<T>): T = provider.applyExplosionCondition(item, conditionBuilder)
                    }
                    DataGenerationEvents.onGenerateBlockLootTable.fire { it(generation, registries) }
                }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val registries = registriesFuture.join()
            object : SimpleFabricLootTableSubProvider(output, registriesFuture, LootContextParamSets.CHEST) {
                override fun generate(exporter: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
                    DataGenerationEvents.onGenerateChestLootTable.fire { it({ lootTableId, builder -> exporter.accept(lootTableId, builder) }, registries) }
                }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val registries = registriesFuture.join()
            object : SimpleFabricLootTableSubProvider(output, registriesFuture, LootContextParamSets.ARCHAEOLOGY) {
                override fun generate(exporter: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
                    DataGenerationEvents.onGenerateArchaeologyLootTable.fire { it({ lootTableId, builder -> exporter.accept(lootTableId, builder) }, registries) }
                }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val registries = registriesFuture.join()
            object : SimpleFabricLootTableSubProvider(output, registriesFuture, LootContextParamSets.ENTITY) {
                override fun generate(exporter: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    DataGenerationEvents.onGenerateEntityLootTable.fire { it({ entityType, builder -> exporter.accept(entityType.defaultLootTable, builder) }, registries) }
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    DataGenerationEvents.onGenerateEntityLootTable.fire { it({ entityType, builder -> exporter.accept(entityType.defaultLootTable.orElseThrow(), builder) }, registries) }
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val registries = registriesFuture.join()
            object : SimpleFabricLootTableSubProvider(output, registriesFuture, LootContextParamSets.ADVANCEMENT_REWARD) {
                override fun generate(exporter: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
                    DataGenerationEvents.onGenerateAdvancementRewardLootTable.fire { it({ lootTableId, builder -> exporter.accept(lootTableId, builder) }, registries) }
                }
            }
        }

        // レシピ
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            val registries = registriesFuture.join()
            // MIGRATION2612_0 ----- DELETE END ----- //
            object : FabricRecipeProvider(output, registriesFuture) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                override fun buildRecipes(recipeOutput: RecipeOutput) {
                    DataGenerationEvents.onGenerateRecipe.fire { listener ->
                        listener(recipeOutput, registries) { family, features -> RecipeProvider.generateRecipes(recipeOutput, family, features) }
                    }
                }
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                override fun getName() = "Recipes"

                override fun createRecipeProvider(registries: HolderLookup.Provider, recipeOutput: RecipeOutput): RecipeProvider {
                    return object : RecipeProvider(registries, recipeOutput) {
                        override fun buildRecipes() {
                            DataGenerationEvents.onGenerateRecipe.fire { listener ->
                                listener(recipeOutput, registries) { family, features -> generateRecipes(family, features) }
                            }
                        }
                    }
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }

        // Dynamic系
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : FabricDynamicRegistryProvider(output, registriesFuture) {
                override fun getName() = "World Gen"
                override fun configure(registries: HolderLookup.Provider, entries: Entries) {
                    DataGenerationEvents.dynamicGenerationRegistries.forEach {
                        entries.addAll(registries.lookupOrThrow(it))
                    }
                }
            }
        }

        // PlacedFeatureの循環検出
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : DataProvider {
                override fun getName() = "Feature Order Cycle Validation"
                override fun run(writer: CachedOutput): CompletableFuture<*> {
                    return registriesFuture.thenAccept { registries ->
                        val biomes = registries.lookupOrThrow(Registries.BIOME).listElements().toList()
                        FeatureSorter.buildFeaturesPerStep(
                            biomes,
                            { it.value().generationSettings.features() },
                            true,
                        )
                    }
                }
            }
        }

        // 翻訳
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : FabricLanguageProvider(output, "en_us", registriesFuture) {
                override fun generateTranslations(holderLookupProvider: HolderLookup.Provider, translationBuilder: TranslationBuilder) = DataGenerationEvents.onGenerateEnglishTranslation.fire { it(translationBuilder::add) }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : FabricLanguageProvider(output, "ja_jp", registriesFuture) {
                override fun generateTranslations(holderLookupProvider: HolderLookup.Provider, translationBuilder: TranslationBuilder) = DataGenerationEvents.onGenerateJapaneseTranslation.fire { it(translationBuilder::add) }
            }
        }

        // SE
        pack.addProvider { output: FabricPackOutput ->
            object : DataProvider {
                private val destination = MirageFairy2024.identifier("sounds")
                override fun getName() = "Sounds"
                override fun run(writer: CachedOutput): CompletableFuture<*> {

                    val map = mutableMapOf<String, Pair<String?, List<Identifier>>>()
                    DataGenerationEvents.onGenerateSound.fire {
                        it { path, subtitle, sounds ->
                            map[path] = Pair(subtitle, sounds)
                        }
                    }
                    if (map.isEmpty()) return CompletableFuture.allOf()

                    val path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(destination.namespace).resolve(destination.path + ".json")

                    val jsonElement = map.map { (path, entry) ->
                        path to jsonObjectNotNull(
                            entry.first?.let { "subtitle" to it.jsonElement },
                            "sounds" to entry.second.map { it.string.jsonElement }.jsonArray,
                        )
                    }.jsonObject

                    return DataProvider.saveStable(writer, jsonElement, path)
                }
            }
        }

        // パーティクル
        pack.addProvider { output: FabricPackOutput ->
            object : DataProvider {
                private val pathResolver = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "particles")
                override fun getName() = "Particles"
                override fun run(writer: CachedOutput): CompletableFuture<*> {

                    val map = mutableMapOf<Identifier, JsonElement>()
                    DataGenerationEvents.onGenerateParticles.fire {
                        it { identifier, jsonElement ->
                            if (identifier in map) throw Exception("Duplicate particle definition for $identifier")
                            map[identifier] = jsonElement
                        }
                    }

                    val futures = mutableListOf<CompletableFuture<*>>()
                    map.forEach { (identifier, jsonElement) ->
                        futures.add(DataProvider.saveStable(writer, jsonElement, pathResolver.json(identifier)))
                    }
                    return CompletableFuture.allOf(*futures.toTypedArray())
                }
            }
        }

        // 進捗
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            AdvancementProvider(output, registriesFuture, listOf(object : AdvancementSubProvider {
                override fun generate(registries: HolderLookup.Provider, writer: Consumer<AdvancementHolder>) {
                    runBlocking {
                        DataGenerationEvents.onGenerateAdvancement.fire {
                            launch {
                                it(registries, writer)
                            }
                        }
                    }
                }
            }))
        }

        // レポート
        /** @see [net.minecraft.data.Main.createStandardGenerator] */
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : DataProvider {
                override fun getName() = "Item List"
                override fun run(writer: CachedOutput): CompletableFuture<*> {
                    return registriesFuture.thenCompose { registries ->
                        val ops = registries.createSerializationContext(JsonOps.INSTANCE)
                        val report = JsonObject()
                        registries.lookupOrThrow(Registries.ITEM).listElements().forEach { holder ->
                            // MIGRATION2612_0 ----- DELETE START ----- //
                            val identifier = holder.key().location()
                            // MIGRATION2612_0 ----- DELETE END ----- //
                            /* MIGRATION2612_0 +++++ ADD START +++++ //
                            val identifier = holder.key().identifier()
                            // MIGRATION2612_0 +++++ ADD END +++++ */
                            if (identifier.namespace != MirageFairy2024.MOD_ID) return@forEach
                            val item = holder.value()
                            report.add(identifier.string, JsonObject().also {
                                it.add("components", DataComponentMap.CODEC.encodeStart(ops, item.components()).getOrThrow())
                                it.addProperty("class", item.javaClass.name)
                            })
                        }
                        DataProvider.saveStable(writer, report, output.getOutputFolder(PackOutput.Target.REPORTS).resolve("items.json"))
                    }
                }
            }
        }
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            val blockListReport = BlockListReport(output, registriesFuture)
            object : DataProvider {
                override fun getName() = blockListReport.name
                override fun run(writer: CachedOutput): CompletableFuture<*> {
                    val futures = mutableListOf<CompletableFuture<*>>()
                    return blockListReport.run { filePath, data, _ ->
                        val root = data.decodeToString().toJsonElement().toJsonWrapper()

                        // MODのコンテンツでないものを削除するのだ～🌱
                        root.asJsonObject().keySet().toList().forEach { key ->
                            if (key.toIdentifier().namespace != MirageFairy2024.MOD_ID) {
                                root.asJsonObject().remove(key)
                            }
                        }

                        // BlockStateの数値IDはブロックが1個増減しただけで大量にずれるから、レポートから取り除くのだ～🌱
                        root.asJsonObject().entrySet().toList().forEach { (_, block) ->
                            block.toJsonWrapper()["states"].asList().forEach { blockState ->
                                blockState.asJsonObject().remove("id")
                            }
                        }

                        futures.add(DataProvider.saveStable(writer, root.jsonElement!!, filePath))
                    }.thenCompose { CompletableFuture.allOf(*futures.toTypedArray()) }
                }
            }
        }

    }

    private fun neoForge(pack: FabricDataGenerator.Pack) {
        pack.addProvider { output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider> ->
            object : DataProvider {
                private val pathResolver = output.createPathProvider(PackOutput.Target.DATA_PACK, "data_maps")
                override fun getName() = "Data Maps"
                override fun run(writer: CachedOutput): CompletableFuture<*> {
                    val registries = registriesFuture.join()
                    val registryMap = mutableMapOf<ResourceKey<out Registry<*>>, MutableMap<Identifier, MutableMap<Identifier, JsonElement>>>()
                    DataGenerationEvents.onGenerateDataMap.fire {
                        it(object : DataMapConsumer {
                            override fun <T : Any> accept(registry: ResourceKey<Registry<T>>, type: Identifier, target: ResourceKey<T>, data: JsonElement) {
                                val typeMap = registryMap.getOrPut(registry) { mutableMapOf() }
                                val targetMap = typeMap.getOrPut(type) { mutableMapOf() }
                                // MIGRATION2612_0 ----- DELETE START ----- //
                                if (target.location() in targetMap) throw IllegalArgumentException("Duplicate data map entry for ${target.location()} in registry ${registry.location()}")
                                targetMap[target.location()] = data
                                // MIGRATION2612_0 ----- DELETE END ----- //
                                /* MIGRATION2612_0 +++++ ADD START +++++ //
                                if (target.identifier() in targetMap) throw IllegalArgumentException("Duplicate data map entry for ${target.identifier()} in registry ${registry.identifier()}")
                                targetMap[target.identifier()] = data
                                // MIGRATION2612_0 +++++ ADD END +++++ */
                            }
                        }, registries)
                    }
                    val futures = mutableListOf<CompletableFuture<*>>()
                    registryMap.forEach { (registry, typeMap) ->
                        typeMap.forEach { (type, targetMap) ->
                            val jsonElement = jsonObject(
                                "values" to targetMap.mapKeys { it.key.string }.jsonObject,
                            )
                            // MIGRATION2612_0 ----- DELETE START ----- //
                            val registryPath = (if (registry.location().namespace == "minecraft") "" else "${registry.location().namespace}/") + registry.location().path
                            // MIGRATION2612_0 ----- DELETE END ----- //
                            /* MIGRATION2612_0 +++++ ADD START +++++ //
                            val registryPath = (if (registry.identifier().namespace == "minecraft") "" else "${registry.identifier().namespace}/") + registry.identifier().path
                            // MIGRATION2612_0 +++++ ADD END +++++ */
                            futures += DataProvider.saveStable(writer, jsonElement, pathResolver.json("$registryPath/" * type))
                        }
                    }
                    return CompletableFuture.allOf(*futures.toTypedArray())
                }
            }
        }
    }

    override fun buildRegistry(registryBuilder: RegistrySetBuilder) {
        DataGenerationEvents.onBuildRegistry.fire { it(registryBuilder) }
    }
}
