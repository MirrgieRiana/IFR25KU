package miragefairy2024.mod.tree.contents.plastictree

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import net.minecraft.util.RandomSource
import net.minecraft.util.valueproviders.ConstantInt
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.LevelSimulatedReader
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.WorldGenLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType

object GiantPlasticTreeFoliagePlacerCard {
    val identifier = MirageFairy2024.identifier("giant_plastic_tree")
    private val codec: MapCodec<GiantPlasticTreeFoliagePlacer> = MapCodec.unit { GiantPlasticTreeFoliagePlacer }
    val type: FoliagePlacerType<GiantPlasticTreeFoliagePlacer> = FoliagePlacerType(codec)
}

object GiantPlasticTreeFoliagePlacer : FoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)) {
    private const val FOLIAGE_LAYER_COUNT = 2

    override fun type() = GiantPlasticTreeFoliagePlacerCard.type

    override fun createFoliage(
        // MIGRATION2612_0 ----- DELETE START ----- //
        level: LevelSimulatedReader,
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        level: WorldGenLevel,
        // MIGRATION2612_0 +++++ ADD END +++++ */
        blockSetter: FoliageSetter,
        random: RandomSource,
        config: TreeConfiguration,
        maxFreeTreeHeight: Int,
        attachment: FoliageAttachment,
        foliageHeight: Int,
        foliageRadius: Int,
        offset: Int,
    ) {
        (0..<FOLIAGE_LAYER_COUNT).forEach { localY ->
            // 上の段ほど半径が小さい円盤を積むのだ～🌱
            val range = foliageRadius + attachment.radiusOffset() - localY
            if (range > 0) {
                // 幹に対する方角の情報が一切渡らないので、回転対称な形しか作れないのだぁ…🌧️
                placeLeavesRow(
                    level,
                    blockSetter,
                    random,
                    config,
                    attachment.pos(),
                    range,
                    offset + localY,
                    attachment.doubleTrunk(),
                )
            }
        }
    }

    override fun foliageHeight(random: RandomSource, height: Int, config: TreeConfiguration) = FOLIAGE_LAYER_COUNT - 1

    override fun shouldSkipLocation(random: RandomSource, localX: Int, localY: Int, localZ: Int, range: Int, large: Boolean) = localX * localX + localZ * localZ > range * range
}
