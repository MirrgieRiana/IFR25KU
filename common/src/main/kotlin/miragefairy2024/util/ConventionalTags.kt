package miragefairy2024.util

import miragefairy2024.ModContext
import net.minecraft.world.item.Items

object ConventionalBiomeTags {
    val IS_AQUATIC_ICY = identifierOf("c", "is_aquatic_icy").toBiomeTag()
    val IS_BADLANDS = identifierOf("c", "is_badlands").toBiomeTag()
    val IS_COLD = identifierOf("c", "is_cold").toBiomeTag()
    val IS_COLD_OVERWORLD = identifierOf("c", "is_cold/overworld").toBiomeTag()
    val IS_DESERT = identifierOf("c", "is_desert").toBiomeTag()
    val IS_DRY = identifierOf("c", "is_dry").toBiomeTag()
    val IS_DRY_OVERWORLD = identifierOf("c", "is_dry/overworld").toBiomeTag()
    val IS_END = identifierOf("c", "is_end").toBiomeTag()
    val IS_FLORAL = identifierOf("c", "is_floral").toBiomeTag()
    val IS_FOREST = identifierOf("c", "is_forest").toBiomeTag()
    val IS_HOT = identifierOf("c", "is_hot").toBiomeTag()
    val IS_HOT_OVERWORLD = identifierOf("c", "is_hot/overworld").toBiomeTag()
    val IS_ICY = identifierOf("c", "is_icy").toBiomeTag()
    val IS_JUNGLE = identifierOf("c", "is_jungle").toBiomeTag()
    val IS_MOUNTAIN = identifierOf("c", "is_mountain").toBiomeTag()
    val IS_MUSHROOM = identifierOf("c", "is_mushroom").toBiomeTag()
    val IS_NETHER = identifierOf("c", "is_nether").toBiomeTag()
    val IS_OVERWORLD = identifierOf("c", "is_overworld").toBiomeTag()
    val IS_PLAINS = identifierOf("c", "is_plains").toBiomeTag()
    val IS_SAVANNA = identifierOf("c", "is_savanna").toBiomeTag()
    val IS_SNOWY = identifierOf("c", "is_snowy").toBiomeTag()
    val IS_SWAMP = identifierOf("c", "is_swamp").toBiomeTag()
    val IS_TAIGA = identifierOf("c", "is_taiga").toBiomeTag()
    val IS_WET = identifierOf("c", "is_wet").toBiomeTag()
    val IS_WET_OVERWORLD = identifierOf("c", "is_wet/overworld").toBiomeTag()
    val IS_WINDSWEPT = identifierOf("c", "is_windswept").toBiomeTag()
}

object ConventionalBlockTags {
    val ORES = identifierOf("c", "ores").toBlockTag()
    val ORES_IN_GROUND_DEEPSLATE = identifierOf("c", "ores_in_ground/deepslate").toBlockTag()
    val ORES_IN_GROUND_NETHERRACK = identifierOf("c", "ores_in_ground/netherrack").toBlockTag()
    val ORES_IN_GROUND_STONE = identifierOf("c", "ores_in_ground/stone").toBlockTag()
}

object ConventionalItemTags {
    val BERRY_FOODS = identifierOf("c", "foods/berry").toItemTag()
    val BUCKETS = identifierOf("c", "buckets").toItemTag()
    val CANDY_FOODS = identifierOf("c", "foods/candy").toItemTag()
    val DRINKS = identifierOf("c", "drinks").toItemTag()
    val DRINK_CONTAINING_BOTTLE = identifierOf("c", "drink_containing/bottle").toItemTag()
    val FOODS = identifierOf("c", "foods").toItemTag()
    val GLASS_BLOCKS = identifierOf("c", "glass_blocks").toItemTag()
    val GLASS_PANES = identifierOf("c", "glass_panes").toItemTag()
    val GOLDEN_FOODS = identifierOf("c", "foods/golden").toItemTag()
    val MELEE_WEAPON_TOOLS = identifierOf("c", "tools/melee_weapon").toItemTag()
    val MINING_TOOL_TOOLS = identifierOf("c", "tools/mining_tool").toItemTag()
    val NETHER_STARS = identifierOf("c", "nether_stars").toItemTag()
    val OBSIDIANS = identifierOf("c", "obsidians").toItemTag()
    val RANGED_WEAPON_TOOLS = identifierOf("c", "tools/ranged_weapon").toItemTag()
}


context(_: ModContext)
fun registerConventionalTags() {
    listOf(
        ConventionalBiomeTags.IS_COLD_OVERWORLD to "climate_cold",
        ConventionalBiomeTags.IS_DRY_OVERWORLD to "climate_dry",
        ConventionalBiomeTags.IS_END to "in_the_end",
        ConventionalBiomeTags.IS_HOT_OVERWORLD to "climate_hot",
        ConventionalBiomeTags.IS_NETHER to "in_nether",
        ConventionalBiomeTags.IS_OVERWORLD to "in_the_overworld",
        ConventionalBiomeTags.IS_WET_OVERWORLD to "climate_wet",
    ).forEach { (tag, alias) ->
        tag.generator.registerChild(identifierOf("c", alias).toBiomeTag())
    }
    listOf(
        ConventionalItemTags.MELEE_WEAPON_TOOLS to "tools/melee_weapons",
        ConventionalItemTags.MINING_TOOL_TOOLS to "tools/mining_tools",
        ConventionalItemTags.RANGED_WEAPON_TOOLS to "tools/ranged_weapons",
    ).forEach { (tag, alias) ->
        tag.generator.registerChild(identifierOf("c", alias).toItemTag())
    }
    ConventionalItemTags.DRINK_CONTAINING_BOTTLE.generator.registerChild { Items.HONEY_BOTTLE }
    ConventionalItemTags.DRINK_CONTAINING_BOTTLE.generator.registerChild { Items.OMINOUS_BOTTLE }
    ConventionalItemTags.DRINK_CONTAINING_BOTTLE.generator.registerChild { Items.POTION }
}
