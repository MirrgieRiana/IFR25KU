package miragefairy2024.mod.magicplant.contents.magicplants

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.lib.placePlacedItem
import miragefairy2024.mod.materials.BlockMaterialCard
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.materials.OreCard
import miragefairy2024.util.createItemStack
import miragefairy2024.util.isIn
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import kotlin.math.roundToInt

class FairyRingFeatureConfig(val tries: Int, val minRadius: Float, val maxRadius: Float, val ySpread: Int, val feature: Holder<PlacedFeature>) : FeatureConfiguration {
    companion object {
        val CODEC: Codec<FairyRingFeatureConfig> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.INT.fieldOf("tries").forGetter(FairyRingFeatureConfig::tries),
                Codec.FLOAT.fieldOf("min_radius").forGetter(FairyRingFeatureConfig::minRadius),
                Codec.FLOAT.fieldOf("max_radius").forGetter(FairyRingFeatureConfig::maxRadius),
                Codec.INT.fieldOf("y_spread").forGetter(FairyRingFeatureConfig::ySpread),
                PlacedFeature.CODEC.fieldOf("feature").forGetter(FairyRingFeatureConfig::feature),
            ).apply(instance, ::FairyRingFeatureConfig)
        }
    }

    init {
        require(tries >= 0)
        require(minRadius >= 0F)
        require(maxRadius >= 0F)
        require(maxRadius >= minRadius)
        require(ySpread >= 0)
    }
}

class FairyRingFeature(codec: Codec<FairyRingFeatureConfig>) : Feature<FairyRingFeatureConfig>(codec) {
    override fun place(context: FeaturePlaceContext<FairyRingFeatureConfig>): Boolean {
        val config = context.config()
        val random = context.random()
        val originBlockPos = context.origin()
        val level = context.level()

        if (config.tries == 0) return false

        var count = 0
        val minRadius = config.minRadius
        val radiusRange = config.maxRadius - minRadius
        val y1 = config.ySpread + 1
        val mutableBlockPos = BlockPos.MutableBlockPos()

        // ミラージュの花
        repeat(config.tries) {
            val r = random.nextFloat() * radiusRange + minRadius
            val theta = random.nextFloat() * Mth.TWO_PI
            // MIGRATION2612_0 ----- DELETE START ----- //
            val x = Mth.floor(Mth.cos(theta) * r)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val x = Mth.floor(Mth.cos(theta.toDouble()) * r)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            val y = random.nextInt(y1) - random.nextInt(y1)
            // MIGRATION2612_0 ----- DELETE START ----- //
            val z = Mth.floor(Mth.sin(theta) * r)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val z = Mth.floor(Mth.sin(theta.toDouble()) * r)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            mutableBlockPos.setWithOffset(originBlockPos, x, y, z)
            if (config.feature.value().place(level, context.chunkGenerator(), random, mutableBlockPos)) {
                count++
            }
        }

        // 周辺に妖精の鱗粉
        repeat((16.0 * count / config.tries).roundToInt()) {
            val r = random.nextFloat() * config.maxRadius
            val theta = random.nextFloat() * Mth.TWO_PI
            // MIGRATION2612_0 ----- DELETE START ----- //
            val x = Mth.floor(Mth.cos(theta) * r)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val x = Mth.floor(Mth.cos(theta.toDouble()) * r)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            val y = random.nextInt(y1) - random.nextInt(y1)
            // MIGRATION2612_0 ----- DELETE START ----- //
            val z = Mth.floor(Mth.sin(theta) * r)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val z = Mth.floor(Mth.sin(theta.toDouble()) * r)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            mutableBlockPos.setWithOffset(originBlockPos, x, y, z)
            if (placePlacedItem(level, mutableBlockPos, MaterialCard.FAIRY_SCALES.item().createItemStack(), random)) {
                count++
            }
        }

        // 地下に蒼天石の塊
        run {
            val centerPos = originBlockPos.below(random.nextIntBetweenInclusive(10, 20))
            fun replace(targetPos: BlockPos, block: Block) {
                if (level.getBlockState(targetPos) isIn BlockTags.STONE_ORE_REPLACEABLES) {
                    level.setBlock(targetPos, block.defaultBlockState(), 2)
                }
            }
            replace(centerPos, BlockMaterialCard.MIRANAGITE_BLOCK.block())
            Direction.entries.forEach { direction ->
                replace(centerPos.relative(direction), OreCard.MIRANAGITE_ORE.block())
            }
        }

        return count > 0
    }
}
