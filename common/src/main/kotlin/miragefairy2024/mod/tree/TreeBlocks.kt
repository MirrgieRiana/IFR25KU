package miragefairy2024.mod.tree

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.PoemList
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.description
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.poem
import miragefairy2024.mod.registerPoem
import miragefairy2024.mod.registerPoemGeneration
import miragefairy2024.mod.tree.contents.blockcards.TreeBricksBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeChargeableLeavesBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeDoorBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeDrippingLogBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeHollowLogBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeIncisableLogBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeIncisedLogBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeLeavesBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksButtonBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksFenceBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksFenceGateBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksPressurePlateBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksSlabBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreePlanksStairsBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeSaplingBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeStrippedLogBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeStrippedWoodBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeTrapdoorBlockCard
import miragefairy2024.mod.tree.contents.blockcards.TreeWoodBlockCard
import miragefairy2024.mod.tree.contents.haimeviska.DrippingHaimeviskaLogBlock
import miragefairy2024.mod.tree.contents.haimeviska.HAIMEVISKA_CARD
import miragefairy2024.mod.tree.contents.haimeviska.HaimeviskaLeavesBlock
import miragefairy2024.mod.tree.contents.haimeviska.HaimeviskaLogBlock
import miragefairy2024.mod.tree.contents.haimeviska.HollowHaimeviskaLogBlock
import miragefairy2024.mod.tree.contents.haimeviska.IncisedHaimeviskaLogBlock
import miragefairy2024.mod.tree.contents.plastictree.DrippingPlasticTreeLogBlock
import miragefairy2024.mod.tree.contents.plastictree.IncisedPlasticTreeLogBlock
import miragefairy2024.mod.tree.contents.plastictree.PLASTIC_TREE_CARD
import miragefairy2024.mod.tree.contents.plastictree.PlasticTreeLeavesBlock
import miragefairy2024.mod.tree.contents.plastictree.PlasticTreeLogBlock
import miragefairy2024.mod.tree.contents.plastictreefamily.PlasticTreeFamilySaplingBlock
import miragefairy2024.util.EnJa
import miragefairy2024.util.Registration
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.blockItemPropertiesOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.enJa
import miragefairy2024.util.generator
import miragefairy2024.util.register
import miragefairy2024.util.registerBlockAndItemTagGeneration
import miragefairy2024.util.registerChild
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.string
import miragefairy2024.util.toBlockTag
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.withId
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ButtonBlock
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.FenceBlock
import net.minecraft.world.level.block.FenceGateBlock
import net.minecraft.world.level.block.PressurePlateBlock
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.TrapDoorBlock
import net.minecraft.world.level.block.grower.TreeGrower
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.material.MapColor
import java.util.Optional

interface TreeCard {
    fun getWoodMapColor(): MapColor
    fun getPlankMapColor(): MapColor
    fun getBlockTag(): TagKey<Block>
    fun getBlockSetType(): BlockSetType
    fun getWoodType(): WoodType
    fun getTreeGrowerName(): Identifier
    fun getGiantTree(): ResourceKey<ConfiguredFeature<*, *>>
    fun getSmallTree(): ResourceKey<ConfiguredFeature<*, *>>
}

private fun TreeCard.createTreeGrower() = TreeGrower(this.getTreeGrowerName().string, Optional.of(this.getGiantTree()), Optional.of(this.getSmallTree()), Optional.empty())

class TreeBlockConfiguration(
    val tree: TreeCard,
    val path: String,
    val name: EnJa,
    val poemList: PoemList,
) {
    val blockCreatorConverters = mutableListOf<(suspend (BlockBehaviour.Properties) -> Block) -> suspend (BlockBehaviour.Properties) -> Block>()
    val blockTags = mutableListOf<TagKey<Block>>()
    val itemTags = mutableListOf<TagKey<Item>>()
    val blockAndItemTags = mutableListOf<TagKey<Block>>()
}

@JvmName("blockTag")
fun TreeBlockConfiguration.tag(tag: TagKey<Block>) = this.also { it.blockTags += tag }

@JvmName("itemTag")
fun TreeBlockConfiguration.tag(tag: TagKey<Item>) = this.also { it.itemTags += tag }

fun TreeBlockConfiguration.blockAndItemTag(tag: TagKey<Block>) = this.also { it.blockAndItemTags += tag }

fun TreeBlockConfiguration.block(blockCreatorConverter: (suspend (BlockBehaviour.Properties) -> Block) -> suspend (BlockBehaviour.Properties) -> Block) = this.also { it.blockCreatorConverters += blockCreatorConverter }

private fun TreeBlockConfiguration.leavesBase() = this.blockAndItemTag(BlockTags.LEAVES).tag(BlockTags.MINEABLE_WITH_HOE)
private fun TreeBlockConfiguration.logBase() = this.blockAndItemTag(this.tree.getBlockTag()).tag(BlockTags.OVERWORLD_NATURAL_LOGS)
private fun TreeBlockConfiguration.woodBase() = this.blockAndItemTag(this.tree.getBlockTag())

private fun TreeBlockConfiguration.leaves(sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) = this.leavesBase().let { TreeLeavesBlockCard(it, sapling, extraDrop) }
private fun TreeBlockConfiguration.chargeableLeaves(sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) = this.leavesBase().let { TreeChargeableLeavesBlockCard(it, sapling, extraDrop) }
private fun TreeBlockConfiguration.log() = this.logBase().let { TreeIncisableLogBlockCard(it) }
private fun TreeBlockConfiguration.wood(log: () -> TreeBlockCard) = this.woodBase().block { { RotatedPillarBlock(it) } }.let { TreeWoodBlockCard(it, log) }
private fun TreeBlockConfiguration.strippedLog(log: () -> TreeBlockCard) = this.woodBase().blockAndItemTag(Identifier.fromNamespaceAndPath("c", "stripped_logs").toBlockTag()).block { { RotatedPillarBlock(it) } }.let { TreeStrippedLogBlockCard(it, log) }
private fun TreeBlockConfiguration.strippedWood(strippedLog: () -> TreeBlockCard, wood: () -> TreeBlockCard) = this.woodBase().blockAndItemTag(Identifier.fromNamespaceAndPath("c", "stripped_woods").toBlockTag()).block { { RotatedPillarBlock(it) } }.let { TreeStrippedWoodBlockCard(it, strippedLog, wood) }
private fun TreeBlockConfiguration.incisedLog(log: () -> TreeBlockCard) = this.logBase().let { TreeIncisedLogBlockCard(it, log) }
private fun TreeBlockConfiguration.drippingLog(log: () -> TreeBlockCard, sap: () -> Item, rosin: () -> Item) = this.logBase().let { TreeDrippingLogBlockCard(it, log, sap, rosin) }
private fun TreeBlockConfiguration.hollowLog(log: () -> TreeBlockCard, wisp: () -> Item) = this.logBase().let { TreeHollowLogBlockCard(it, log, wisp) }
private fun TreeBlockConfiguration.planks(input: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.PLANKS).block { { Block(it) } }.let { TreePlanksBlockCard(it) { input().item() } }
private fun TreeBlockConfiguration.slab(base: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_SLABS).block { { SlabBlock(it) } }.let { TreePlanksSlabBlockCard(it) { base().block } }
private fun TreeBlockConfiguration.stairs(base: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_STAIRS).block { { StairBlock(base().block.await().defaultBlockState(), it) } }.let { TreePlanksStairsBlockCard(it) { base().block } }
private fun TreeBlockConfiguration.fence(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_FENCES).blockAndItemTag(Identifier.fromNamespaceAndPath("c", "fences/wooden").toBlockTag()).block { { FenceBlock(it) } }.let { TreePlanksFenceBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.fenceGate(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.FENCE_GATES).blockAndItemTag(Identifier.fromNamespaceAndPath("c", "fence_gates/wooden").toBlockTag()).block { { FenceGateBlock(this.tree.getWoodType(), it) } }.let { TreePlanksFenceGateBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.button(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_BUTTONS).block { { ButtonBlock(this.tree.getBlockSetType(), 30, it) } }.let { TreePlanksButtonBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.pressurePlate(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_PRESSURE_PLATES).block { { PressurePlateBlock(this.tree.getBlockSetType(), it) } }.let { TreePlanksPressurePlateBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.door(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_DOORS).block { { DoorBlock(this.tree.getBlockSetType(), it) } }.let { TreeDoorBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.trapdoor(parent: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.WOODEN_TRAPDOORS).block { { TrapDoorBlock(this.tree.getBlockSetType(), it) } }.let { TreeTrapdoorBlockCard(it) { parent().block() } }
private fun TreeBlockConfiguration.bricks(input: () -> TreeBlockCard) = this.blockAndItemTag(BlockTags.PLANKS).block { { Block(it) } }.let { TreeBricksBlockCard(it) { input().item() } }
private fun TreeBlockConfiguration.sapling() = this.blockAndItemTag(BlockTags.SAPLINGS).let { TreeSaplingBlockCard(it) }

abstract class TreeBlockCard(val configuration: TreeBlockConfiguration) {
    companion object {
        val entries = mutableListOf<TreeBlockCard>()
        private operator fun TreeBlockCard.not() = apply { entries += this }

        val LEAVES = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_leaves", EnJa("Haimeviska Leaves", "ハイメヴィスカの葉"),
            PoemList(1).poem(EnJa("All original flowers are consumed by ivy", "妖精になれる花、なれない花。")),
        ).block { { HaimeviskaLeavesBlock(it) } }.chargeableLeaves({ SAPLING }, null)
        val LOG = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_log", EnJa("Haimeviska Log", "ハイメヴィスカの原木"),
            PoemList(1)
                .poem(EnJa("Symbiosis with parasitic Mirages", "妖精の滲み込んだ樹。"))
                .description(EnJa("Can be incised with a sword", "剣を使って傷を付けられる")),
        ).block { { HaimeviskaLogBlock(it) } }.log()
        val WOOD = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_wood", EnJa("Haimeviska Wood", "ハイメヴィスカの木"),
            PoemList(1).poem(EnJa("Hydraulic communication system", "ウィスプたちの集合知。")),
        ).wood { LOG }
        val STRIPPED_LOG = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "stripped_haimeviska_log", EnJa("Stripped Haimeviska Log", "樹皮を剥いだハイメヴィスカの原木"),
            PoemList(1).poem(EnJa("Something lacking the essence", "ぬぐわれたペルソナ。")),
        ).strippedLog { LOG }
        val STRIPPED_WOOD = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "stripped_haimeviska_wood", EnJa("Stripped Haimeviska Wood", "樹皮を剥いだハイメヴィスカの木"),
            PoemList(1).poem(EnJa("Loss of self", "寄生蔦からの解放。")),
        ).strippedWood({ STRIPPED_LOG }, { WOOD })
        val INCISED_LOG = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "incised_haimeviska_log", EnJa("Incised Haimeviska Log", "傷の付いたハイメヴィスカの原木"),
            PoemList(1)
                .poem(EnJa("Do fairy trees have qualia of pain?", "動物を守るということ。"))
                .description(EnJa("Produces sap over time", "時間経過で樹液を生産")),
        ).block { { IncisedHaimeviskaLogBlock(it) } }.incisedLog { LOG }
        val DRIPPING_LOG = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "dripping_haimeviska_log", EnJa("Dripping Haimeviska Log", "滴るハイメヴィスカの原木"),
            PoemList(1)
                .poem(EnJa("A spirit named 'glucose'", "霊界より降りしもの。"))
                .description(EnJa("Harvest sap when used", "使用時、樹液を収穫")),
        ).block { { DrippingHaimeviskaLogBlock(it) } }.drippingLog({ LOG }, { MaterialCard.HAIMEVISKA_SAP.item() }, { MaterialCard.HAIMEVISKA_ROSIN.item() })
        val HOLLOW_LOG = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "hollow_haimeviska_log", EnJa("Hollow Haimeviska Log", "ハイメヴィスカの樹洞"),
            PoemList(1).poem(EnJa("Auric conceptual attractor", "限界巡回アステリア。")),
        ).block { { HollowHaimeviskaLogBlock(it) } }.hollowLog({ LOG }, { MaterialCard.FRACTAL_WISP.item() })
        val PLANKS = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_planks", EnJa("Haimeviska Planks", "ハイメヴィスカの板材"),
            PoemList(1).poem(EnJa("Flexible and friendly, good for interior", "考える、壁。")),
        ).planks { LOG }
        val SLAB = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_slab", EnJa("Haimeviska Slab", "ハイメヴィスカのハーフブロック"),
            PoemList(1).poem(EnJa("Searching for another personality.", "半人前の側頭葉。")),
        ).slab { PLANKS }
        val STAIRS = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_stairs", EnJa("Haimeviska Stairs", "ハイメヴィスカの階段"),
            PoemList(1).poem(EnJa("Step that pierces the sky", "情緒体を喰らう頂となれ。")),
        ).stairs { PLANKS }
        val FENCE = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_fence", EnJa("Haimeviska Fence", "ハイメヴィスカのフェンス"),
            PoemList(1).poem(EnJa("Personality flowing through the xylem", "樹のなかに住む。")),
        ).fence { PLANKS }
        val FENCE_GATE = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_fence_gate", EnJa("Haimeviska Fence Gate", "ハイメヴィスカのフェンスゲート"),
            PoemList(1).poem(EnJa("It chose this path of its own will", "知性の邂逅。")),
        ).fenceGate { PLANKS }
        val BUTTON = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_button", EnJa("Haimeviska Button", "ハイメヴィスカのボタン"),
            PoemList(1).poem(EnJa("What is this soft and warm thing?", "指先の感触。")),
        ).button { PLANKS }
        val PRESSURE_PLATE = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_pressure_plate", EnJa("Haimeviska Pressure Plate", "ハイメヴィスカの感圧板"),
            PoemList(1).poem(EnJa("Creature with the name of a machine", "反応と感覚の違い。")),
        ).pressurePlate { PLANKS }
        val DOOR = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_door", EnJa("Haimeviska Door", "ハイメヴィスカのドア"),
            PoemList(1).poem(EnJa("Astral read-only vortex", "遺伝子の水平伝播。")),
        ).door { PLANKS }
        val TRAPDOOR = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_trapdoor", EnJa("Haimeviska Trapdoor", "ハイメヴィスカのトラップドア"),
            PoemList(1).poem(EnJa("Intermingling astral vortices", "自己認識の防衛線。")),
        ).trapdoor { PLANKS }
        val BRICKS = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_bricks", EnJa("Haimeviska Bricks", "ハイメヴィスカレンガ"),
            PoemList(1).poem(EnJa("An ecosystem called 'civilization'", "人がもたらした原生林。")),
        ).bricks { SLAB }
        val BRICKS_SLAB = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_bricks_slab", EnJa("Haimeviska Brick Slab", "ハイメヴィスカレンガのハーフブロック"),
            PoemList(1).poem(EnJa("Extremely modularized memory", "ひとまわり細かくなった私。")),
        ).slab { BRICKS }
        val BRICKS_STAIRS = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_bricks_stairs", EnJa("Haimeviska Brick Stairs", "ハイメヴィスカレンガの階段"),
            PoemList(1).poem(EnJa("Forgotten paths of the technology", "生体工学の歩み。")),
        ).stairs { BRICKS }
        val SAPLING = !TreeBlockConfiguration(
            HAIMEVISKA_CARD, "haimeviska_sapling", EnJa("Haimeviska Sapling", "ハイメヴィスカの苗木"),
            PoemList(1)
                .poem(EnJa("Assembling molecules with Ergs", "第二の葉緑体。"))
                .poem("classification", EnJa("Order Fabales, family Plasticaceae", "マメ目プラノキ科")),
        ).block { { PlasticTreeFamilySaplingBlock(HAIMEVISKA_CARD.createTreeGrower(), it) } }.sapling()

        val PLASTIC_TREE_LEAVES = !TreeBlockConfiguration(
            PLASTIC_TREE_CARD, "plastic_tree_leaves", EnJa("Plastic Tree Leaves", "プラノキの葉"),
            PoemList(1).poem(EnJa("Abnormal extrafloral nectar expression.", "草魂捕食性ウィスプの護法。")),
        ).block { { PlasticTreeLeavesBlock(it) } }.leaves({ PLASTIC_TREE_SAPLING }, { MaterialCard.PLASTIC_TREE_SAP.item() })
        val PLASTIC_TREE_LOG = !TreeBlockConfiguration(
            PLASTIC_TREE_CARD, "plastic_tree_log", EnJa("Plastic Tree Log", "プラノキの原木"),
            PoemList(1)
                .poem(EnJa("The evolutionary strategy of isolation.", "進化を止めたテラフォーマー。"))
                .description(EnJa("Can be incised with a sword", "剣を使って傷を付けられる")),
        ).block { { PlasticTreeLogBlock(it) } }.log()
        val INCISED_PLASTIC_TREE_LOG = !TreeBlockConfiguration(
            PLASTIC_TREE_CARD, "incised_plastic_tree_log", EnJa("Incised Plastic Tree Log", "傷の付いたプラノキの原木"),
            PoemList(1)
                .poem(EnJa("Toxic resin that eliminates others.", "琥珀色のアレロパシー。"))
                .description(EnJa("Produces sap over time", "時間経過で樹液を生産")),
        ).block { { IncisedPlasticTreeLogBlock(it) } }.incisedLog { PLASTIC_TREE_LOG }
        val DRIPPING_PLASTIC_TREE_LOG = !TreeBlockConfiguration(
            PLASTIC_TREE_CARD, "dripping_plastic_tree_log", EnJa("Dripping Plastic Tree Log", "滴るプラノキの原木"),
            PoemList(1)
                .poem(EnJa("High mana-conducting carbon isotope.", "魔力を帯びたスクロース。"))
                .description(EnJa("Harvest sap when used", "使用時、樹液を収穫")),
        ).block { { DrippingPlasticTreeLogBlock(it) } }.drippingLog({ PLASTIC_TREE_LOG }, { MaterialCard.PLASTIC_TREE_SAP.item() }, { MaterialCard.PLASTIC_TREE_SAP.item() }) // TODO レアドロップを追加するのだ～🌱
        val PLASTIC_TREE_SAPLING = !TreeBlockConfiguration(
            PLASTIC_TREE_CARD, "plastic_tree_sapling", EnJa("Plastic Tree Sapling", "プラノキの苗木"),
            PoemList(1)
                .poem(EnJa("Etherify sugars with astral radiation.", "天空のフォリオニクス。"))
                .poem("classification", EnJa("Order Fabales, family Plasticaceae", "マメ目プラノキ科")),
        ).block { { PlasticTreeFamilySaplingBlock(PLASTIC_TREE_CARD.createTreeGrower(), it) } }.sapling()
    }

    val identifier = MirageFairy2024.identifier(configuration.path)

    open fun createSettings(): BlockBehaviour.Properties = BlockBehaviour.Properties.of()
    val block = Registration(BuiltInRegistries.BLOCK, identifier) {
        val initial: suspend (BlockBehaviour.Properties) -> Block = { it: BlockBehaviour.Properties -> Block(it) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        configuration.blockCreatorConverters.fold(initial) { a, b -> b(a) }(createSettings())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        configuration.blockCreatorConverters.fold(initial) { a, b -> b(a) }(createSettings().withId(identifier))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    open suspend fun createItem(block: Block, properties: Item.Properties) = BlockItem(block, properties)
    // MIGRATION2612_0 ----- DELETE START ----- //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { createItem(block.await(), Item.Properties()) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { createItem(block.await(), blockItemPropertiesOf(identifier)) }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    context(_: ModContext)
    open fun init() {

        // 登録
        block.register()
        item.register()

        // カテゴリ
        item.registerItemGroup(mirageFairy2024ItemGroupCard.itemGroupKey)

        // テキスト
        block.enJa(configuration.name)
        item.registerPoem(configuration.poemList)
        item.registerPoemGeneration(configuration.poemList)

        // タグ
        configuration.blockTags.forEach { tag ->
            tag.generator.registerChild(block)
        }
        configuration.itemTags.forEach { tag ->
            tag.generator.registerChild(item)
        }
        configuration.blockAndItemTags.forEach { tag ->
            tag.registerBlockAndItemTagGeneration(block, item)
        }

    }
}

fun createBaseWoodSetting(sound: Boolean = true): BlockBehaviour.Properties = BlockBehaviour.Properties.of()
    .instrument(NoteBlockInstrument.BASS)
    .let { if (sound) it.sound(SoundType.WOOD) else it }
    .ignitedByLava()

context(_: ModContext)
fun initTreeBlocks() {
    TreeBlockCard.entries.forEach { card ->
        card.init()
    }
}
