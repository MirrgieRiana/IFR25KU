package miragefairy2024.mod

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.lib.PlacedItemFeature
import miragefairy2024.mod.biome.FAIRY_BIOME_TAG
import miragefairy2024.mod.biome.OldGrowthAmberForestBiomeCard
import miragefairy2024.mod.biome.RetrospectiveCityBiomeCard
import miragefairy2024.mod.biome.onResinCement
import miragefairy2024.mod.biome.onRetrospectiveCityFloor
import miragefairy2024.mod.materials.BlockMaterialCard
import miragefairy2024.mod.materials.MaterialCard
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
import miragefairy2024.util.PlacementModifiersScope
import miragefairy2024.util.Registration
import miragefairy2024.util.createItemStack
import miragefairy2024.util.flower
import miragefairy2024.util.generator
import miragefairy2024.util.invoke
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.notEmptyOrNull
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.per
import miragefairy2024.util.placeWhenVegetalDecoration
import miragefairy2024.util.register
import miragefairy2024.util.registerConfiguredFeature
import miragefairy2024.util.registerPlacedFeature
import miragefairy2024.util.square
import miragefairy2024.util.surface
import miragefairy2024.util.text
import miragefairy2024.util.translate
import miragefairy2024.util.unaryPlus
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BiomeTags
import net.minecraft.util.valueproviders.IntProvider
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.valueproviders.IntProviders
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration
import net.minecraft.world.level.levelgen.placement.PlacementModifier

val DEBRIS_FEATURE = DebrisFeature(DebrisFeature.Config.CODEC)

enum class DebrisCard(
    path: String,
    val perChunks: Int,
    val count: IntRange,
    val itemStackGetter: () -> ItemStack,
    val biomeCondition: BiomeCondition,
    val extraPlacementModifier: PlacementModifiersScope.() -> List<PlacementModifier> = { emptyList() },
) {
    STICK("stick", 32, 2..6, { Items.STICK.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    STICK_DENSE("stick_dense", 32 / 8, 2..6, { Items.STICK.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_FOREST)),
    BONE("bone", 64, 2..6, { Items.BONE.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    STRING("string", 64, 2..6, { Items.STRING.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    FLINT("flint", 64, 2..6, { Items.FLINT.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    RAW_IRON("raw_iron", 128, 2..6, { Items.RAW_IRON.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    RAW_IRON_DENSE("raw_iron_dense", 128 / 2, 8..24, { Items.RAW_IRON.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_MOUNTAIN)),
    RAW_COPPER("raw_copper", 128, 2..6, { Items.RAW_COPPER.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    RAW_COPPER_DENSE("raw_copper_dense", 128 / 2, 8..24, { Items.RAW_COPPER.createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_MOUNTAIN)),
    XARPITE("xarpite", 128, 2..6, { MaterialCard.XARPITE.item().createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    FAIRY_SCALES("fairy_scales", 128, 2..6, { MaterialCard.FAIRY_SCALES.item().createItemStack() }, BiomeCondition.BiomeTag(BiomeTags.IS_OVERWORLD)),
    FAIRY_SCALES_DENSE("fairy_scales_dense", 128 / 2, 8..24, { MaterialCard.FAIRY_SCALES.item().createItemStack() }, BiomeCondition.BiomeTag(FAIRY_BIOME_TAG)),

    RETROSPECTIVE_CITY_XARPITE("retrospective_city/xarpite", 8, 1..2, { MaterialCard.XARPITE.item().createItemStack() }, BiomeCondition.BiomeKey(RetrospectiveCityBiomeCard.key), extraPlacementModifier = { onRetrospectiveCityFloor }),
    RETROSPECTIVE_CITY_CHAOS_STONE("retrospective_city/chaos_stone", 8, 1..1, { MaterialCard.CHAOS_STONE.item().createItemStack() }, BiomeCondition.BiomeKey(RetrospectiveCityBiomeCard.key), extraPlacementModifier = { onRetrospectiveCityFloor }),
    RETROSPECTIVE_CITY_MIRAGIDIAN_SHARD("retrospective_city/miragidian_shard", 8, 1..4, { MaterialCard.MIRAGIDIAN_SHARD.item().createItemStack() }, BiomeCondition.BiomeKey(RetrospectiveCityBiomeCard.key), extraPlacementModifier = { onRetrospectiveCityFloor }),
    RETROSPECTIVE_CITY_COBBLED_AURA_RESISTANT_CERAMIC("retrospective_city/cobbled_aura_resistant_ceramic", 1, 8..24, { BlockMaterialCard.COBBLED_AURA_RESISTANT_CERAMIC.item().createItemStack() }, BiomeCondition.BiomeKey(RetrospectiveCityBiomeCard.key), extraPlacementModifier = { onRetrospectiveCityFloor }),
    RETROSPECTIVE_CITY_AURA_RESISTANT_CERAMIC_BRICKS("retrospective_city/aura_resistant_ceramic_bricks", 2, 4..12, { BlockMaterialCard.AURA_RESISTANT_CERAMIC_BRICKS.item().createItemStack() }, BiomeCondition.BiomeKey(RetrospectiveCityBiomeCard.key), extraPlacementModifier = { onRetrospectiveCityFloor }),

    OLD_GROWTH_AMBER_FOREST_COPAL("old_growth_amber_forest/copal", 128, 2..6, { MaterialCard.COPAL.item().createItemStack() }, BiomeCondition.BiomeKey(OldGrowthAmberForestBiomeCard.key), extraPlacementModifier = { onResinCement }),
    OLD_GROWTH_AMBER_FOREST_RETINITE("old_growth_amber_forest/retinite", 128, 2..6, { MaterialCard.RETINITE.item().createItemStack() }, BiomeCondition.BiomeKey(OldGrowthAmberForestBiomeCard.key), extraPlacementModifier = { onResinCement }),
    OLD_GROWTH_AMBER_FOREST_STICK("old_growth_amber_forest/stick", 32 / 4, 2..6, { Items.STICK.createItemStack() }, BiomeCondition.BiomeKey(OldGrowthAmberForestBiomeCard.key), extraPlacementModifier = { onResinCement }),
    OLD_GROWTH_AMBER_FOREST_PLASTIC_TREE_SAP("old_growth_amber_forest/plastic_tree_sap", 32 / 4, 2..6, { MaterialCard.PLASTIC_TREE_SAP.item().createItemStack() }, BiomeCondition.BiomeKey(OldGrowthAmberForestBiomeCard.key), extraPlacementModifier = { onResinCement }),
    ;

    val identifier = MirageFairy2024.identifier("${path}_debris")

    companion object {
        val CODEC: Codec<DebrisCard> = Identifier.CODEC.xmap(
            { identifier -> DebrisCard.entries.first { it.identifier == identifier } },
            { card -> card.identifier },
        )
    }
}

context(_: ModContext)
fun initDebrisModule() {
    DebrisRecipeViewerCategoryCard.init()

    Registration(BuiltInRegistries.FEATURE, MirageFairy2024.identifier("debris")) { DEBRIS_FEATURE }.register()

    DebrisCard.entries.forEach { card ->
        DEBRIS_FEATURE.generator(card.identifier) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            registerConfiguredFeature { DebrisFeature.Config(UniformInt.of(card.count.first, card.count.last), card.itemStackGetter()) }.generator {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            registerConfiguredFeature { DebrisFeature.Config(UniformInt.of(card.count.first, card.count.last), ItemStackTemplate.fromNonEmptyStack(card.itemStackGetter())) }.generator {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                registerPlacedFeature {
                    per(card.perChunks) + flower(square, surface) + card.extraPlacementModifier(this)
                }.placeWhenVegetalDecoration { +card.biomeCondition }
            }
        }
    }
}

class DebrisFeature(codec: Codec<Config>) : PlacedItemFeature<DebrisFeature.Config>(codec) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    class Config(val count: IntProvider, val itemStack: ItemStack) : FeatureConfiguration {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    class Config(val count: IntProvider, val itemStackTemplate: ItemStackTemplate) : FeatureConfiguration {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        companion object {
            val CODEC: Codec<Config> = RecordCodecBuilder.create { instance ->
                instance.group(
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    IntProvider.codec(1, 256).fieldOf("count").forGetter { it.count },
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    IntProviders.codec(1, 256).fieldOf("count").forGetter { it.count },
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    ItemStack.CODEC.fieldOf("item").forGetter { it.itemStack },
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    ItemStackTemplate.CODEC.fieldOf("item").forGetter { it.itemStackTemplate },
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                ).apply(instance, ::Config)
            }
        }
        /* MIGRATION2612_0 +++++ ADD START +++++ //

        private val itemStack by lazy { itemStackTemplate.create().notEmptyOrNull }

        fun createItemStack() = itemStack?.copy()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getCount(context: FeaturePlaceContext<Config>) = context.config().count.sample(context.random())
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun createItemStack(context: FeaturePlaceContext<Config>) = context.config().itemStack.copy()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun createItemStack(context: FeaturePlaceContext<Config>) = context.config().createItemStack()
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

object DebrisRecipeViewerCategoryCard : RecipeViewerCategoryCard<DebrisCard>() {
    override fun getId() = MirageFairy2024.identifier("debris")
    override fun getName() = EnJa("Debris", "がれき")
    override fun getIcon() = MaterialCard.FAIRY_SCALES.item().createItemStack()
    override fun getRecipeCodec(registryAccess: RegistryAccess) = DebrisCard.CODEC
    override fun getOutputs(recipeEntry: RecipeEntry<DebrisCard>) = listOf(recipeEntry.recipe.itemStackGetter())

    override fun createRecipeEntries(registryAccess: RegistryAccess): Iterable<RecipeEntry<DebrisCard>> {
        return DebrisCard.entries.map { RecipeEntry(registryAccess, it.identifier, it, true) }
    }

    override fun createView(recipeEntry: RecipeEntry<DebrisCard>, level: Level) = View {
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
            view += OutputSlotView(recipeEntry.recipe.itemStackGetter())
        }
    }
}
