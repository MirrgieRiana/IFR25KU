package miragefairy2024.mod.magicplant.contents

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.Emoji
import miragefairy2024.mod.NATURAL_DIMENSION_TYPE_TAG
import miragefairy2024.mod.invoke
import miragefairy2024.mod.magicplant.TraitCondition
import miragefairy2024.mod.magicplant.TraitConditionContext
import miragefairy2024.util.HumidityCategory
import miragefairy2024.util.TemperatureCategory
import miragefairy2024.util.Translation
import miragefairy2024.util.enJa
import miragefairy2024.util.get
import miragefairy2024.util.getEnvironmentalWeatherAt
import miragefairy2024.util.humidityCategory
import miragefairy2024.util.invoke
import miragefairy2024.util.isDaytime
import miragefairy2024.util.isIn
import miragefairy2024.util.isNotIn
import miragefairy2024.util.lightProxy
import miragefairy2024.util.string
import miragefairy2024.util.temperatureCategory
import miragefairy2024.util.text
import mirrg.kotlin.helium.atLeast
import mirrg.kotlin.helium.atMost
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Blocks
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.block.FarmBlock as FarmlandBlock
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.FarmlandBlock
// MIGRATION2612_0 +++++ ADD END +++++ */

enum class TraitConditionCard(
    path: String,
    emoji: Emoji,
    enName: String,
    jaName: String,
    function: (TraitConditionContext) -> Double,
) {
    FLOOR_MOISTURE(
        "floor_moisture", Emoji.FLOOR_MOISTURE, "Floor Moisture", "湿った地面",
        a@{
            val blockState = it.level.getBlockState(it.blockPos.below())
            if (blockState isIn Blocks.FARMLAND) return@a 0.5 + 0.5 * (blockState[FarmlandBlock.MOISTURE] / 7.0)
            if (blockState isIn BlockTags.DIRT) return@a 0.5
            if (blockState isIn BlockTags.SAND) return@a 0.25
            0.0
        },
    ),
    FLOOR_CRYSTAL_ERG(
        "floor_crystal_erg", Emoji.FLOOR_CRYSTAL_ERG, "Floor Crystal Erg", "鉱物質の地面",
        {
            // TODO 妖精の継承を使って判定
            when (it.level.getBlockState(it.blockPos.below()).block) {

                Blocks.DIAMOND_BLOCK -> 1.0

                Blocks.EMERALD_BLOCK -> 0.8
                Blocks.AMETHYST_BLOCK -> 0.8

                Blocks.GOLD_BLOCK -> 0.6
                Blocks.QUARTZ_BLOCK -> 0.6

                Blocks.LAPIS_BLOCK -> 0.4
                Blocks.REDSTONE_BLOCK -> 0.4
                Blocks.IRON_BLOCK -> 0.4

                Blocks.COAL_BLOCK -> 0.2
                Blocks.COPPER_BLOCK -> 0.2

                else -> 0.0
            }
        },
    ),
    FLOOR_HARDNESS(
        "floor_hardness", Emoji.FLOOR_HARDNESS, "Floor Hardness", "硬い地面",
        a@{
            val blockState = it.level.getBlockState(it.blockPos.below())
            if (blockState isNotIn BlockTags.MINEABLE_WITH_PICKAXE) return@a 0.0
            val hardness = blockState.getDestroySpeed(it.level, it.blockPos.below())
            if (hardness < 0) return@a 0.0
            hardness / 2.0 atMost 2.0
        },
    ),
    LIGHT(
        "light", Emoji.LIGHT, "Light", "光",
        { (it.level.lightProxy.getLightLevel(it.blockPos) - 8 atLeast 0) / 7.0 },
    ),
    DARKNESS(
        "darkness", Emoji.DARKNESS, "Darkness", "闇",
        { ((15 - it.level.lightProxy.getLightLevel(it.blockPos)) - 8 atLeast 0) / 7.0 },
    ),
    LOW_TEMPERATURE(
        "low_temperature", Emoji.LOW_TEMPERATURE, "Low Temperature", "低い気温",
        { if (it.level.getBiome(it.blockPos).temperatureCategory == TemperatureCategory.LOW) 1.0 else 0.0 },
    ),
    MEDIUM_TEMPERATURE(
        "medium_temperature", Emoji.MEDIUM_TEMPERATURE, "Medium Temperature", "普通の気温",
        { if (it.level.getBiome(it.blockPos).temperatureCategory == TemperatureCategory.MEDIUM) 1.0 else 0.0 },
    ),
    HIGH_TEMPERATURE(
        "high_temperature", Emoji.HIGH_TEMPERATURE, "High Temperature", "高い気温",
        { if (it.level.getBiome(it.blockPos).temperatureCategory == TemperatureCategory.HIGH) 1.0 else 0.0 },
    ),
    LOW_HUMIDITY(
        "low_humidity", Emoji.LOW_HUMIDITY, "Low Humidity", "低い湿度",
        { if (it.level.getBiome(it.blockPos).humidityCategory == HumidityCategory.LOW) 1.0 else 0.0 },
    ),
    MEDIUM_HUMIDITY(
        "medium_humidity", Emoji.MEDIUM_HUMIDITY, "Medium Humidity", "普通の湿度",
        { if (it.level.getBiome(it.blockPos).humidityCategory == HumidityCategory.MEDIUM) 1.0 else 0.0 },
    ),
    HIGH_HUMIDITY(
        "high_humidity", Emoji.HIGH_HUMIDITY, "High Humidity", "高い湿度",
        { if (it.level.getBiome(it.blockPos).humidityCategory == HumidityCategory.HIGH) 1.0 else 0.0 },
    ),
    SUNSHINE_ENVIRONMENT(
        "sunshine_environment", Emoji.OUTDOOR, "Sunshine Environment", "日照環境",
        { (if (it.level.dimensionTypeRegistration() isIn NATURAL_DIMENSION_TYPE_TAG) 1.0 else 0.0) * (it.level.lightProxy.getPermanentSkyLightLevel(it.blockPos) / 15.0) }, // 自然環境があるディメンションで、かつ空の光が届く位置にある
    ),
    NATURAL(
        "natural", Emoji.NATURAL, "Natural", "天然",
        { if (it.blockEntity?.isNatural() == true) 1.0 else 0.0 },
    ),
    HIGH_ALTITUDE(
        "high_altitude", Emoji.UP, "High Altitude", "高地",
        {
            when {
                it.level.dimensionTypeRegistration() isIn NATURAL_DIMENSION_TYPE_TAG -> (it.blockPos.y.toDouble() - 64.0) / 128.0 atLeast 0.0 atMost 1.0
                it.level.getBiome(it.blockPos) isIn ConventionalBiomeTags.IS_NETHER -> 0.0
                it.level.getBiome(it.blockPos) isIn ConventionalBiomeTags.IS_END -> 1.0
                else -> 0.0
            }
        },
    ),
    LOW_ALTITUDE(
        "low_altitude", Emoji.DOWN, "Low Altitude", "低地",
        {
            when {
                it.level.dimensionTypeRegistration() isIn NATURAL_DIMENSION_TYPE_TAG -> -(it.blockPos.y.toDouble() - 64.0) / 128.0 atLeast 0.0 atMost 1.0
                it.level.getBiome(it.blockPos) isIn ConventionalBiomeTags.IS_NETHER -> 1.0
                it.level.getBiome(it.blockPos) isIn ConventionalBiomeTags.IS_END -> 0.0
                else -> 0.0
            }
        },
    ),
    FINE(
        "fine", Emoji.SUN, "Fine", "晴れ",
        { if (it.level.getEnvironmentalWeatherAt(it.blockPos) == Biome.Precipitation.NONE) 1.0 else 0.0 }, // 今その環境で降水していない
    ),
    NIGHT(
        "night", Emoji.MOON, "Night", "夜",
        { if (it.level.dimensionTypeRegistration() isIn NATURAL_DIMENSION_TYPE_TAG && !it.level.isDaytime) 1.0 else 0.0 }, // 自然環境があるディメンションで、時間帯が夜
    ),
    ;

    val identifier = MirageFairy2024.identifier(path)
    val translation = Translation({ identifier.toLanguageKey("${MirageFairy2024.MOD_ID}.trait_condition") }, enName, jaName)
    val traitCondition = object : TraitCondition {
        override val emoji = emoji()
        override val name = text { translation() }
        override fun getFactor(context: TraitConditionContext) = function(context)
        override fun toString() = identifier.string
    }
}

context(_: ModContext)
fun initTraitConditionCard() {
    TraitConditionCard.entries.forEach {
        it.translation.enJa()
    }
}
