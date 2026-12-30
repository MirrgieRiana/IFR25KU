package miragefairy2024.mod.materials

import miragefairy2024.DataGenerationEvents
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.PoemList
import miragefairy2024.mod.biome.RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG
import miragefairy2024.mod.biome.RETROSPECTIVE_CITY_FLOOR_BLOCK_TAG
import miragefairy2024.mod.biome.RetrospectiveCityBiomeCard
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.enchantment.contents.STICKY_MINING_BLOCK_TAG
import miragefairy2024.mod.fairy.SOUL_STREAM_CONTAINABLE_TAG
import miragefairy2024.mod.machine.AthanorRecipeCard
import miragefairy2024.mod.machine.AuraReflectorFurnaceRecipeCard
import miragefairy2024.mod.machine.SimpleMachineRecipe
import miragefairy2024.mod.machine.registerSimpleMachineRecipeGeneration
import miragefairy2024.mod.materials.contents.DayflowerBlock
import miragefairy2024.mod.materials.contents.EggBlock
import miragefairy2024.mod.materials.contents.FairyCrystalGlassBlock
import miragefairy2024.mod.materials.contents.LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG
import miragefairy2024.mod.materials.contents.LocalVacuumDecayBlock
import miragefairy2024.mod.materials.contents.MirageLeavesBlock
import miragefairy2024.mod.materials.contents.MiragidianLampBlock
import miragefairy2024.mod.materials.contents.MirameraBlock
import miragefairy2024.mod.materials.contents.NectarflowerBlock
import miragefairy2024.mod.materials.contents.SemiOpaqueTransparentBlock
import miragefairy2024.mod.materials.contents.createFairyCrystalGlassBlockModel
import miragefairy2024.mod.materials.contents.createFairyCrystalGlassFrameBlockModel
import miragefairy2024.mod.materials.contents.createLocalVacuumDecayModel
import miragefairy2024.mod.poem
import miragefairy2024.mod.registerPoem
import miragefairy2024.mod.registerPoemGeneration
import miragefairy2024.mod.tool.MINEABLE_WITH_NOISE_BLOCK_TAG
import miragefairy2024.util.AdvancementCard
import miragefairy2024.util.AdvancementCardType
import miragefairy2024.util.BlockStateVariant
import miragefairy2024.util.BlockStateVariantRotation
import miragefairy2024.util.EnJa
import miragefairy2024.util.ItemLootPoolEntry
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.Registration
import miragefairy2024.util.identifierOf
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.blockItemPropertiesOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.createItemStack
import miragefairy2024.util.enJa
import miragefairy2024.util.from
import miragefairy2024.util.generator
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.modId
import miragefairy2024.util.on
import miragefairy2024.util.propertiesOf
import miragefairy2024.util.register
import miragefairy2024.util.registerBlockAndItemTagGeneration
import miragefairy2024.util.registerBlockFamily
import miragefairy2024.util.registerBlockGeneratedModelGeneration
import miragefairy2024.util.registerBlockStateGeneration
import miragefairy2024.util.registerChild
import miragefairy2024.util.registerComposterInput
import miragefairy2024.util.registerCompressionRecipeGeneration
import miragefairy2024.util.registerCrossBlockModelGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerFlammable
import miragefairy2024.util.registerGeneratedModelGeneration
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerLootTableGeneration
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerShapedRecipeGeneration
import miragefairy2024.util.registerShapelessRecipeGeneration
import miragefairy2024.util.registerSingletonBlockStateGeneration
import miragefairy2024.util.registerSmeltingRecipeGeneration
import miragefairy2024.util.registerStonecutterRecipeGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerTranslucentRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.string
import miragefairy2024.util.times
import miragefairy2024.util.toIngredient
import miragefairy2024.util.toItemTag
import miragefairy2024.util.with
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.withId
// MIGRATION2612_0 +++++ ADD END +++++ */
import mirrg.kotlin.gson.hydrogen.jsonArray
import mirrg.kotlin.gson.hydrogen.jsonElement
import mirrg.kotlin.gson.hydrogen.jsonObject
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.CookingBookCategory
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HoneyBlock
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.WallBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition

val AURA_RESISTANT_CERAMICS_TAG = MirageFairy2024.identifier("aura_resistant_ceramics").toItemTag()
val AURA_RESISTANT_CERAMIC_SLABS_TAG = MirageFairy2024.identifier("aura_resistant_ceramic_slabs").toItemTag()
val AURA_RESISTANT_CERAMIC_STAIRS_TAG = MirageFairy2024.identifier("aura_resistant_ceramic_stairs").toItemTag()

open class BlockMaterialCard(
    path: String,
    private val name: EnJa,
    private val poemList: PoemList,
    private val mapColor: MapColor,
    private val hardness: Float,
    private val resistance: Float,
    val ore: Ore? = null,
    val tags: List<TagKey<Block>>? = null,
    val advancementCreator: (BlockMaterialCard.() -> AdvancementCard)? = null,
) {
    companion object {
        val entries = mutableListOf<BlockMaterialCard>()
        private operator fun BlockMaterialCard.not() = this.apply { entries.add(this) }

        val MAGNETITE_BLOCK = !BlockMaterialCard(
            "magnetite_block", EnJa("Magnetite Block", "磁鉄鉱ブロック"),
            PoemList(null),
            MapColor.TERRACOTTA_BLUE, 5.0F, 5.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.MAGNETITE),
        ).needTool(ToolType.PICKAXE).beaconBase().tag(STICKY_MINING_BLOCK_TAG).init {
            registerCompressionRecipeGeneration(MaterialCard.MAGNETITE.item, { MaterialCard.MAGNETITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val FLUORITE_BLOCK = !BlockMaterialCard(
            "fluorite_block", EnJa("Fluorite Block", "蛍石ブロック"),
            PoemList(null),
            MapColor.WARPED_WART_BLOCK, 5.0F, 5.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.FLUORITE),
        ).needTool(ToolType.PICKAXE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.FLUORITE.item, { MaterialCard.FLUORITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val SULFUR_BLOCK = !BlockMaterialCard(
            "sulfur_block", EnJa("Sulfur Block", "硫黄ブロック"),
            PoemList(null),
            MapColor.COLOR_YELLOW, 5.0F, 5.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.SULFUR),
        ).needTool(ToolType.PICKAXE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.SULFUR.item, { MaterialCard.SULFUR.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val NEPHRITE_BLOCK = !BlockMaterialCard(
            "nephrite_block", EnJa("Nephrite Block", "ネフライトブロック"),
            PoemList(null),
            MapColor.WARPED_WART_BLOCK, 5.0F, 5.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.NEPHRITE),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.NEPHRITE.item, { MaterialCard.NEPHRITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val XARPITE_BLOCK = !BlockMaterialCard(
            "xarpite_block", EnJa("Xarpite Block", "紅天石ブロック"),
            PoemList(2).poem(EnJa("Loss and reconstruction of perception", "夢の世界の如き紅。")),
            MapColor.NETHER, 3.0F, 3.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.XARPITE),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.XARPITE.item, { MaterialCard.XARPITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val MIRAGE_LEAVES_BLOCK: BlockMaterialCard = !object : BlockMaterialCard(
            "mirage_leaves_block", EnJa("Mirage Leaves Block", "ミラージュの葉ブロック"),
            PoemList(1).poem("Archive the forgotten leaves", "喪われ、そして収集されたメメント。"),
            MapColor.WARPED_STEM, 2.0F, 2.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = MirageLeavesBlock(properties)
        }.sound(SoundType.GLASS).tag(BlockTags.MINEABLE_WITH_HOE).init {
            registerCompressionRecipeGeneration(MaterialCard.MIRAGE_LEAVES.item, { MaterialCard.MIRAGE_LEAVES.item().toIngredient() }, item, { item().toIngredient() })
            item.registerComposterInput(0.65F)
            block.registerFlammable(60, 20)
        }
        val AURA_RESISTANT_CERAMIC: BlockMaterialCard = !object : BlockMaterialCard(
            "aura_resistant_ceramic", EnJa("Protective Aura-Resistant Ceramic", "守護の耐霊石"),
            PoemList(2).poem(EnJa("The eternally glorious city of Xarperia", "恒久の栄華を讃える紅天市街――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            context(_: ModContext)
            override fun initModelGeneration() {
                DataGenerationEvents.onGenerateCubeBottomTopBlockModel {
                    Pair(
                        "block/" * block().getIdentifier(),
                        Triple(
                            "block/" * block().getIdentifier(),
                            "block/" * block().getIdentifier(),
                            "block/" * block().getIdentifier() * "_side",
                        ),
                    )
                }
            }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            // TODO 分解することで液体燃料が取れる
            registerShapedRecipeGeneration(item, count = 2) {
                pattern("##")
                define('#', SMOOTH_AURA_RESISTANT_CERAMIC.item)
            } on SMOOTH_AURA_RESISTANT_CERAMIC.item
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
        }
        val AURA_RESISTANT_CERAMIC_SLAB: BlockMaterialCard = !object : BlockMaterialCard(
            "aura_resistant_ceramic_slab", EnJa("Protective Aura-Resistant Ceramic Slab", "守護の耐霊石のハーフブロック"),
            PoemList(2).poem(EnJa("The unified meta-/retro-physics theory", "光素力学と万物の理論の統合――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.SLABS).tag(AURA_RESISTANT_CERAMIC_SLABS_TAG).init {
            registerBlockFamily(AURA_RESISTANT_CERAMIC.block, true) { it.slab(block()) }
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(AURA_RESISTANT_CERAMIC.item, item, 2)
        }
        val AURA_RESISTANT_CERAMIC_STAIRS: BlockMaterialCard = !object : BlockMaterialCard(
            "aura_resistant_ceramic_stairs", EnJa("Protective Aura-Resistant Ceramic Stairs", "守護の耐霊石の階段"),
            PoemList(2).poem(EnJa("The final creative research of humanity", "アカーシャに続く路――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(AURA_RESISTANT_CERAMIC.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.STAIRS).tag(AURA_RESISTANT_CERAMIC_STAIRS_TAG).init {
            registerBlockFamily(AURA_RESISTANT_CERAMIC.block, true) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(AURA_RESISTANT_CERAMIC.item, item)
        }
        val COBBLED_AURA_RESISTANT_CERAMIC = !BlockMaterialCard(
            "cobbled_aura_resistant_ceramic", EnJa("Cobbled Protective Aura-Resistant Ceramic", "守護の耐霊石の丸石"),
            PoemList(2).poem(EnJa("Penetrates the monomer and solidifies", "砂岩に宿るポリテルペンの祝福――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG, RETROSPECTIVE_CITY_FLOOR_BLOCK_TAG),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            registerSimpleMachineRecipeGeneration(
                AthanorRecipeCard,
                inputs = listOf(
                    { SimpleMachineRecipe.Input(Items.SANDSTONE.toIngredient(), 1) },
                    { SimpleMachineRecipe.Input(MaterialCard.XARPITE.ore!!.ingredient(it), 1) },
                ),
                outputs = listOf({ item().createItemStack(1) }),
                duration = 20 * 60 * 5,
            ) on MaterialCard.XARPITE.ore!!.tag
        }
        val SMOOTH_AURA_RESISTANT_CERAMIC: BlockMaterialCard = !object : BlockMaterialCard(
            "smooth_aura_resistant_ceramic", EnJa("Smooth Protective Aura-Resistant Ceramic", "滑らかな守護の耐霊石"),
            PoemList(2).poem(EnJa("Turpentine improves its flowability", "空隙に走る樹脂の流れ――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            context(_: ModContext)
            override fun initModelGeneration() {
                DataGenerationEvents.onGenerateCubeAllBlockModel { Pair("block/" * block().getIdentifier(), "block/" * AURA_RESISTANT_CERAMIC.identifier) }
            }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            // MIGRATION2612_0 ----- DELETE START ----- //
            registerSmeltingRecipeGeneration(COBBLED_AURA_RESISTANT_CERAMIC.item, item) on item
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            registerSmeltingRecipeGeneration(CookingBookCategory.BLOCKS, COBBLED_AURA_RESISTANT_CERAMIC.item, item) on item
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        val POLISHED_AURA_RESISTANT_CERAMIC = !BlockMaterialCard(
            "polished_aura_resistant_ceramic", EnJa("Polished Protective Aura-Resistant Ceramic", "磨かれた守護の耐霊石"),
            PoemList(2).poem(EnJa("Economical urban astral shielding", "情緒線の被曝に備えて――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            registerShapedRecipeGeneration(item, count = 4) {
                pattern("##")
                pattern("##")
                define('#', SMOOTH_AURA_RESISTANT_CERAMIC.item)
            } on SMOOTH_AURA_RESISTANT_CERAMIC.item
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
        }
        val AURA_RESISTANT_CERAMIC_BRICKS = !BlockMaterialCard(
            "aura_resistant_ceramic_bricks", EnJa("Protective Aura-Resistant Ceramic Bricks", "守護の耐霊石レンガ"),
            PoemList(2).poem(EnJa("Protects lifeforms from radiation", "常に純潔な魂であれ――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            registerShapedRecipeGeneration(item, count = 4) {
                pattern("##")
                pattern("##")
                define('#', POLISHED_AURA_RESISTANT_CERAMIC.item)
            } on POLISHED_AURA_RESISTANT_CERAMIC.item
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(POLISHED_AURA_RESISTANT_CERAMIC.item, item)
        }
        val AURA_RESISTANT_CERAMIC_BRICKS_SLAB: BlockMaterialCard = !object : BlockMaterialCard(
            "aura_resistant_ceramic_bricks_slab", EnJa("Protective Aura-Resistant Ceramic Brick Slab", "守護の耐霊石レンガのハーフブロック"),
            PoemList(2).poem(EnJa("Transmutation caused by solar flares", "魔物と混淆しないために――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.SLABS).tag(AURA_RESISTANT_CERAMIC_SLABS_TAG).init {
            registerBlockFamily(AURA_RESISTANT_CERAMIC_BRICKS.block, false) { it.slab(block()) }
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(POLISHED_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(AURA_RESISTANT_CERAMIC_BRICKS.item, item, 2)
        }
        val AURA_RESISTANT_CERAMIC_BRICKS_STAIRS: BlockMaterialCard = !object : BlockMaterialCard(
            "aura_resistant_ceramic_bricks_stairs", EnJa("Protective Aura-Resistant Ceramic Brick Stairs", "守護の耐霊石レンガの階段"),
            PoemList(2).poem(EnJa("The scarlet roofs that protect citizens", "暮らしを守る紅い盾――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(AURA_RESISTANT_CERAMIC.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.STAIRS).tag(AURA_RESISTANT_CERAMIC_STAIRS_TAG).init {
            registerBlockFamily(AURA_RESISTANT_CERAMIC_BRICKS.block, false) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(POLISHED_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(AURA_RESISTANT_CERAMIC_BRICKS.item, item)
        }
        val CRACKED_AURA_RESISTANT_CERAMIC_BRICKS = !BlockMaterialCard(
            "cracked_aura_resistant_ceramic_bricks", EnJa("Cracked Protective Aura-Resistant Ceramic Bricks", "ひび割れた守護の耐霊石レンガ"),
            PoemList(2).poem(EnJa("Exposed and degraded fairy blood", "損傷した遺伝子の断片――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            // MIGRATION2612_0 ----- DELETE START ----- //
            registerSmeltingRecipeGeneration(AURA_RESISTANT_CERAMIC_BRICKS.item, item) on item
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            registerSmeltingRecipeGeneration(CookingBookCategory.BLOCKS, AURA_RESISTANT_CERAMIC_BRICKS.item, item) on item
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        val AURA_RESISTANT_CERAMIC_TILES = !BlockMaterialCard(
            "aura_resistant_ceramic_tiles", EnJa("Protective Aura-Resistant Ceramic Tiles", "守護の耐霊石タイル"),
            PoemList(2).poem(EnJa("Weather-resistance due to magnetite", "生存の願いを敷石に込めて――")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG, RETROSPECTIVE_CITY_FLOOR_BLOCK_TAG),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            registerShapedRecipeGeneration(item, count = 4) {
                pattern(" ##")
                pattern("## ")
                define('#', POLISHED_AURA_RESISTANT_CERAMIC.item)
            } on POLISHED_AURA_RESISTANT_CERAMIC.item
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(POLISHED_AURA_RESISTANT_CERAMIC.item, item)
        }
        val CHISELED_AURA_RESISTANT_CERAMIC = !object : BlockMaterialCard(
            "chiseled_aura_resistant_ceramic", EnJa("Chiseled Protective Aura-Resistant Ceramic", "模様入りの守護の耐霊石"),
            PoemList(2).poem(EnJa("The Truth-Gazer.", "瞳の中のサティアン。")),
            MapColor.COLOR_ORANGE, 30.0F, 30.0F, tags = listOf(RETROSPECTIVE_CITY_BUILDING_BLOCK_TAG),
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = RotatedPillarBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(AURA_RESISTANT_CERAMICS_TAG).init {
            run {
                DataGenerationEvents.onGenerateCubeColumnBlockModel {
                    Triple(
                        "block/" * identifier,
                        "block/" * identifier,
                        "block/" * AURA_RESISTANT_CERAMIC.identifier,
                    )
                }
                DataGenerationEvents.onGenerateCubeColumnHorizontalBlockModel {
                    Triple(
                        "block/" * identifier * "_horizontal",
                        "block/" * identifier,
                        "block/" * AURA_RESISTANT_CERAMIC.identifier,
                    )
                }
                block.registerVariantsBlockStateGeneration {
                    listOf(
                        propertiesOf(BlockStateProperties.AXIS with Direction.Axis.Y) with BlockStateVariant(model = "block/" * identifier),
                        propertiesOf(BlockStateProperties.AXIS with Direction.Axis.Z) with BlockStateVariant(model = "block/" * identifier * "_horizontal", x = BlockStateVariantRotation.R90),
                        propertiesOf(BlockStateProperties.AXIS with Direction.Axis.X) with BlockStateVariant(model = "block/" * identifier * "_horizontal", x = BlockStateVariantRotation.R90, y = BlockStateVariantRotation.R90),
                    )
                }
            }
            registerShapedRecipeGeneration(item) {
                pattern("#")
                pattern("#")
                define('#', AURA_RESISTANT_CERAMIC_SLAB.item)
            } on AURA_RESISTANT_CERAMIC_SLAB.item
            registerStonecutterRecipeGeneration(SMOOTH_AURA_RESISTANT_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(AURA_RESISTANT_CERAMIC.item, item)
        }
        val MIRANAGITE_BLOCK = !BlockMaterialCard(
            "miranagite_block", EnJa("Miranagite Block", "蒼天石ブロック"),
            PoemList(2).poem(EnJa("Passivation confines discontinuous space", "虚空に導かれし、神域との接合点。")),
            MapColor.LAPIS, 3.0F, 3.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.MIRANAGITE),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).beaconBase().tag(LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG).init {
            registerCompressionRecipeGeneration(MaterialCard.MIRANAGITE.item, { MaterialCard.MIRANAGITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val MIRANAGITE_TILES = !BlockMaterialCard(
            "miranagite_tiles", EnJa("Miranagite Tiles", "蒼天石タイル"),
            PoemList(2).poem(EnJa("Is time really an absolute entity?", "運命を退ける、蒼神の慈愛。")),
            MapColor.LAPIS, 3.0F, 3.0F,
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).tag(LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG).init {
            registerShapedRecipeGeneration(item, count = 2) {
                pattern("B#")
                pattern("#B")
                define('#', tagOf(Shape.GEM, Material.MIRANAGITE))
                define('B', Blocks.STONE_BRICKS)
            } on MaterialCard.MIRANAGITE.item from MaterialCard.MIRANAGITE.item
        }
        val MIRANAGITE_TILE_SLAB = !object : BlockMaterialCard(
            "miranagite_tile_slab", EnJa("Miranagite Tile Slab", "蒼天石タイルのハーフブロック"),
            PoemList(2).poem(EnJa("A Turing-complete crystal lattice", "開闢よりすべてが預言された世界。")),
            MapColor.LAPIS, 3.0F, 3.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.SLABS).tag(LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG).init {
            registerBlockFamily(MIRANAGITE_TILES.block, false) { it.slab(block()) }
            registerStonecutterRecipeGeneration(MIRANAGITE_TILES.item, item, 2)
        }
        val MIRANAGITE_TILE_STAIRS = !object : BlockMaterialCard(
            "miranagite_tile_stairs", EnJa("Miranagite Tile Stairs", "蒼天石タイルの階段"),
            PoemList(2).poem(EnJa("Negative-time-evolution region", "因果の遡上、楽園への道。")),
            MapColor.LAPIS, 3.0F, 3.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(MIRANAGITE_TILES.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.STAIRS).tag(LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG).init {
            registerBlockFamily(MIRANAGITE_TILES.block, false) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(MIRANAGITE_TILES.item, item)
        }
        val MIRANAGITE_TILE_WALL = !object : BlockMaterialCard(
            "miranagite_tile_wall", EnJa("Miranagite Tile Wall", "蒼天石タイルの塀"),
            PoemList(2).poem(EnJa("An unreachable domain", "二度と踏み入ることの許されぬ地。")),
            MapColor.LAPIS, 3.0F, 3.0F,
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().forceSolidOn()
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = WallBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.WALLS).tag(LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG).init {
            registerBlockFamily(MIRANAGITE_TILES.block, false) { it.wall(block()) }
            registerStonecutterRecipeGeneration(MIRANAGITE_TILES.item, item, category = RecipeCategory.DECORATIONS)
        }
        val CHAOS_STONE_BLOCK = !BlockMaterialCard(
            "chaos_stone_block", EnJa("Chaos Stone Block", "混沌の石ブロック"),
            PoemList(4).poem(EnJa("The eye of entropy.", "無秩序の目。")),
            MapColor.TERRACOTTA_ORANGE, 5.0F, 5.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.CHAOS_STONE),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.CHAOS_STONE.item, { MaterialCard.CHAOS_STONE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val NOISE_BLOCK = !BlockMaterialCard(
            "noise_block", EnJa("Noise Block", "ノイズブロック"),
            PoemList(5).poem(EnJa("No one can block that noise.", "誰もその雑音を止めることはできない。")),
            MapColor.COLOR_GRAY, 8.0F, 8.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.NOISE),
        ).needTool(ToolType.NOISE).soulStream().init {
            registerCompressionRecipeGeneration(MaterialCard.NOISE.item, { MaterialCard.NOISE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val MIRAGIDIAN_BLOCK = !BlockMaterialCard(
            "miragidian_block", EnJa("Miragidian Block", "ミラジディアンブロック"),
            PoemList(4).poem(EnJa("The wall feels like it's protecting us", "その身に宿る、黒曜石の魂。")),
            MapColor.TERRACOTTA_BLUE, 120.0F, 1200.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.MIRAGIDIAN),
        ).needTool(ToolType.PICKAXE, ToolLevel.DIAMOND).noBurn().soulStream().beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.MIRAGIDIAN.item, { MaterialCard.MIRAGIDIAN.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val MIRAGIDIAN_STEEL_TILES = !BlockMaterialCard(
            "miragidian_steel_tiles", EnJa("Miragidian Steel Block", "ミラジディアンスチールブロック"),
            PoemList(4).poem(EnJa("Oxide film on the surface prevents rust.", "鉄は貴重だった。大戦で多くを失ったのだ。")),
            MapColor.TERRACOTTA_BLUE, 120.0F, 1200.0F,
        ).sound(SoundType.METAL).needTool(ToolType.PICKAXE, ToolLevel.DIAMOND).noBurn().soulStream().init {
            registerShapedRecipeGeneration(item, count = 2) {
                pattern("MI")
                pattern("IM")
                define('M', tagOf(Shape.GEM, Material.MIRAGIDIAN))
                define('I', tagOf(Shape.INGOT, Material.IRON))
            } on MaterialCard.MIRAGIDIAN.item
        }
        val MIRAGIDIAN_LAMP = !object : BlockMaterialCard(
            "miragidian_lamp", EnJa("Miragidian Street Lamp", "ミラジディアンの街灯"),
            PoemList(4).poem(EnJa("I remember… my sister turned into a …", "覚えてるよ…まだ人間だった妹が殺された日")), // Obtains light erg from astral radiation.
            MapColor.TERRACOTTA_BLUE, 60.0F, 1200.0F,
            advancementCreator = {
                AdvancementCard(
                    identifier = identifier,
                    context = AdvancementCard.Sub { RetrospectiveCityBiomeCard.advancement!!.await() },
                    icon = { item().createItemStack() },
                    name = EnJa("Eye That Walked 30 Millennia", "3万年を歩んだ瞳"), // Light that Watched Collapse / 崩壊を見届けた光
                    description = EnJa("Find Miragidian Street Lamp in Retrospective City biome", "過去を見つめる都市バイオームでミラジディアンの街灯を見つける"),
                    criterion = AdvancementCard.hasItem(item),
                    type = AdvancementCardType.TOAST_AND_JEWELS,
                )
            },
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties()
                .lightLevel { if (it[MiragidianLampBlock.PART] == MiragidianLampBlock.Part.HEAD) 15 else 0 }

            override suspend fun createBlock(properties: BlockBehaviour.Properties) = MiragidianLampBlock(properties)

            context(_: ModContext)
            override fun initBlockStateGeneration() {
                block.registerVariantsBlockStateGeneration {
                    val normal = BlockStateVariant(model = "block/" * block().getIdentifier())
                    listOf(
                        propertiesOf(MiragidianLampBlock.PART with MiragidianLampBlock.Part.HEAD) with normal.with(model = "block/" * block().getIdentifier() * "_head"),
                        propertiesOf(MiragidianLampBlock.PART with MiragidianLampBlock.Part.POLE) with normal.with(model = "block/" * block().getIdentifier() * "_pole"),
                        propertiesOf(MiragidianLampBlock.PART with MiragidianLampBlock.Part.FOOT) with normal.with(model = "block/" * block().getIdentifier() * "_foot"),
                    )
                }
            }

            context(_: ModContext) override fun initModelGeneration() = Unit

            context(_: ModContext)
            override fun initLootTableGeneration() {
                block.registerLootTableGeneration { provider, _ ->
                    provider.createSinglePropConditionTable(block(), MiragidianLampBlock.PART, MiragidianLampBlock.Part.FOOT)
                }
            }
        }.sound(SoundType.METAL).needTool(ToolType.PICKAXE, ToolLevel.DIAMOND).noBurn().soulStream().init {
            item.registerGeneratedModelGeneration()
            registerShapedRecipeGeneration(item) {
                pattern("L")
                pattern("#")
                pattern("#")
                define('L', Items.LANTERN) // TODO 妖精研究所産のランプにする
                define('#', MIRAGIDIAN_STEEL_TILES.item().toIngredient())
            } on MIRAGIDIAN_STEEL_TILES.item
        }
        val LUMINITE_BLOCK = !object : BlockMaterialCard(
            "luminite_block", EnJa("Luminite Block", "ルミナイトブロック"),
            PoemList(4).poem(EnJa("Catalytic digestion of astral vortices", "光り輝く魂のエネルギー。")),
            MapColor.DIAMOND, 6.0F, 6.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.LUMINITE),
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().noOcclusion().lightLevel { 15 }.isRedstoneConductor { _, _, _ -> false }
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SemiOpaqueTransparentBlock(properties)
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.translucent().sound(SoundType.GLASS).needTool(ToolType.PICKAXE, ToolLevel.IRON).beaconBase().init {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.GLASS).needTool(ToolType.PICKAXE, ToolLevel.IRON).beaconBase().init {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            registerCompressionRecipeGeneration(MaterialCard.LUMINITE.item, { MaterialCard.LUMINITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val DRYWALL = !BlockMaterialCard(
            "drywall", EnJa("Drywall", "石膏ボード"),
            PoemList(1).poem(EnJa("Please use on the office ceiling, etc.", "オフィスの天井等にどうぞ。")),
            MapColor.SAND, 3.0F, 3.0F,
        ).tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE)
        val DRYWALL_SLAB = !object : BlockMaterialCard(
            "drywall_slab", EnJa("Drywall Slab", "石膏ボードのハーフブロック"),
            PoemList(1).poem(EnJa("The top half is sold separately.", "上半分は別売りです。")),
            MapColor.SAND, 3.0F, 3.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE).blockAndItemTag(BlockTags.SLABS).init {
            registerBlockFamily(DRYWALL.block, false) { it.slab(block()) }
            registerStonecutterRecipeGeneration(DRYWALL.item, item, 2)
        }
        val DRYWALL_STAIRS = !object : BlockMaterialCard(
            "drywall_stairs", EnJa("Drywall Stairs", "石膏ボードの階段"),
            PoemList(1).poem(EnJa("The ceiling is calling you home.", "天が迎えに来る。")),
            MapColor.SAND, 3.0F, 3.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(DRYWALL.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE).blockAndItemTag(BlockTags.STAIRS).init {
            registerBlockFamily(DRYWALL.block, false) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(DRYWALL.item, item)
        }
        val LOCAL_VACUUM_DECAY = !object : BlockMaterialCard(
            "local_vacuum_decay", EnJa("Local Vacuum Decay", "局所真空崩壊"),
            PoemList(99).poem(EnJa("Stable instability due to anti-entropy", "これが秩序の究極の形だというのか？")),
            MapColor.COLOR_BLACK, -1.0F, 3600000.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = LocalVacuumDecayBlock(properties)
            context(_: ModContext) override fun initModelGeneration() = block.registerModelGeneration { createLocalVacuumDecayModel(block()) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.cutout().sound(SoundType.SLIME_BLOCK).invincible().speed(0.5F)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.SLIME_BLOCK).invincible().speed(0.5F)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        val AURA_STONE = !BlockMaterialCard(
            "aura_stone", EnJa("Aura Stone", "霊氣石"),
            PoemList(3).poem(EnJa("It absorbs auras and seals them away", "呼吸する石。")),
            MapColor.DIAMOND, 5.0F, 6.0F,
        ).sound(SoundType.METAL).needTool(ToolType.PICKAXE, ToolLevel.IRON).init {
            registerSimpleMachineRecipeGeneration(
                AuraReflectorFurnaceRecipeCard,
                inputs = listOf(
                    { SimpleMachineRecipe.Input(MaterialCard.FAIRY_CRYSTAL.item().toIngredient(), 1) },
                    { SimpleMachineRecipe.Input(MaterialCard.XARPITE.item().toIngredient(), 4) },
                    { SimpleMachineRecipe.Input(MaterialCard.MIRANAGITE.item().toIngredient(), 4) },
                ),
                outputs = listOf({ item().createItemStack() }),
                duration = 20 * 60,
            ) on MaterialCard.FAIRY_CRYSTAL.item
        }
        val FAIRY_CRYSTAL_GLASS = !object : BlockMaterialCard(
            "fairy_crystal_glass", EnJa("Fairy Crystal Glass", "フェアリークリスタルガラス"),
            PoemList(2).poem(EnJa("It is displaying the scene behind it.", "家の外を映し出す鏡。")),
            MapColor.DIAMOND, 1.5F, 1.5F, ore = Ore(Shape.STORAGE_BLOCKS, Material.FAIRY_CRYSTAL),
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().instrument(NoteBlockInstrument.HAT).noOcclusion().isRedstoneConductor { _, _, _ -> false }.isSuffocating { _, _, _ -> false }.isViewBlocking { _, _, _ -> false }
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = FairyCrystalGlassBlock(properties)

            context(_: ModContext)
            override fun initBlockStateGeneration() {
                block.registerBlockStateGeneration {
                    fun createPart(direction: String, x: Int, y: Int) = jsonObject(
                        "when" to jsonObject(
                            direction to "false".jsonElement,
                        ),
                        "apply" to jsonObject(
                            "model" to "${"block/" * identifier * "_frame"}".jsonElement,
                            "x" to x.jsonElement,
                            "y" to y.jsonElement,
                        ),
                    )
                    jsonObject(
                        "multipart" to jsonArray(
                            createPart("north", 90, 0),
                            createPart("east", 90, 90),
                            createPart("south", -90, 0),
                            createPart("west", 90, -90),
                            createPart("up", 0, 0),
                            createPart("down", 180, 0),
                        ),
                    )
                }
            }

            context(_: ModContext) override fun initModelGeneration() = Unit
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.cutout().sound(SoundType.GLASS).needTool(ToolType.PICKAXE, ToolLevel.STONE).soulStream().beaconBase().noSpawn().tag(BlockTags.IMPERMEABLE).init {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.GLASS).needTool(ToolType.PICKAXE, ToolLevel.STONE).soulStream().beaconBase().noSpawn().tag(BlockTags.IMPERMEABLE).init {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            // インベントリ内のモデル
            registerModelGeneration({ "block/" * identifier }) { createFairyCrystalGlassBlockModel("block/" * identifier * "_frame") }
            // 枠パーツモデル
            registerModelGeneration({ "block/" * identifier * "_frame" }) { createFairyCrystalGlassFrameBlockModel("block/" * identifier * "_frame") }

            registerCompressionRecipeGeneration(MaterialCard.FAIRY_CRYSTAL.item, { MaterialCard.FAIRY_CRYSTAL.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val FAIRY_CERAMIC = !BlockMaterialCard(
            "fairy_ceramic", EnJa("Fairy Ceramic", "妖精のセラミック"),
            PoemList(1).poem(EnJa("Activation by natural excitation aura", "四角いスフィア。")),
            MapColor.COLOR_RED, 1.25F, 4.2F,
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).init {
            registerShapedRecipeGeneration(item, count = 2) {
                pattern("FT")
                pattern("TF")
                define('F', MaterialCard.FAIRY_SCALES.item)
                define('T', Blocks.TERRACOTTA)
            } on MaterialCard.FAIRY_SCALES.item
        }
        val FAIRY_CERAMIC_BRICKS = !BlockMaterialCard(
            "fairy_ceramic_bricks", EnJa("Fairy Ceramic Bricks", "妖精のセラミックレンガ"),
            PoemList(1).poem(EnJa("Suitable for walls of furnaces, etc.", "練り込められた≪堅牢≫のエルグ。")),
            MapColor.COLOR_RED, 2.0F, 6.0F,
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).init {
            registerShapedRecipeGeneration(item, count = 4) {
                pattern("##")
                pattern("##")
                define('#', FAIRY_CERAMIC.item)
            } on FAIRY_CERAMIC.item
            registerShapedRecipeGeneration(item, count = 2) {
                pattern("FB")
                pattern("BF")
                define('F', MaterialCard.FAIRY_SCALES.item)
                define('B', Blocks.BRICKS)
            } on MaterialCard.FAIRY_SCALES.item from { Items.BRICKS }
            registerStonecutterRecipeGeneration(FAIRY_CERAMIC.item, item)
        }
        val FAIRY_CERAMIC_BRICKS_SLAB = !object : BlockMaterialCard(
            "fairy_ceramic_bricks_slab", EnJa("Fairy Ceramic Brick Slab", "妖精のセラミックレンガのハーフブロック"),
            PoemList(1).poem(EnJa("Suitable for slopes.", "石切台への敗北。")),
            MapColor.COLOR_RED, 2.0F, 6.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.SLABS).init {
            registerBlockFamily(FAIRY_CERAMIC_BRICKS.block, false) { it.slab(block()) }
            registerStonecutterRecipeGeneration(FAIRY_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(FAIRY_CERAMIC_BRICKS.item, item, 2)
        }
        val FAIRY_CERAMIC_BRICKS_STAIRS = !object : BlockMaterialCard(
            "fairy_ceramic_bricks_stairs", EnJa("Fairy Ceramic Brick Stairs", "妖精のセラミックレンガの階段"),
            PoemList(1).poem(EnJa("Reached that fairy!!", "その手、届かせたくて。")),
            MapColor.COLOR_RED, 2.0F, 6.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(FAIRY_CERAMIC_BRICKS.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.STAIRS).init {
            registerBlockFamily(FAIRY_CERAMIC_BRICKS.block, false) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(FAIRY_CERAMIC.item, item)
            registerStonecutterRecipeGeneration(FAIRY_CERAMIC_BRICKS.item, item)
        }
        val EGG_BLOCK: BlockMaterialCard = !object : BlockMaterialCard(
            "egg_block", EnJa("Egg Block", "卵ブロック"),
            PoemList(null),
            MapColor.SAND, 0.5F, 0.5F,
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().noOcclusion().pushReaction(PushReaction.DESTROY)
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = EggBlock(properties)

            context(_: ModContext)
            override fun initModelGeneration() {
                block.registerModelGeneration {
                    ModelData(
                        parent = identifierOf("minecraft", "block/dragon_egg"),
                        ambientOcclusion = false,
                        textures = ModelTexturesData(
                            "all" to ("block/" * block().getIdentifier()).string,
                            "particle" to ("block/" * block().getIdentifier()).string,
                        ),
                    )
                }
            }

            context(_: ModContext)
            override fun initLootTableGeneration() {
                block.registerLootTableGeneration { it, _ ->
                    it.createSilkTouchOnlyTable(block())
                }
            }
        }.sound(SoundType.DECORATED_POT_CRACKED).init {
            registerShapedRecipeGeneration(item) {
                pattern("##")
                pattern("##")
                define('#', Items.EGG)
            } on { Items.EGG }
            registerShapelessRecipeGeneration({ Items.EGG }, count = 4) {
                requires(item())
            } on item modId MirageFairy2024.MOD_ID from item
        }

        private fun createKohakuto(
            path: String,
            name: EnJa,
            poemList: PoemList,
            mapColor: MapColor,
            input: () -> Item,
            lower: () -> Item,
        ): BlockMaterialCard {
            return !object : BlockMaterialCard(
                path, name,
                poemList,
                mapColor, 0.6F, 0.6F,
            ) {
                override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().noOcclusion().isRedstoneConductor { _, _, _ -> false }.isSuffocating { _, _, _ -> false }.isViewBlocking { _, _, _ -> false }.pushReaction(PushReaction.PUSH_ONLY)
                override suspend fun createBlock(properties: BlockBehaviour.Properties) = SemiOpaqueTransparentBlock(properties)
            // MIGRATION2612_0 ----- DELETE START ----- //
            }.translucent().sound(SoundType.TUFF).init {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            }.sound(SoundType.TUFF).init {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                registerCompressionRecipeGeneration(lower, { lower().toIngredient() }, item, { item().toIngredient() })
                registerSimpleMachineRecipeGeneration(
                    AthanorRecipeCard,
                    inputs = listOf(
                        { SimpleMachineRecipe.Input(input().toIngredient(), 36) },
                        { SimpleMachineRecipe.Input(Items.DRIED_KELP_BLOCK.toIngredient(), 1) },
                    ),
                    outputs = listOf({ item().createItemStack() }),
                    duration = 20 * 60,
                ) on input
            }
        }

        val KOHAKUTO_BLOCK = createKohakuto(
            "kohakuto_block", EnJa("Kohakuto Block", "琥珀糖ブロック"),
            PoemList(null),
            MapColor.COLOR_YELLOW, { Items.SUGAR }, MaterialCard.KOHAKUTO.item,
        )
        val PLASTIC_TREE_SAP_KOHAKUTO_BLOCK = createKohakuto(
            "plastic_tree_sap_kohakuto_block", EnJa("Plastic Tree Sap Kohakuto Block", "プラノキの樹液の琥珀糖ブロック"),
            PoemList(1).poem("Ideal environment for etherobacteria.", "知性を育む寒天培地。"),
            MapColor.COLOR_ORANGE, MaterialCard.PLASTIC_TREE_SAP.item, MaterialCard.PLASTIC_TREE_SAP_KOHAKUTO.item,
        )
        val HAIMEVISKA_SAP_KOHAKUTO_BLOCK = createKohakuto(
            "haimeviska_sap_kohakuto_block", EnJa("Haimeviska Sap Kohakuto Block", "ハイメヴィスカの樹液の琥珀糖ブロック"),
            PoemList(1).poem("It may have once been part of a brain.", "誰も知らない記憶のコラージュ。"),
            MapColor.COLOR_LIGHT_BLUE, MaterialCard.HAIMEVISKA_SAP.item, MaterialCard.HAIMEVISKA_SAP_KOHAKUTO.item,
        )
        val BLACK_TREACLE_KOHAKUTO_BLOCK = createKohakuto(
            "black_treacle_kohakuto_block", EnJa("Black Treacle Kohakuto Block", "黒蜜の琥珀糖ブロック"),
            PoemList(null),
            MapColor.COLOR_BROWN, MaterialCard.BLACK_TREACLE.item, MaterialCard.BLACK_TREACLE_KOHAKUTO.item,
        )
        val MERRRRIA_DROP_KOHAKUTO_BLOCK = createKohakuto(
            "merrrria_drop_kohakuto_block", EnJa("Merrrria Drop Kohakuto Block", "月のしずくの琥珀糖ブロック"),
            PoemList(3).poem("Moonlight, moon scent and moon taste.", "砂糖の硬さ、砕ける音、誰かの思い。"),
            MapColor.COLOR_LIGHT_BLUE, MaterialCard.MERRRRIA_DROP.item, MaterialCard.MERRRRIA_DROP_KOHAKUTO.item,
        )
        val PHANTOM_DROP_KOHAKUTO_BLOCK = createKohakuto(
            "phantom_drop_kohakuto_block", EnJa("Phantom Drop Kohakuto Block", "幻想の雫の琥珀糖ブロック"),
            PoemList(4).poem("Dispose of useless parallel universes.", "運命に干渉するための奇跡。"),
            MapColor.COLOR_PURPLE, MaterialCard.PHANTOM_DROP.item, MaterialCard.PHANTOM_DROP_KOHAKUTO.item,
        )

        private fun createSap(
            path: String,
            name: EnJa,
            poemList: PoemList,
            mapColor: MapColor,
            lower: () -> Item,
        ): BlockMaterialCard {
            return !object : BlockMaterialCard(
                path, name,
                poemList,
                mapColor, 0.0F, 0.0F,
            ) {
                override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties().noOcclusion()
                override suspend fun createBlock(properties: BlockBehaviour.Properties) = HoneyBlock(properties)

                context(_: ModContext)
                override fun initModelGeneration() {
                    block.registerModelGeneration {
                        // バニラのハチミツブロックのモデルは、外枠の立方体と1ピクセル内側の立方体の2重構造で、中身が沈んで見えるのだ～🌱
                        ModelData(
                            parent = identifierOf("block/honey_block"),
                            textures = ModelTexturesData(
                                "down" to ("block/" * block().getIdentifier()).string,
                                "up" to ("block/" * block().getIdentifier()).string,
                                "side" to ("block/" * block().getIdentifier()).string,
                                "particle" to ("block/" * block().getIdentifier()).string,
                            ),
                        )
                    }
                }
            // MIGRATION2612_0 ----- DELETE START ----- //
            }.translucent().sound(SoundType.HONEY_BLOCK).speed(0.4F).jump(0.5F).tag(BlockTags.SNOW_LAYER_CAN_SURVIVE_ON).init {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            }.sound(SoundType.HONEY_BLOCK).speed(0.4F).jump(0.5F).tag(BlockTags.SUPPORT_OVERRIDE_SNOW_LAYER).init {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                registerCompressionRecipeGeneration(lower, { lower().toIngredient() }, item, { item().toIngredient() })
            }
        }

        val PLASTIC_TREE_SAP_BLOCK = createSap(
            "plastic_tree_sap_block", EnJa("Plastic Tree Sap Block", "プラノキの樹液ブロック"),
            PoemList(1).poem(EnJa("Cytorrhysis by osmotic pressure.", "秘境の衛生トーテム。")),
            MapColor.COLOR_ORANGE, MaterialCard.PLASTIC_TREE_SAP.item,
        )
        val HAIMEVISKA_SAP_BLOCK = createSap(
            "haimeviska_sap_block", EnJa("Haimeviska Sap Block", "ハイメヴィスカの樹液ブロック"),
            PoemList(1).poem(EnJa("Thermal agitation of sediments.", "見果てぬ走馬灯のメランジュ。")),
            MapColor.COLOR_LIGHT_BLUE, MaterialCard.HAIMEVISKA_SAP.item,
        )

        val RESIN_CEMENT = !BlockMaterialCard(
            "resin_cement", EnJa("Resin Cement", "石化した樹脂"),
            PoemList(1).poem(EnJa("Antimicrobial terpenes prevent decay.", "電気の由来を語る土。")),
            MapColor.COLOR_ORANGE, 0.8F, 0.8F,
        ).sound(SoundType.TUFF).needTool(ToolType.PICKAXE, ToolLevel.STONE).init {
            // 分解レシピ
            registerSimpleMachineRecipeGeneration(
                AthanorRecipeCard,
                inputs = listOf({ SimpleMachineRecipe.Input(item().toIngredient(), 16) }),
                outputs = listOf(
                    { Items.DIRT.createItemStack(4) },
                    { MaterialCard.PLASTIC_TREE_SAP.item().createItemStack(8) },
                    { MaterialCard.RETINITE.item().createItemStack(3) },
                    { MaterialCard.COPAL.item().createItemStack(1) },
                ),
                duration = 20 * 60,
            ) on item modId MirageFairy2024.MOD_ID from item
        }
        val RESIN_CEMENT_BRICKS = !BlockMaterialCard(
            "resin_cement_bricks", EnJa("Resin Cement Bricks", "石化した樹脂レンガ"),
            PoemList(1).poem(EnJa("The only nutrient for etherobacteria.", "知性の根源。")),
            MapColor.COLOR_ORANGE, 1.0F, 1.0F,
        ).sound(SoundType.TUFF_BRICKS).needTool(ToolType.PICKAXE, ToolLevel.STONE).init {
            registerShapedRecipeGeneration(item, count = 4) {
                pattern("##")
                pattern("##")
                define('#', RESIN_CEMENT.item)
            } on RESIN_CEMENT.item
            registerStonecutterRecipeGeneration(RESIN_CEMENT.item, item)
        }
        val RESIN_CEMENT_BRICKS_SLAB: BlockMaterialCard = !object : BlockMaterialCard(
            "resin_cement_bricks_slab", EnJa("Resin Cement Brick Slab", "石化した樹脂レンガのハーフブロック"),
            PoemList(1).poem(EnJa("Inseparable mixtures of botanicals.", "木の蜜は地に触れ、そして永遠に囚われる。")),
            MapColor.COLOR_ORANGE, 1.0F, 1.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = SlabBlock(properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
            context(_: ModContext) override fun initLootTableGeneration() = block.registerLootTableGeneration { it, _ -> it.createSlabItemTable(block()) }
        }.sound(SoundType.TUFF_BRICKS).needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.SLABS).init {
            registerBlockFamily(RESIN_CEMENT_BRICKS.block, false) { it.slab(block()) }
            registerStonecutterRecipeGeneration(RESIN_CEMENT.item, item)
            registerStonecutterRecipeGeneration(RESIN_CEMENT_BRICKS.item, item, 2)
        }
        val RESIN_CEMENT_BRICKS_STAIRS: BlockMaterialCard = !object : BlockMaterialCard(
            "resin_cement_bricks_stairs", EnJa("Resin Cement Brick Stairs", "石化した樹脂レンガの階段"),
            PoemList(1).poem(EnJa("Spontaneous intellect formation process.", "自然が創り上げる、ウィスプの心髄。")),
            MapColor.COLOR_ORANGE, 1.0F, 1.0F,
        ) {
            override suspend fun createBlock(properties: BlockBehaviour.Properties) = StairBlock(RESIN_CEMENT_BRICKS.block.await().defaultBlockState(), properties)
            context(_: ModContext) override fun initBlockStateGeneration() = Unit
            context(_: ModContext) override fun initModelGeneration() = Unit
        }.sound(SoundType.TUFF_BRICKS).needTool(ToolType.PICKAXE, ToolLevel.STONE).blockAndItemTag(BlockTags.STAIRS).init {
            registerBlockFamily(RESIN_CEMENT_BRICKS.block, false) { it.stairs(block()) }
            registerStonecutterRecipeGeneration(RESIN_CEMENT.item, item)
            registerStonecutterRecipeGeneration(RESIN_CEMENT_BRICKS.item, item)
        }
        val RETINITE_BLOCK = !BlockMaterialCard(
            "retinite_block", EnJa("Retinite Block", "レチナイトブロック"),
            PoemList(null),
            MapColor.TERRACOTTA_YELLOW, 5.0F, 6.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.RETINITE),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).init {
            registerCompressionRecipeGeneration(MaterialCard.RETINITE.item, { MaterialCard.RETINITE.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val COPAL_BLOCK = !BlockMaterialCard(
            "copal_block", EnJa("Copal Block", "コーパルブロック"),
            PoemList(null),
            MapColor.GOLD, 3.0F, 3.0F, ore = Ore(Shape.STORAGE_BLOCKS, Material.COPAL),
        ).needTool(ToolType.PICKAXE, ToolLevel.STONE).beaconBase().init {
            registerCompressionRecipeGeneration(MaterialCard.COPAL.item, { MaterialCard.COPAL.ore!!.ingredient(it) }, item, { ore!!.ingredient(it) })
        }
        val MIRAMERA: BlockMaterialCard = !object : BlockMaterialCard(
            "miramera", EnJa("Miramera", "ミラメラ"),
            PoemList(1).poem(EnJa("Exaptation of metabolic photon waste.", "ここー…あかるいのー…さわやかなのー……")),
            MapColor.COLOR_PURPLE, 0.0F, 0.0F,
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties()
                .replaceable()
                // MIGRATION2612_0 ----- DELETE START ----- //
                .noCollission()
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                .noCollision()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY)
                .lightLevel { 10 }
                .emissiveRendering { _, _, _ -> true }

            override suspend fun createBlock(properties: BlockBehaviour.Properties) = MirameraBlock(properties)

            context(_: ModContext)
            override fun initModelGeneration() {
                block.registerCrossBlockModelGeneration()
            }

            context(_: ModContext)
            override fun initLootTableGeneration() {
                block.registerLootTableGeneration { it, registries ->
                    // 草のドロップの形のまま、落ちるものだけを妖精の鱗粉へ差し替えたものなのだ～🌱
                    it.createShearsDispatchTable(block(), ItemLootPoolEntry(MaterialCard.FAIRY_SCALES.item()) {
                        `when`(LootItemRandomChanceCondition.randomChance(0.125F))
                        apply(ApplyBonusCount.addUniformBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE], 2))
                        apply(ApplyExplosionDecay.explosionDecay())
                    })
                }
            }
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.cutout().sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            item.registerBlockGeneratedModelGeneration(block)
            block.registerFlammable(60, 100)
            registerShapelessRecipeGeneration(MaterialCard.FAIRY_SCALES.item) {
                repeat(4) {
                    requires(item())
                }
            } on item from item
            item.registerComposterInput(0.3F)
        }
        val DAYFLOWER: BlockMaterialCard = !object : BlockMaterialCard(
            "dayflower", EnJa("Dayflower", "ツユクサ"),
            PoemList(null),
            MapColor.PLANT, 0.0F, 0.0F,
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties()
                .replaceable()
                // MIGRATION2612_0 ----- DELETE START ----- //
                .noCollission()
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                .noCollision()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY)

            override suspend fun createBlock(properties: BlockBehaviour.Properties) = DayflowerBlock(properties)

            context(_: ModContext)
            override fun initModelGeneration() {
                block.registerCrossBlockModelGeneration()
            }

            context(_: ModContext)
            override fun initLootTableGeneration() {
                block.registerLootTableGeneration { it, _ ->
                    it.createGrassDrops(block())
                }
            }
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.cutout().sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            item.registerBlockGeneratedModelGeneration(block)
            block.registerFlammable(60, 100)
            item.registerComposterInput(0.3F)
        }
        val NECTARFLOWER: BlockMaterialCard = !object : BlockMaterialCard(
            "nectarflower", EnJa("Nectarflower", "ミツクサ"),
            PoemList(1).poem(EnJa("Hydrophilic syrup for toxin resistance.", "捕食耐性のための親霊性糖衣。")),
            MapColor.PLANT, 0.0F, 0.0F,
        ) {
            override fun createBlockProperties(): BlockBehaviour.Properties = super.createBlockProperties()
                .replaceable()
                // MIGRATION2612_0 ----- DELETE START ----- //
                .noCollission()
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                .noCollision()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY)

            override suspend fun createBlock(properties: BlockBehaviour.Properties) = NectarflowerBlock(properties)

            context(_: ModContext)
            override fun initModelGeneration() {
                block.registerCrossBlockModelGeneration()
            }

            context(_: ModContext)
            override fun initLootTableGeneration() {
                block.registerLootTableGeneration { it, registries ->
                    // 草のドロップの形のまま、落ちるものだけをプラノキの樹液へ差し替えたものなのだ～🌱
                    it.createShearsDispatchTable(block(), ItemLootPoolEntry(MaterialCard.PLASTIC_TREE_SAP.item()) {
                        `when`(LootItemRandomChanceCondition.randomChance(0.125F))
                        apply(ApplyBonusCount.addUniformBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE], 2))
                        apply(ApplyExplosionDecay.explosionDecay())
                    })
                }
            }
        // MIGRATION2612_0 ----- DELETE START ----- //
        }.cutout().sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }.sound(SoundType.GRASS).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES).init {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            item.registerBlockGeneratedModelGeneration(block)
            block.registerFlammable(60, 100)
            registerShapelessRecipeGeneration(MaterialCard.PLASTIC_TREE_SAP.item) {
                repeat(4) {
                    requires(item())
                }
            } on item from item
        }
    }

    val identifier = MirageFairy2024.identifier(path)

    open fun createBlockProperties(): BlockBehaviour.Properties = BlockBehaviour.Properties.of()
        .mapColor(mapColor)
        .strength(hardness, resistance)

    val blockPropertiesConverters = mutableListOf<(BlockBehaviour.Properties) -> BlockBehaviour.Properties>()

    open suspend fun createBlock(properties: BlockBehaviour.Properties) = Block(properties)

    val block = Registration(BuiltInRegistries.BLOCK, identifier) {
        val properties = blockPropertiesConverters.fold(createBlockProperties()) { properties, converter -> converter(properties) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        createBlock(properties)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        createBlock(properties.withId(identifier))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    val itemPropertiesConverters = mutableListOf<(Item.Properties) -> Item.Properties>()

    val item = Registration(BuiltInRegistries.ITEM, identifier) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val properties = itemPropertiesConverters.fold(Item.Properties()) { properties, converter -> converter(properties) }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val properties = itemPropertiesConverters.fold(blockItemPropertiesOf(identifier)) { properties, converter -> converter(properties) }
        // MIGRATION2612_0 +++++ ADD END +++++ */
        BlockItem(block.await(), properties)
    }

    val advancement = advancementCreator?.invoke(this)

    val initializers = mutableListOf<(ModContext) -> Unit>()

    context(modContext: ModContext)
    open fun init() {

        block.register()
        item.register()

        item.registerItemGroup(mirageFairy2024ItemGroupCard)

        initBlockStateGeneration()
        initModelGeneration()

        block.enJa(name)
        item.registerPoem(poemList)
        item.registerPoemGeneration(poemList)

        initLootTableGeneration()

        if (ore != null) {
            ore.blockTag.registerBlockAndItemTagGeneration(block, item)
            ore.shape.blockTag.registerBlockAndItemTagGeneration(ore.blockTag)
        }

        if (tags != null) {
            tags.forEach {
                it.generator.registerChild(block)
            }
        }

        advancement?.init()

        initializers.forEach {
            it(modContext)
        }

    }

    context(_: ModContext)
    open fun initBlockStateGeneration() {
        block.registerSingletonBlockStateGeneration()
    }

    context(_: ModContext)
    open fun initModelGeneration() {
        block.registerModelGeneration {
            ModelData(
                parent = identifierOf("minecraft", "block/cube_all"),
                textures = ModelTexturesData("all" to ("block/" * block().getIdentifier()).string),
            )
        }
    }

    context(_: ModContext)
    open fun initLootTableGeneration() {
        block.registerDefaultLootTableGeneration()
    }
}

context(_: ModContext)
fun initBlockMaterialsModule() {

    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("miragidian_lamp")) { MiragidianLampBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("local_vacuum_decay")) { LocalVacuumDecayBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("semi_opaque_transparent_block")) { SemiOpaqueTransparentBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("fairy_crystal_glass")) { FairyCrystalGlassBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("mirage_leaves_block")) { MirageLeavesBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("egg_block")) { EggBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("miramera")) { MirameraBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("dayflower")) { DayflowerBlock.CODEC }.register()
    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("nectarflower")) { NectarflowerBlock.CODEC }.register()

    LOCAL_VACUUM_DECAY_RESISTANT_BLOCK_TAG.enJa(EnJa("Local Vacuum Decay Resistant", "局所真空崩壊耐性"))

    AURA_RESISTANT_CERAMICS_TAG.enJa(EnJa("Protective Aura-Resistant Ceramics", "守護の耐霊石"))
    AURA_RESISTANT_CERAMIC_SLABS_TAG.enJa(EnJa("Protective Aura-Resistant Ceramic Slabs", "守護の耐霊石のハーフブロック"))
    AURA_RESISTANT_CERAMIC_STAIRS_TAG.enJa(EnJa("Protective Aura-Resistant Ceramic Stairs", "守護の耐霊石の階段"))

    BlockMaterialCard.entries.forEach { card ->
        card.init()
    }

    // 耐霊石の分解レシピ
    registerSimpleMachineRecipeGeneration(
        AthanorRecipeCard,
        inputs = listOf({ items -> SimpleMachineRecipe.Input(AURA_RESISTANT_CERAMICS_TAG.toIngredient(items), 4) }),
        outputs = listOf(
            { Items.SANDSTONE.createItemStack(4) },
            { MaterialCard.XARPITE.item().createItemStack(1) },
        ),
        duration = 20 * 60,
    ) on AURA_RESISTANT_CERAMICS_TAG modId MirageFairy2024.MOD_ID from AURA_RESISTANT_CERAMICS_TAG
    registerSimpleMachineRecipeGeneration(
        AthanorRecipeCard,
        inputs = listOf({ items -> SimpleMachineRecipe.Input(AURA_RESISTANT_CERAMIC_SLABS_TAG.toIngredient(items), 8) }),
        outputs = listOf(
            { Items.SANDSTONE_SLAB.createItemStack(8) },
            { MaterialCard.XARPITE.item().createItemStack(1) },
        ),
        duration = 20 * 60,
    ) on AURA_RESISTANT_CERAMIC_SLABS_TAG modId MirageFairy2024.MOD_ID from AURA_RESISTANT_CERAMIC_SLABS_TAG
    registerSimpleMachineRecipeGeneration(
        AthanorRecipeCard,
        inputs = listOf({ items -> SimpleMachineRecipe.Input(AURA_RESISTANT_CERAMIC_STAIRS_TAG.toIngredient(items), 16) }),
        outputs = listOf(
            { Items.SANDSTONE_STAIRS.createItemStack(16) },
            { MaterialCard.XARPITE.item().createItemStack(3) },
        ),
        duration = 20 * 60,
    ) on AURA_RESISTANT_CERAMIC_STAIRS_TAG modId MirageFairy2024.MOD_ID from AURA_RESISTANT_CERAMIC_STAIRS_TAG

}


private fun <T : BlockMaterialCard> T.blockProperty(converter: (BlockBehaviour.Properties) -> BlockBehaviour.Properties) = this.also { it.blockPropertiesConverters += converter }
private fun <T : BlockMaterialCard> T.itemProperty(converter: (Item.Properties) -> Item.Properties) = this.also { it.itemPropertiesConverters += converter }

private fun <T : BlockMaterialCard> T.noDrop() = this.blockProperty { it.noLootTable() }
private fun <T : BlockMaterialCard> T.noSpawn() = this.blockProperty { it.isValidSpawn { _, _, _, _ -> false } }
private fun <T : BlockMaterialCard> T.speed(speedFactor: Float) = this.blockProperty { it.speedFactor(speedFactor) }
private fun <T : BlockMaterialCard> T.jump(jumpFactor: Float) = this.blockProperty { it.jumpFactor(jumpFactor) }
private fun <T : BlockMaterialCard> T.sound(blockSoundGroup: SoundType) = this.blockProperty { it.sound(blockSoundGroup) }

private fun <T : BlockMaterialCard> T.noBurn() = this.itemProperty { it.fireResistant() }

private fun <T : BlockMaterialCard> T.init(initializer: context(ModContext) T.() -> Unit) = this.also {
    this.initializers += { modContext ->
        initializer(modContext, this)
    }
}

// MIGRATION2612_0 ----- DELETE START ----- //
private fun <T : BlockMaterialCard> T.cutout() = this.init {
    block.registerCutoutRenderLayer()
}

private fun <T : BlockMaterialCard> T.translucent() = this.init {
    block.registerTranslucentRenderLayer()
}

// MIGRATION2612_0 ----- DELETE END ----- //
@JvmName("blockTag")
private fun <T : BlockMaterialCard> T.tag(vararg tags: TagKey<Block>) = this.init {
    tags.forEach {
        it.generator.registerChild(block)
    }
}

@JvmName("itemTag")
private fun <T : BlockMaterialCard> T.tag(vararg tags: TagKey<Item>) = this.init {
    tags.forEach {
        it.generator.registerChild(item)
    }
}

private fun <T : BlockMaterialCard> T.blockAndItemTag(vararg tags: TagKey<Block>) = this.init {
    tags.forEach {
        it.registerBlockAndItemTagGeneration(block, item)
    }
}

enum class ToolType(val tag: TagKey<Block>) {
    AXE(BlockTags.MINEABLE_WITH_AXE),
    HOE(BlockTags.MINEABLE_WITH_HOE),
    PICKAXE(BlockTags.MINEABLE_WITH_PICKAXE),
    SHOVEL(BlockTags.MINEABLE_WITH_SHOVEL),
    NOISE(MINEABLE_WITH_NOISE_BLOCK_TAG),
}

enum class ToolLevel(val tag: TagKey<Block>) {
    DIAMOND(BlockTags.NEEDS_DIAMOND_TOOL),
    IRON(BlockTags.NEEDS_IRON_TOOL),
    STONE(BlockTags.NEEDS_STONE_TOOL),
}

private fun <T : BlockMaterialCard> T.needTool(type: ToolType) = this.blockProperty { it.requiresCorrectToolForDrops() }.tag(type.tag)
private fun <T : BlockMaterialCard> T.needTool(type: ToolType, level: ToolLevel) = this.blockProperty { it.requiresCorrectToolForDrops() }.tag(type.tag, level.tag)

private fun <T : BlockMaterialCard> T.beaconBase() = this.tag(BlockTags.BEACON_BASE_BLOCKS)

private fun <T : BlockMaterialCard> T.soulStream() = this.tag(SOUL_STREAM_CONTAINABLE_TAG)

private fun <T : BlockMaterialCard> T.invincible() = this
    .noDrop()
    .noSpawn()
    .tag(
        BlockTags.DRAGON_IMMUNE,
        BlockTags.WITHER_IMMUNE,
        BlockTags.FEATURES_CANNOT_REPLACE,
        BlockTags.GEODE_INVALID_BLOCKS,
        BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS,
    )
