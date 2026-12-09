package miragefairy2024.util

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.mod.magicplant.MagicPlantCard
import miragefairy2024.mod.magicplant.hasEnvironmentAdaptation
import mirrg.kotlin.helium.floorToInt
import net.fabricmc.fabric.api.biome.v1.BiomeModifications
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.data.worldgen.placement.PlacementUtils
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BiomeTags
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.tags.FeatureTags
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.util.random.SimpleWeightedRandomList
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.random.WeightedList
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.util.valueproviders.IntProvider
import net.minecraft.util.valueproviders.WeightedListInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.state.BlockState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.VerticalAnchor
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.levelgen.placement.BiomeFilter
import net.minecraft.world.level.levelgen.placement.CountPlacement
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement
import net.minecraft.world.level.levelgen.placement.InSquarePlacement
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.levelgen.placement.PlacementModifier
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement
import net.minecraft.world.level.levelgen.placement.RarityFilter
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import java.util.function.Predicate
import kotlin.math.roundToInt

infix fun <C : FeatureConfiguration, F : Feature<C>> F.with(config: C): ConfiguredFeature<C, F> = ConfiguredFeature(this, config)
infix fun Holder<ConfiguredFeature<*, *>>.with(placementModifiers: List<PlacementModifier>) = PlacedFeature(this, placementModifiers)


// Init

context(context: BootstrapContext<*>)
operator fun <T : Any> ResourceKey<Registry<T>>.get(key: ResourceKey<T>): Holder<T> {
    return context.lookup(this).getOrThrow(key)
}

context(context: BootstrapContext<*>)
operator fun <T : Any> ResourceKey<Registry<T>>.get(key: TagKey<T>): HolderSet.Named<T> {
    return context.lookup(this).getOrThrow(key)
}

context(_: ModContext)
fun <T : Any> registerDynamicGeneration(registryKey: ResourceKey<out Registry<T>>, identifier: Identifier, creator: BootstrapContext<T>.() -> T): ResourceKey<T> {
    val key = registryKey with identifier
    registerDynamicGeneration(key, creator)
    return key
}

context(_: ModContext)
fun <T : Any> registerDynamicGeneration(key: ResourceKey<T>, creator: BootstrapContext<T>.() -> T) {
    val registryKey = ResourceKey.createRegistryKey<T>(key.registry())
    DataGenerationEvents.onBuildRegistry {
        it.add<T>(registryKey) { context ->
            context.register(key, creator(context))
        }
    }
    DataGenerationEvents.onInitializeDataGenerator {
        DataGenerationEvents.dynamicGenerationRegistries += registryKey
    }
}

class FeatureGenerationScope<C : FeatureConfiguration>(val feature: Feature<C>, val identifier: Identifier)
class ConfiguredFeatureGenerationScope<C : FeatureConfiguration>(val configuredFeatureKey: ResourceKey<ConfiguredFeature<*, *>>, val identifier: Identifier)

context(_: ModContext)
fun <C : FeatureConfiguration> Feature<C>.generator(identifier: Identifier, block: FeatureGenerationScope<C>.() -> Unit) {
    block(FeatureGenerationScope(this, identifier))
}

context(_: ModContext, scope: FeatureGenerationScope<C>)
fun <C : FeatureConfiguration> registerConfiguredFeature(suffix: String? = null, configurationCreator: () -> C): ResourceKey<ConfiguredFeature<*, *>> {
    val actualIdentifier = scope.identifier * (if (suffix != null) "_$suffix" else "")
    return registerDynamicGeneration(Registries.CONFIGURED_FEATURE, actualIdentifier) {
        scope.feature with configurationCreator()
    }
}

context(_: ModContext, scope: FeatureGenerationScope<C>)
fun <C : FeatureConfiguration> registerConfiguredFeature(configuredFeatureKey: ResourceKey<ConfiguredFeature<*, *>>, configurationCreator: () -> C): ResourceKey<ConfiguredFeature<*, *>> {
    registerDynamicGeneration(configuredFeatureKey) {
        scope.feature with configurationCreator()
    }
    return configuredFeatureKey
}

/* MIGRATION2612_0 +++++ ADD START +++++ //
context(_: ModContext, _: FeatureGenerationScope<SimpleBlockConfiguration>)
fun registerFlowerConfiguredFeature(suffix: String? = null, configurationCreator: () -> SimpleBlockConfiguration): ResourceKey<ConfiguredFeature<*, *>> {
    val key = registerConfiguredFeature(suffix, configurationCreator)
    FeatureTags.CAN_SPAWN_FROM_BONE_MEAL.generator.registerChild(key)
    return key
}

// MIGRATION2612_0 +++++ ADD END +++++ */
context(_: ModContext, scope: FeatureGenerationScope<C>)
fun <C : FeatureConfiguration> ResourceKey<ConfiguredFeature<*, *>>.generator(block: ConfiguredFeatureGenerationScope<C>.() -> Unit) {
    block(ConfiguredFeatureGenerationScope(this, scope.identifier))
}

context(_: ModContext, scope: ConfiguredFeatureGenerationScope<C>)
fun <C : FeatureConfiguration> registerPlacedFeature(suffix: String? = null, placementModifierCreator: PlacementModifiersScope.() -> List<PlacementModifier>): ResourceKey<PlacedFeature> {
    val actualIdentifier = scope.identifier * (if (suffix != null) "_$suffix" else "")
    return registerDynamicGeneration(Registries.PLACED_FEATURE, actualIdentifier) {
        val placementModifiers = placementModifiers { placementModifierCreator() }
        Registries.CONFIGURED_FEATURE[scope.configuredFeatureKey] with placementModifiers
    }
}

context(_: ModContext, scope: ConfiguredFeatureGenerationScope<C>)
fun <C : FeatureConfiguration> registerPlacedFeature(placedFeatureKey: ResourceKey<PlacedFeature>, placementModifierCreator: PlacementModifiersScope.() -> List<PlacementModifier>): ResourceKey<PlacedFeature> {
    registerDynamicGeneration(placedFeatureKey) {
        val placementModifiers = placementModifiers { placementModifierCreator() }
        Registries.CONFIGURED_FEATURE[scope.configuredFeatureKey] with placementModifiers
    }
    return placedFeatureKey
}

context(_: ModContext) fun ResourceKey<PlacedFeature>.placeWhenUndergroundOres(biomePredicate: BiomeSelectorScope.() -> Predicate<BiomeSelectionContext>) = this.registerFeature(GenerationStep.Decoration.UNDERGROUND_ORES) { biomePredicate() }
context(_: ModContext) fun ResourceKey<PlacedFeature>.placeWhenVegetalDecoration(biomePredicate: BiomeSelectorScope.() -> Predicate<BiomeSelectionContext>) = this.registerFeature(GenerationStep.Decoration.VEGETAL_DECORATION) { biomePredicate() }

context(_: ModContext)
fun ResourceKey<PlacedFeature>.registerFeature(step: GenerationStep.Decoration, biomeSelectorCreator: BiomeSelectorScope.() -> Predicate<BiomeSelectionContext>) = ModEvents.onInitialize {
    BiomeModifications.addFeature(biomeSelectorCreator(BiomeSelectorScope), step, this)
}

context(_: ModContext)
fun (() -> EntityType<*>).registerSpawn(spawnGroup: MobCategory, weight: Int, minGroupSize: Int, maxGroupSize: Int, biomeSelectorCreator: BiomeSelectorScope.() -> Predicate<BiomeSelectionContext>) = ModEvents.onInitialize {
    BiomeModifications.addSpawn(biomeSelectorCreator(BiomeSelectorScope), spawnGroup, this(), weight, minGroupSize, maxGroupSize)
}


/* MIGRATION2612_0 +++++ ADD START +++++ //
// Configuration

fun plantConfigurationOf(blockState: BlockState, groundBlock: Block? = null): SimpleBlockConfiguration {
    val blockPredicate = if (groundBlock == null) {
        BlockPredicate.ONLY_IN_AIR_PREDICATE
    } else {
        BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesBlocks(Direction.DOWN.unitVec3i, groundBlock))
    }
    // 骨粉で生成するときも空気と下地の条件を評価するのだ～🌱
    return SimpleBlockConfiguration(RuleBasedStateProvider.ifTrueThenProvide(blockPredicate, BlockStateProvider.simple(blockState)))
}


// MIGRATION2612_0 +++++ ADD END +++++ */
// BiomeSelectorScope

object BiomeSelectorScope

context(_: BiomeSelectorScope) val all: Predicate<BiomeSelectionContext> get() = BiomeSelectors.all()
context(_: BiomeSelectorScope) val overworld: Predicate<BiomeSelectionContext> get() = +BiomeTags.IS_OVERWORLD // BiomeSelectors.foundInOverworld() はTerraBlenderの追加バイオームを無視する
context(_: BiomeSelectorScope) val nether: Predicate<BiomeSelectionContext> get() = +BiomeTags.IS_NETHER // 上と同じ
context(_: BiomeSelectorScope) val end: Predicate<BiomeSelectionContext> get() = +BiomeTags.IS_END // 上と同じ
context(_: BiomeSelectorScope) operator fun ResourceKey<Biome>.unaryPlus(): Predicate<BiomeSelectionContext> = BiomeSelectors.includeByKey(this)
context(_: BiomeSelectorScope) operator fun TagKey<Biome>.unaryPlus(): Predicate<BiomeSelectionContext> = BiomeSelectors.tag(this)
// MIGRATION2612_0 ----- DELETE START ----- //
context(_: BiomeSelectorScope) operator fun BiomeCondition.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { this.test(it.biomeRegistryEntry) }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
context(_: BiomeSelectorScope) operator fun BiomeCondition.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { this.test(it.biomeHolder) }
// MIGRATION2612_0 +++++ ADD END +++++ */
context(_: BiomeSelectorScope) operator fun Predicate<BiomeSelectionContext>.not(): Predicate<BiomeSelectionContext> = this.negate()
context(_: BiomeSelectorScope) operator fun Predicate<BiomeSelectionContext>.times(other: Predicate<BiomeSelectionContext>): Predicate<BiomeSelectionContext> = this.and(other)
context(_: BiomeSelectorScope) operator fun Predicate<BiomeSelectionContext>.plus(other: Predicate<BiomeSelectionContext>): Predicate<BiomeSelectionContext> = this.or(other)
// MIGRATION2612_0 ----- DELETE START ----- //
context(_: BiomeSelectorScope) operator fun TemperatureCategory.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { it.biomeRegistryEntry.temperatureCategory == this }
context(_: BiomeSelectorScope) operator fun HumidityCategory.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { it.biomeRegistryEntry.humidityCategory == this }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
context(_: BiomeSelectorScope) operator fun TemperatureCategory.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { it.biomeHolder.temperatureCategory == this }
context(_: BiomeSelectorScope) operator fun HumidityCategory.unaryPlus(): Predicate<BiomeSelectionContext> = Predicate { it.biomeHolder.humidityCategory == this }
// MIGRATION2612_0 +++++ ADD END +++++ */
context(_: BiomeSelectorScope) val cold get() = +TemperatureCategory.LOW
context(_: BiomeSelectorScope) val warm get() = +TemperatureCategory.MEDIUM
context(_: BiomeSelectorScope) val hot get() = +TemperatureCategory.HIGH
context(_: BiomeSelectorScope) val arid get() = +HumidityCategory.LOW
context(_: BiomeSelectorScope) val mesic get() = +HumidityCategory.MEDIUM
context(_: BiomeSelectorScope) val humid get() = +HumidityCategory.HIGH
// MIGRATION2612_0 ----- DELETE START ----- //
context(magicPlantCard: MagicPlantCard<*>, _: BiomeSelectorScope) val defaultTraits get(): Predicate<BiomeSelectionContext> = Predicate { magicPlantCard.hasEnvironmentAdaptation(false, it.biomeRegistryEntry.temperatureCategory, it.biomeRegistryEntry.humidityCategory) }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
context(magicPlantCard: MagicPlantCard<*>, _: BiomeSelectorScope) val defaultTraits get(): Predicate<BiomeSelectionContext> = Predicate { magicPlantCard.hasEnvironmentAdaptation(false, it.biomeHolder.temperatureCategory, it.biomeHolder.humidityCategory) }
// MIGRATION2612_0 +++++ ADD END +++++ */


// PlacementModifier

object PlacementModifiersScope

fun placementModifiers(block: PlacementModifiersScope.() -> List<PlacementModifier>) = block(PlacementModifiersScope)

context(_: PlacementModifiersScope)
fun randomIntCount(count: Double): List<PlacementModifier> {
    val min = count.floorToInt()
    val rate = ((count - min.toDouble()) * 100).roundToInt()
    if (rate == 0) return count(min)
    if (rate == 100) return count(min + 1)
    // MIGRATION2612_0 ----- DELETE START ----- //
    val dataPool = SimpleWeightedRandomList.builder<IntProvider>()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val dataPool: WeightedList<IntProvider> = WeightedList.builder<IntProvider>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        .add(ConstantInt.of(min), 100 - rate)
        .add(ConstantInt.of(min + 1), rate)
        .build()
    val intProvider = WeightedListInt(dataPool)
    return listOf(CountPlacement.of(intProvider))
}

context(_: PlacementModifiersScope)
fun count(count: Int): List<PlacementModifier> = listOf(CountPlacement.of(count))

context(_: PlacementModifiersScope)
fun per(chance: Int): List<PlacementModifier> = listOf(RarityFilter.onAverageOnceEvery(chance))

/* MIGRATION2612_0 +++++ ADD START +++++ //
context(_: PlacementModifiersScope)
fun scatter(tries: Int, xzSpread: Int, ySpread: Int): List<PlacementModifier> = count(tries) + RandomOffsetPlacement.ofTriangle(xzSpread, ySpread)

// MIGRATION2612_0 +++++ ADD END +++++ */
context(_: PlacementModifiersScope)
fun tree(saplingBlock: Block): List<PlacementModifier> = listOf(
    InSquarePlacement.spread(),
    SurfaceWaterDepthFilter.forMaxDepth(0),
    PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
    BiomeFilter.biome(),
    PlacementUtils.filteredByBlockSurvival(saplingBlock),
)

context(_: PlacementModifiersScope)
fun uniformOre(minOffset: Int, maxOffset: Int): List<PlacementModifier> = listOf(
    InSquarePlacement.spread(),
    HeightRangePlacement.uniform(VerticalAnchor.absolute(minOffset), VerticalAnchor.absolute(maxOffset)),
    BiomeFilter.biome(),
)

fun interface HorizontalPlacementType {
    fun getPlacementModifiers(): List<PlacementModifier>
}

/** 半径8未満のFeatureまで可能。 */
context(_: PlacementModifiersScope)
val none
    get() = HorizontalPlacementType { listOf() }

/** 半径8未満のFeatureまで可能。 */
context(_: PlacementModifiersScope)
val square
    get() = HorizontalPlacementType { listOf(InSquarePlacement.spread()) }

/** 半径16未満のFeatureまで可能。 */
context(_: PlacementModifiersScope)
val center
    get() = HorizontalPlacementType { listOf(RandomOffsetPlacement.horizontal(ConstantInt.of(8))) }

fun interface VerticalPlacementType {
    fun getPlacementModifiers(): List<PlacementModifier>
}

context(_: PlacementModifiersScope)
val surface
    get() = VerticalPlacementType { listOf(PlacementUtils.HEIGHTMAP) }

context(_: PlacementModifiersScope)
val nether
    get() = VerticalPlacementType {
        listOf(
            PlacementUtils.FULL_RANGE,
            EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
            RandomOffsetPlacement.vertical(ConstantInt.of(1)),
        )
    }

context(_: PlacementModifiersScope)
val underground
    get() = VerticalPlacementType {
        listOf(
            PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
            EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
            RandomOffsetPlacement.vertical(ConstantInt.of(1)),
        )
    }

/** 溶岩の水面の直上なのだ～🌱 */
context(_: PlacementModifiersScope)
val aboveLava
    get() = VerticalPlacementType {
        listOf(
            PlacementUtils.FULL_RANGE,
            EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.matchesBlocks(Blocks.LAVA), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
            RandomOffsetPlacement.vertical(ConstantInt.of(1)),
        )
    }

context(_: PlacementModifiersScope)
fun rangedNether(minY: Int, maxY: Int) = VerticalPlacementType {
    listOf(
        HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)),
        EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
        RandomOffsetPlacement.vertical(ConstantInt.of(1)),
    )
}

context(_: PlacementModifiersScope)
fun flower(horizontal: HorizontalPlacementType, vertical: VerticalPlacementType): List<PlacementModifier> {
    return listOf(
        *horizontal.getPlacementModifiers().toTypedArray(),
        *vertical.getPlacementModifiers().toTypedArray(),
        BiomeFilter.biome(),
    )
}


// Structure

context(_: BootstrapContext<*>)
fun RuleStructureProcessor(vararg rules: ProcessorRule): RuleProcessor {
    return RuleProcessor(rules.toList())
}

context(_: BootstrapContext<*>)
fun StructureProcessorList(vararg processors: StructureProcessor): StructureProcessorList {
    return StructureProcessorList(processors.toList())
}

context(_: BootstrapContext<*>)
fun SinglePoolElement(location: Identifier, processorsKey: ResourceKey<StructureProcessorList>, projection: StructureTemplatePool.Projection): StructurePoolElement {
    return StructurePoolElement.single(location.string, Registries.PROCESSOR_LIST[processorsKey]).apply(projection)
}

context(_: BootstrapContext<*>)
fun StructurePool(fallbackKey: ResourceKey<StructureTemplatePool>, vararg elements: Pair<StructurePoolElement, Int>): StructureTemplatePool {
    return StructureTemplatePool(Registries.TEMPLATE_POOL[fallbackKey], elements.map { com.mojang.datafixers.util.Pair.of(it.first, it.second) })
}
