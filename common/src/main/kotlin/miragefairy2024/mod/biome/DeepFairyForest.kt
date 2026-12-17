package miragefairy2024.mod.biome

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.materials.BlockMaterialCard
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.contents.haimeviska.GIANT_HAIMEVISKA_DEEP_FAIRY_FOREST_PLACED_FEATURE_KEY
import miragefairy2024.util.AdvancementCard
import miragefairy2024.util.AdvancementCardType
import miragefairy2024.util.EnJa
import miragefairy2024.util.createItemStack
import miragefairy2024.util.flower
import miragefairy2024.util.generator
import miragefairy2024.util.getSurfaceNoiseThreshold
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.plantConfigurationOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.registerConfiguredFeature
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.registerFlowerConfiguredFeature
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.registerPlacedFeature
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.scatter
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.square
import miragefairy2024.util.surface
import miragefairy2024.util.with
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BiomeDefaultFeatures
import net.minecraft.data.worldgen.placement.AquaticPlacements
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.worldgen.placement.PlacementUtils
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.data.worldgen.placement.VegetationPlacements
import net.minecraft.tags.BiomeTags
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.attribute.EnvironmentAttributes
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.BiomeGenerationSettings
import net.minecraft.world.level.biome.BiomeSpecialEffects
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.biome.MobSpawnSettings
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.Noises
import net.minecraft.world.level.levelgen.SurfaceRules
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver
import net.minecraft.world.level.levelgen.feature.Feature
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.levelgen.placement.PlacedFeature

object DeepFairyForestBiomeCard : BiomeCard(
    "deep_fairy_forest", EnJa("Deep Fairy Forest", "妖精の樹海"),
    advancementCreator = {
        AdvancementCard(
            identifier = identifier,
            context = AdvancementCard.Sub { FairyForestBiomeCard.advancement!!.await() },
            icon = { TreeBlockCard.SAPLING.item().createItemStack() },
            name = EnJa("The Forest of Memories", "記憶の森"),
            description = EnJa("Travel the overworld and discover the Deep Fairy Forest", "地上を旅して妖精の樹海を探す"),
            criterion = AdvancementCard.visit(key),
            type = AdvancementCardType.TOAST_ONLY,
        )
    },
    BiomeTags.IS_OVERWORLD, BiomeTags.IS_FOREST, FAIRY_BIOME_TAG,
) {
    private val mirameraPlacedFeatureKey = Registries.PLACED_FEATURE with MirageFairy2024.identifier("miramera_deep_fairy_forest")

    override fun createBiome(placedFeatureLookup: HolderGetter<PlacedFeature>, configuredCarverLookup: HolderGetter<ConfiguredWorldCarver<*>>): Biome {
        return Biome.BiomeBuilder()
            .hasPrecipitation(true)
            .temperature(0.4F)
            .downfall(0.6F)
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 0xD1FCFF)
            .setAttribute(EnvironmentAttributes.FOG_COLOR, 0xB7C9FF)
            .setAttribute(EnvironmentAttributes.SKY_COLOR, 0x87A9FF)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            .specialEffects(
                BiomeSpecialEffects.Builder()
                    .waterColor(0xD1FCFF)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    .waterFogColor(0xD1FCFF)
                    .fogColor(0xB7C9FF)
                    .skyColor(0x87A9FF)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    .grassColorOverride(0x31EDCD)
                    .foliageColorOverride(0xB2A8FF)
                    .build(),
            )
            .mobSpawnSettings(MobSpawnSettings.Builder().also { spawnSettings ->

                BiomeDefaultFeatures.commonSpawns(spawnSettings)
                // MIGRATION2612_0 ----- DELETE START ----- //
                spawnSettings.addSpawn(MobCategory.MONSTER, MobSpawnSettings.SpawnerData(EntityType.WITCH, 100, 1, 4))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                spawnSettings.addSpawn(MobCategory.MONSTER, 100, MobSpawnSettings.SpawnerData(EntityType.WITCH, 1, 4))
                // MIGRATION2612_0 +++++ ADD END +++++ */

                // MIGRATION2612_0 ----- DELETE START ----- //
                spawnSettings.addSpawn(MobCategory.CREATURE, MobSpawnSettings.SpawnerData(EntityType.WOLF, 8, 4, 4))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                spawnSettings.addSpawn(MobCategory.CREATURE, 8, MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 4))
                // MIGRATION2612_0 +++++ ADD END +++++ */

                // TODO 地形生成バグが消えたのでこれも削除を検討
                // River Mobs
                // MIGRATION2612_0 ----- DELETE START ----- //
                spawnSettings.addSpawn(MobCategory.WATER_CREATURE, MobSpawnSettings.SpawnerData(EntityType.SQUID, 2, 1, 4))
                spawnSettings.addSpawn(MobCategory.WATER_AMBIENT, MobSpawnSettings.SpawnerData(EntityType.SALMON, 5, 1, 5))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                spawnSettings.addSpawn(MobCategory.WATER_CREATURE, 2, MobSpawnSettings.SpawnerData(EntityType.SQUID, 1, 4))
                spawnSettings.addSpawn(MobCategory.WATER_AMBIENT, 5, MobSpawnSettings.SpawnerData(EntityType.SALMON, 1, 5))
                // MIGRATION2612_0 +++++ ADD END +++++ */

            }.build())
            .generationSettings(BiomeGenerationSettings.Builder(placedFeatureLookup, configuredCarverLookup).also { lookupBackedBuilder ->

                // BasicFeatures
                BiomeDefaultFeatures.addDefaultCarversAndLakes(lookupBackedBuilder)
                BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder)
                BiomeDefaultFeatures.addDefaultMonsterRoom(lookupBackedBuilder)
                BiomeDefaultFeatures.addDefaultUndergroundVariety(lookupBackedBuilder)
                BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder)
                BiomeDefaultFeatures.addSurfaceFreezing(lookupBackedBuilder)

                BiomeDefaultFeatures.addMossyStoneBlock(lookupBackedBuilder)
                BiomeDefaultFeatures.addForestFlowers(lookupBackedBuilder)
                BiomeDefaultFeatures.addFerns(lookupBackedBuilder)

                BiomeDefaultFeatures.addDefaultOres(lookupBackedBuilder)
                BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder)

                lookupBackedBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ElevatedSpawnerFeatureCard.placedFeatureKey)

                lookupBackedBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, GIANT_HAIMEVISKA_DEEP_FAIRY_FOREST_PLACED_FEATURE_KEY)

                BiomeDefaultFeatures.addTaigaGrass(lookupBackedBuilder)
                lookupBackedBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH)
                BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder)

                // TODO 地形生成バグが消えたのでこれも削除を検討
                lookupBackedBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_RIVER)

                lookupBackedBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, mirameraPlacedFeatureKey)

            }.build()).build()
    }

    context(_: ModContext)
    override fun init() {
        super.init()

        // ミラメラ
        // MIGRATION2612_0 ----- DELETE START ----- //
        Feature.FLOWER.generator(MirageFairy2024.identifier("miramera_deep_fairy_forest")) {
            registerConfiguredFeature { RandomPatchConfiguration(1, 0, 0, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, SimpleBlockConfiguration(BlockStateProvider.simple(BlockMaterialCard.MIRAMERA.block())))) }.generator {
                registerPlacedFeature(mirameraPlacedFeatureKey) { flower(square, surface) }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Feature.SIMPLE_BLOCK.generator(MirageFairy2024.identifier("miramera_deep_fairy_forest")) {
            registerFlowerConfiguredFeature { plantConfigurationOf(BlockMaterialCard.MIRAMERA.block().defaultBlockState()) }.generator {
                registerPlacedFeature(mirameraPlacedFeatureKey) { flower(square, surface) + scatter(1, 0, 0) }
        // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }

        registerOverworldSurfaceRules {
            SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(
                    SurfaceRules.ON_FLOOR,
                    SurfaceRules.ifTrue(
                        SurfaceRules.waterBlockCheck(-1, 0),
                        SurfaceRules.ifTrue(
                            SurfaceRules.isBiome(key),
                            SurfaceRules.sequence(
                                SurfaceRules.ifTrue(
                                    SurfaceRules.noiseCondition(Noises.SURFACE, getSurfaceNoiseThreshold(Noises.SURFACE, 0.25), Double.MAX_VALUE),
                                    SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState()),
                                ),
                                SurfaceRules.ifTrue(
                                    SurfaceRules.noiseCondition(Noises.SURFACE, getSurfaceNoiseThreshold(Noises.SURFACE, 0.64), Double.MAX_VALUE),
                                    SurfaceRules.state(Blocks.PODZOL.defaultBlockState()),
                                ),
                            ),
                        ),
                    ),
                ),
            )
        }

        registerOverworldBiomeOverride(Biomes.TAIGA)
        registerOverworldBiomeOverride(Biomes.OLD_GROWTH_PINE_TAIGA)
        registerOverworldBiomeOverride(Biomes.OLD_GROWTH_SPRUCE_TAIGA)
        registerOverworldBiomeOverride(Biomes.SNOWY_TAIGA)

    }
}
