package miragefairy2024.mod.tool

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.ItemTagCard
import miragefairy2024.mod.materials.Material
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.materials.Shape
import miragefairy2024.mod.materials.tagOf
import miragefairy2024.util.EnJa
import miragefairy2024.util.enJa
import miragefairy2024.util.generator
import miragefairy2024.util.registerChild
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.toIngredient
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.toItemTag
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.tags.BlockTags
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.Tier
import net.minecraft.world.item.Tiers
import net.minecraft.world.item.crafting.Ingredient
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ToolMaterial
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.Block

private val REPAIRS_MIRAGE_TOOLS_TAG = MirageFairy2024.identifier("repairs_mirage_tools").toItemTag()
private val REPAIRS_NEUTRONIUM_TOOLS_TAG = MirageFairy2024.identifier("repairs_neutronium_tools").toItemTag()

enum class ToolMaterialCard(
    path: String,
    val title: EnJa,
    // MIGRATION2612_0 ----- DELETE START ----- //
    private val miningLevel: Tiers,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val incorrectBlocksForDropsTag: TagKey<Block>,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private val durability: Int,
    private val miningSpeedMultiplier: Float,
    private val attackDamage: Float,
    val axeAttackDamage: Float,
    private val enchantability: Int,
    // MIGRATION2612_0 ----- DELETE START ----- //
    private val repairTag: TagKey<Item>?,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val repairTag: TagKey<Item>,
    // MIGRATION2612_0 +++++ ADD END +++++ */
) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    WOOD("wooden_tool", EnJa("Wooden Tool", "木ツール"), Tiers.WOOD, Tiers.WOOD.uses, Tiers.WOOD.speed, Tiers.WOOD.attackDamageBonus, 0.0F, Tiers.WOOD.enchantmentValue, null),
    STONE("stone_tool", EnJa("Stone Tool", "石ツール"), Tiers.STONE, Tiers.STONE.uses, Tiers.STONE.speed, Tiers.STONE.attackDamageBonus, 2.0F, Tiers.STONE.enchantmentValue, null),
    IRON("iron_tool", EnJa("Iron Tool", "鉄ツール"), Tiers.IRON, Tiers.IRON.uses, Tiers.IRON.speed, Tiers.IRON.attackDamageBonus, 2.0F, Tiers.IRON.enchantmentValue, null),
    GOLD("golden_tool", EnJa("Golden Tool", "金ツール"), Tiers.GOLD, Tiers.GOLD.uses, Tiers.GOLD.speed, Tiers.GOLD.attackDamageBonus, 0.0F, Tiers.GOLD.enchantmentValue, null),
    DIAMOND("diamond_tool", EnJa("Diamond Tool", "ダイヤモンドツール"), Tiers.DIAMOND, Tiers.DIAMOND.uses, Tiers.DIAMOND.speed, Tiers.DIAMOND.attackDamageBonus, 2.0F, Tiers.DIAMOND.enchantmentValue, null),
    NETHERITE("netherite_tool", EnJa("Netherite Tool", "ネザライトツール"), Tiers.NETHERITE, Tiers.NETHERITE.uses, Tiers.NETHERITE.speed, Tiers.NETHERITE.attackDamageBonus, 3.0F, Tiers.NETHERITE.enchantmentValue, null),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    WOOD("wooden_tool", EnJa("Wooden Tool", "木ツール"), ToolMaterial.WOOD.incorrectBlocksForDrops(), ToolMaterial.WOOD.durability(), ToolMaterial.WOOD.speed(), ToolMaterial.WOOD.attackDamageBonus(), 0.0F, ToolMaterial.WOOD.enchantmentValue(), ToolMaterial.WOOD.repairItems()),
    STONE("stone_tool", EnJa("Stone Tool", "石ツール"), ToolMaterial.STONE.incorrectBlocksForDrops(), ToolMaterial.STONE.durability(), ToolMaterial.STONE.speed(), ToolMaterial.STONE.attackDamageBonus(), 2.0F, ToolMaterial.STONE.enchantmentValue(), ToolMaterial.STONE.repairItems()),
    IRON("iron_tool", EnJa("Iron Tool", "鉄ツール"), ToolMaterial.IRON.incorrectBlocksForDrops(), ToolMaterial.IRON.durability(), ToolMaterial.IRON.speed(), ToolMaterial.IRON.attackDamageBonus(), 2.0F, ToolMaterial.IRON.enchantmentValue(), ToolMaterial.IRON.repairItems()),
    GOLD("golden_tool", EnJa("Golden Tool", "金ツール"), ToolMaterial.GOLD.incorrectBlocksForDrops(), ToolMaterial.GOLD.durability(), ToolMaterial.GOLD.speed(), ToolMaterial.GOLD.attackDamageBonus(), 0.0F, ToolMaterial.GOLD.enchantmentValue(), ToolMaterial.GOLD.repairItems()),
    DIAMOND("diamond_tool", EnJa("Diamond Tool", "ダイヤモンドツール"), ToolMaterial.DIAMOND.incorrectBlocksForDrops(), ToolMaterial.DIAMOND.durability(), ToolMaterial.DIAMOND.speed(), ToolMaterial.DIAMOND.attackDamageBonus(), 2.0F, ToolMaterial.DIAMOND.enchantmentValue(), ToolMaterial.DIAMOND.repairItems()),
    NETHERITE("netherite_tool", EnJa("Netherite Tool", "ネザライトツール"), ToolMaterial.NETHERITE.incorrectBlocksForDrops(), ToolMaterial.NETHERITE.durability(), ToolMaterial.NETHERITE.speed(), ToolMaterial.NETHERITE.attackDamageBonus(), 3.0F, ToolMaterial.NETHERITE.enchantmentValue(), ToolMaterial.NETHERITE.repairItems()),
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    COPPER("copper_tool", EnJa("Copper Tool", "銅ツール"), Tiers.IRON, 196, 5.0F, 1.0F, 2.0F, 18, tagOf(Shape.INGOT, Material.COPPER)),
    GLASS("glass_tool", EnJa("Glass Tool", "ガラスツール"), Tiers.STONE, 8, 6.0F, 4.0F, 3.5F, 14, ConventionalItemTags.GLASS_BLOCKS),
    LAPIS_LAZULI("lapis_lazuli_tool", EnJa("Lapis Lazuli Tool", "ラピスラズリツール"), Tiers.STONE, 140, 4.0F, 1.0F, 1.5F, 21, tagOf(Shape.GEM, Material.LAPIS)),
    AMETHYST("amethyst_tool", EnJa("Amethyst Tool", "アメジストツール"), Tiers.IRON, 218, 5.5F, 2.0F, 2.5F, 23, tagOf(Shape.SHARD, Material.AMETHYST)),
    OBSIDIAN("obsidian_tool", EnJa("Obsidian Tool", "黒曜石ツール"), Tiers.IRON, 804, 5.0F, 4.5F, 3.0F, 20, ConventionalItemTags.OBSIDIANS),
    EMERALD("emerald_tool", EnJa("Emerald Tool", "エメラルドツール"), Tiers.DIAMOND, 1192, 7.0F, 2.5F, 2.0F, 16, tagOf(Shape.GEM, Material.EMERALD)),
    ECHO_SHARD("echo_shard_tool", EnJa("Echo Shard Tool", "残響ツール"), Tiers.NETHERITE, 1366, 12.0F, 4.0F, 3.0F, 12, ItemTagCard.ECHO_SHARDS.tag),
    NETHER_STAR("nether_star_tool", EnJa("Nether Star Tool", "ネザースターツール"), Tiers.NETHERITE, 5048, 11.0F, 5.0F, 3.5F, 25, ConventionalItemTags.NETHER_STARS),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    COPPER("copper_tool", EnJa("Copper Tool", "銅ツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 196, 5.0F, 1.0F, 2.0F, 18, tagOf(Shape.INGOT, Material.COPPER)),
    GLASS("glass_tool", EnJa("Glass Tool", "ガラスツール"), BlockTags.INCORRECT_FOR_STONE_TOOL, 8, 6.0F, 4.0F, 3.5F, 14, ConventionalItemTags.GLASS_BLOCKS),
    LAPIS_LAZULI("lapis_lazuli_tool", EnJa("Lapis Lazuli Tool", "ラピスラズリツール"), BlockTags.INCORRECT_FOR_STONE_TOOL, 140, 4.0F, 1.0F, 1.5F, 21, tagOf(Shape.GEM, Material.LAPIS)),
    AMETHYST("amethyst_tool", EnJa("Amethyst Tool", "アメジストツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 218, 5.5F, 2.0F, 2.5F, 23, tagOf(Shape.SHARD, Material.AMETHYST)),
    OBSIDIAN("obsidian_tool", EnJa("Obsidian Tool", "黒曜石ツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 804, 5.0F, 4.5F, 3.0F, 20, ConventionalItemTags.OBSIDIANS),
    EMERALD("emerald_tool", EnJa("Emerald Tool", "エメラルドツール"), BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1192, 7.0F, 2.5F, 2.0F, 16, tagOf(Shape.GEM, Material.EMERALD)),
    ECHO_SHARD("echo_shard_tool", EnJa("Echo Shard Tool", "残響ツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1366, 12.0F, 4.0F, 3.0F, 12, ItemTagCard.ECHO_SHARDS.tag),
    NETHER_STAR("nether_star_tool", EnJa("Nether Star Tool", "ネザースターツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 5048, 11.0F, 5.0F, 3.5F, 25, ConventionalItemTags.NETHER_STARS),
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    MAGNETITE("magnetite_tool", EnJa("Magnetite Tool", "磁鉄鉱ツール"), Tiers.STONE, 220, 5.0F, 1.5F, 2.0F, 3, tagOf(Shape.GEM, Material.MAGNETITE)),
    BISMUTH("bismuth_tool", EnJa("Bismuth Tool", "ビスマスツール"), Tiers.IRON, 4, 4.0F, 1.0F, 1.5F, 19, tagOf(Shape.INGOT, Material.BISMUTH)),
    FLUORITE("fluorite_tool", EnJa("Fluorite Tool", "蛍石ツール"), Tiers.STONE, 96, 3.0F, 1.0F, 1.5F, 20, tagOf(Shape.GEM, Material.FLUORITE)),
    NEPHRITE("nephrite_tool", EnJa("Nephrite Tool", "ネフライトツール"), Tiers.IRON, 420, 1.2F, 1.0F, 2.0F, 16, tagOf(Shape.GEM, Material.NEPHRITE)),
    TOPAZ("topaz_tool", EnJa("Topaz Tool", "トパーズツール"), Tiers.DIAMOND, 1285, 6.5F, 4.0F, 1.5F, 12, tagOf(Shape.GEM, Material.TOPAZ)),
    FLINT("flint_tool", EnJa("Flint Tool", "火打石ツール"), Tiers.STONE, 150, 3.5F, 1.5F, 1.0F, 6, tagOf(Shape.GEM, Material.FLINT)),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    MAGNETITE("magnetite_tool", EnJa("Magnetite Tool", "磁鉄鉱ツール"), BlockTags.INCORRECT_FOR_STONE_TOOL, 220, 5.0F, 1.5F, 2.0F, 3, tagOf(Shape.GEM, Material.MAGNETITE)),
    BISMUTH("bismuth_tool", EnJa("Bismuth Tool", "ビスマスツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 4, 4.0F, 1.0F, 1.5F, 19, tagOf(Shape.INGOT, Material.BISMUTH)),
    FLUORITE("fluorite_tool", EnJa("Fluorite Tool", "蛍石ツール"), BlockTags.INCORRECT_FOR_STONE_TOOL, 96, 3.0F, 1.0F, 1.5F, 20, tagOf(Shape.GEM, Material.FLUORITE)),
    NEPHRITE("nephrite_tool", EnJa("Nephrite Tool", "ネフライトツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 420, 1.2F, 1.0F, 2.0F, 16, tagOf(Shape.GEM, Material.NEPHRITE)),
    TOPAZ("topaz_tool", EnJa("Topaz Tool", "トパーズツール"), BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1285, 6.5F, 4.0F, 1.5F, 12, tagOf(Shape.GEM, Material.TOPAZ)),
    FLINT("flint_tool", EnJa("Flint Tool", "火打石ツール"), BlockTags.INCORRECT_FOR_STONE_TOOL, 150, 3.5F, 1.5F, 1.0F, 6, tagOf(Shape.GEM, Material.FLINT)),
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    MIRAGE("mirage_tool", EnJa("Mirage Tool", "ミラージュツール"), Tiers.WOOD, 48, 1.6F, 0.0F, 0.0F, 17, REPAIRS_MIRAGE_TOOLS_TAG), // TODO 用途
    MIRAGIUM("miragium_tool", EnJa("Miragium Tool", "ミラジウムツール"), Tiers.IRON, 478, 2.0F, 2.0F, 0.0F, 26, tagOf(Shape.INGOT, Material.MIRAGIUM)),
    LILAGIUM("lilagium_tool", EnJa("Lilagium Tool", "リラジウムツール"), Tiers.IRON, 505, 2.0F, 2.0F, 0.0F, 9, tagOf(Shape.INGOT, Material.LILAGIUM)),
    MIRAGIDIAN("miragidian_tool", EnJa("Miragidian Tool", "ミラジディアンツール"), Tiers.NETHERITE, 7826, 7.0F, 2.5F, 1.5F, 2, tagOf(Shape.GEM, Material.MIRAGIDIAN)),
    FAIRY_CRYSTAL("fairy_crystal_tool", EnJa("Fairy Crystal", "フェアリークリスタルツール"), Tiers.IRON, 235, 5.0F, 1.5F, 1.5F, 23, tagOf(Shape.GEM, Material.FAIRY_CRYSTAL)),
    PHANTOM_DROP("phantom_tool", EnJa("Phantom Tool", "幻想ツール"), Tiers.NETHERITE, 777, 9.0F, 2.0F, 1.0F, 12, tagOf(Shape.GEM, Material.PHANTOM_DROP)),
    LUMINITE("luminite_tool", EnJa("Luminite Tool", "ルミナイトツール"), Tiers.DIAMOND, 1361, 9.0F, 4.0F, 3.0F, 21, tagOf(Shape.GEM, Material.LUMINITE)),
    RESONITE("resonite_tool", EnJa("Resonance Tool", "共鳴ツール"), Tiers.NETHERITE, 2705, 16.0F, 9.0F, 7.0F, 7, tagOf(Shape.INGOT, Material.RESONITE)),
    PROMINITE("prominite_tool", EnJa("Prominite Tool", "プロミナイトツール"), Tiers.DIAMOND, 925, 7.0F, 2.0F, 0.0F, 13, tagOf(Shape.GEM, Material.PROMINITE)),
    XARPITE("xarpite_tool", EnJa("Xarpite Tool", "紅天石ツール"), Tiers.IRON, 283, 1.2F, 2.0F, 2.0F, 1, tagOf(Shape.GEM, Material.XARPITE)),
    MIRANAGITE("miranagite_tool", EnJa("Miranagite Tool", "蒼天石ツール"), Tiers.IRON, 256, 6.5F, 2.0F, 2.5F, 24, tagOf(Shape.GEM, Material.MIRANAGITE)),
    CHAOS_STONE("chaos_tool", EnJa("Chaos Tool", "混沌ツール"), Tiers.NETHERITE, 666, 9.0F, 2.0F, 2.0F, 6, tagOf(Shape.GEM, Material.CHAOS_STONE)),
    CALCULITE("calculite_tool", EnJa("Calculite Tool", "理天石ツール"), Tiers.NETHERITE, 2048, 7.0F, 2.0F, 2.0F, 16, tagOf(Shape.GEM, Material.CALCULITE)),
    NOISE("noise_tool", EnJa("Noise Tool", "ノイズツール"), Tiers.NETHERITE, 101, 8.9F, 1.1F, 1.3F, 3, tagOf(Shape.GEM, Material.NOISE)),
    HAIMEVISKA_ROSIN("haimeviska_rosin_tool", EnJa("Resin Tool", "涙ツール"), Tiers.WOOD, 73, 1.2F, 0.0F, 0.0F, 16, tagOf(Shape.GEM, Material.HAIMEVISKA_ROSIN)),
    COPAL("copal_tool", EnJa("Copal Tool", "コーパルツール"), Tiers.IRON, 182, 5.0F, 1.5F, 1.5F, 19, tagOf(Shape.GEM, Material.COPAL)),
    FAIRY_PLASTIC("fairy_plastic_tool", EnJa("Fairy Plastic Tool", "妖精のプラスチックツール"), Tiers.IRON, 966, 3.0F, 2.0F, 0.0F, 24, tagOf(Shape.GEM, Material.FAIRY_PLASTIC)),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    MIRAGE("mirage_tool", EnJa("Mirage Tool", "ミラージュツール"), BlockTags.INCORRECT_FOR_WOODEN_TOOL, 48, 1.6F, 0.0F, 0.0F, 17, REPAIRS_MIRAGE_TOOLS_TAG), // TODO 用途
    MIRAGIUM("miragium_tool", EnJa("Miragium Tool", "ミラジウムツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 478, 2.0F, 2.0F, 0.0F, 26, tagOf(Shape.INGOT, Material.MIRAGIUM)),
    LILAGIUM("lilagium_tool", EnJa("Lilagium Tool", "リラジウムツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 505, 2.0F, 2.0F, 0.0F, 9, tagOf(Shape.INGOT, Material.LILAGIUM)),
    MIRAGIDIAN("miragidian_tool", EnJa("Miragidian Tool", "ミラジディアンツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7826, 7.0F, 2.5F, 1.5F, 2, tagOf(Shape.GEM, Material.MIRAGIDIAN)),
    FAIRY_CRYSTAL("fairy_crystal_tool", EnJa("Fairy Crystal", "フェアリークリスタルツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 235, 5.0F, 1.5F, 1.5F, 23, tagOf(Shape.GEM, Material.FAIRY_CRYSTAL)),
    PHANTOM_DROP("phantom_tool", EnJa("Phantom Tool", "幻想ツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 777, 9.0F, 2.0F, 1.0F, 12, tagOf(Shape.GEM, Material.PHANTOM_DROP)),
    LUMINITE("luminite_tool", EnJa("Luminite Tool", "ルミナイトツール"), BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1361, 9.0F, 4.0F, 3.0F, 21, tagOf(Shape.GEM, Material.LUMINITE)),
    RESONITE("resonite_tool", EnJa("Resonance Tool", "共鳴ツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2705, 16.0F, 9.0F, 7.0F, 7, tagOf(Shape.INGOT, Material.RESONITE)),
    PROMINITE("prominite_tool", EnJa("Prominite Tool", "プロミナイトツール"), BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 925, 7.0F, 2.0F, 0.0F, 13, tagOf(Shape.GEM, Material.PROMINITE)),
    XARPITE("xarpite_tool", EnJa("Xarpite Tool", "紅天石ツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 283, 1.2F, 2.0F, 2.0F, 1, tagOf(Shape.GEM, Material.XARPITE)),
    MIRANAGITE("miranagite_tool", EnJa("Miranagite Tool", "蒼天石ツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 256, 6.5F, 2.0F, 2.5F, 24, tagOf(Shape.GEM, Material.MIRANAGITE)),
    CHAOS_STONE("chaos_tool", EnJa("Chaos Tool", "混沌ツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 666, 9.0F, 2.0F, 2.0F, 6, tagOf(Shape.GEM, Material.CHAOS_STONE)),
    CALCULITE("calculite_tool", EnJa("Calculite Tool", "理天石ツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2048, 7.0F, 2.0F, 2.0F, 16, tagOf(Shape.GEM, Material.CALCULITE)),
    NOISE("noise_tool", EnJa("Noise Tool", "ノイズツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 101, 8.9F, 1.1F, 1.3F, 3, tagOf(Shape.GEM, Material.NOISE)),
    HAIMEVISKA_ROSIN("haimeviska_rosin_tool", EnJa("Resin Tool", "涙ツール"), BlockTags.INCORRECT_FOR_WOODEN_TOOL, 73, 1.2F, 0.0F, 0.0F, 16, tagOf(Shape.GEM, Material.HAIMEVISKA_ROSIN)),
    COPAL("copal_tool", EnJa("Copal Tool", "コーパルツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 182, 5.0F, 1.5F, 1.5F, 19, tagOf(Shape.GEM, Material.COPAL)),
    FAIRY_PLASTIC("fairy_plastic_tool", EnJa("Fairy Plastic Tool", "妖精のプラスチックツール"), BlockTags.INCORRECT_FOR_IRON_TOOL, 966, 3.0F, 2.0F, 0.0F, 24, tagOf(Shape.GEM, Material.FAIRY_PLASTIC)),
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    NEUTRONIUM("neutronium_tool", EnJa("Neutronium Tool", "ニュートロニウムツール"), Tiers.NETHERITE, Int.MAX_VALUE - 100, 8.0F, 3.0F, 3.0F, 10, REPAIRS_NEUTRONIUM_TOOLS_TAG),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    NEUTRONIUM("neutronium_tool", EnJa("Neutronium Tool", "ニュートロニウムツール"), BlockTags.INCORRECT_FOR_NETHERITE_TOOL, Int.MAX_VALUE - 100, 8.0F, 3.0F, 3.0F, 10, REPAIRS_NEUTRONIUM_TOOLS_TAG),
    // MIGRATION2612_0 +++++ ADD END +++++ */
    ;

    val identifier = MirageFairy2024.identifier(path)
    val tag = identifier.toItemTag()

    // MIGRATION2612_0 ----- DELETE START ----- //
    val tier: Tier = object : Tier {
        override fun getUses() = durability
        override fun getSpeed() = miningSpeedMultiplier
        override fun getAttackDamageBonus() = attackDamage
        override fun getIncorrectBlocksForDrops(): TagKey<Block> = miningLevel.incorrectBlocksForDrops
        override fun getEnchantmentValue() = enchantability
        override fun getRepairIngredient(): Ingredient = repairTag?.toIngredient() ?: miningLevel.repairIngredient
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val toolMaterial = ToolMaterial(incorrectBlocksForDropsTag, durability, miningSpeedMultiplier, attackDamage, enchantability, repairTag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Item.Properties.applyToolMaterialProperties(toolMaterial: ToolMaterial): Item.Properties = this
    .durability(toolMaterial.durability())
    .enchantable(toolMaterial.enchantmentValue())
    .repairable(toolMaterial.repairItems())

// MIGRATION2612_0 +++++ ADD END +++++ */
context(_: ModContext)
fun initToolMaterial() {

    REPAIRS_MIRAGE_TOOLS_TAG.generator.registerChild { MaterialCard.MIRAGE_STEM.item() }
    REPAIRS_NEUTRONIUM_TOOLS_TAG.generator.registerChild { Items.BEDROCK }

    ToolMaterialCard.entries.forEach { card ->
        card.tag.enJa(card.title)
    }


    fun register(card: ToolMaterialCard, item: () -> Item) = card.tag.generator.registerChild(item)

    // WOOD
    register(ToolMaterialCard.WOOD) { Items.WOODEN_SWORD }
    register(ToolMaterialCard.WOOD) { Items.WOODEN_SHOVEL }
    register(ToolMaterialCard.WOOD) { Items.WOODEN_PICKAXE }
    register(ToolMaterialCard.WOOD) { Items.WOODEN_AXE }
    register(ToolMaterialCard.WOOD) { Items.WOODEN_HOE }
    register(ToolMaterialCard.WOOD) { Items.BOW }
    register(ToolMaterialCard.WOOD) { Items.CROSSBOW }
    register(ToolMaterialCard.WOOD) { Items.FISHING_ROD }
    register(ToolMaterialCard.WOOD) { Items.CARROT_ON_A_STICK }
    register(ToolMaterialCard.WOOD) { Items.WARPED_FUNGUS_ON_A_STICK }

    // STONE
    register(ToolMaterialCard.STONE) { Items.STONE_SWORD }
    register(ToolMaterialCard.STONE) { Items.STONE_SHOVEL }
    register(ToolMaterialCard.STONE) { Items.STONE_PICKAXE }
    register(ToolMaterialCard.STONE) { Items.STONE_AXE }
    register(ToolMaterialCard.STONE) { Items.STONE_HOE }

    // IRON
    register(ToolMaterialCard.IRON) { Items.IRON_SWORD }
    register(ToolMaterialCard.IRON) { Items.IRON_SHOVEL }
    register(ToolMaterialCard.IRON) { Items.IRON_PICKAXE }
    register(ToolMaterialCard.IRON) { Items.IRON_AXE }
    register(ToolMaterialCard.IRON) { Items.IRON_HOE }
    register(ToolMaterialCard.IRON) { Items.FLINT_AND_STEEL }
    register(ToolMaterialCard.IRON) { Items.SHEARS }

    // COPPER
    register(ToolMaterialCard.COPPER) { Items.SPYGLASS }
    register(ToolMaterialCard.COPPER) { Items.BRUSH }
    register(ToolMaterialCard.COPPER) { Items.TRIDENT }

    // GOLD
    register(ToolMaterialCard.GOLD) { Items.GOLDEN_SWORD }
    register(ToolMaterialCard.GOLD) { Items.GOLDEN_SHOVEL }
    register(ToolMaterialCard.GOLD) { Items.GOLDEN_PICKAXE }
    register(ToolMaterialCard.GOLD) { Items.GOLDEN_AXE }
    register(ToolMaterialCard.GOLD) { Items.GOLDEN_HOE }

    // DIAMOND
    register(ToolMaterialCard.DIAMOND) { Items.DIAMOND_SWORD }
    register(ToolMaterialCard.DIAMOND) { Items.DIAMOND_SHOVEL }
    register(ToolMaterialCard.DIAMOND) { Items.DIAMOND_PICKAXE }
    register(ToolMaterialCard.DIAMOND) { Items.DIAMOND_AXE }
    register(ToolMaterialCard.DIAMOND) { Items.DIAMOND_HOE }

    // NETHERITE
    register(ToolMaterialCard.NETHERITE) { Items.NETHERITE_SWORD }
    register(ToolMaterialCard.NETHERITE) { Items.NETHERITE_SHOVEL }
    register(ToolMaterialCard.NETHERITE) { Items.NETHERITE_PICKAXE }
    register(ToolMaterialCard.NETHERITE) { Items.NETHERITE_AXE }
    register(ToolMaterialCard.NETHERITE) { Items.NETHERITE_HOE }

    // PLANT_TOOLS
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.WOOD.tag)
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.MIRAGE.tag)
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.PHANTOM_DROP.tag)
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.LUMINITE.tag)
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.HAIMEVISKA_ROSIN.tag)
    ItemTagCard.PLANT_TOOLS.tag.generator.registerChild(ToolMaterialCard.FAIRY_PLASTIC.tag)

}
