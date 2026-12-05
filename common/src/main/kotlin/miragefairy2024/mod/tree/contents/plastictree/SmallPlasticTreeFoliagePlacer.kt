package miragefairy2024.mod.tree.contents.plastictree

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import net.minecraft.util.RandomSource
import net.minecraft.util.valueproviders.IntProvider
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.valueproviders.IntProviders
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.LevelSimulatedReader
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.WorldGenLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType

object SmallPlasticTreeFoliagePlacerCard {
    val identifier = MirageFairy2024.identifier("small_plastic_tree")
    private val codec: MapCodec<SmallPlasticTreeFoliagePlacer> = RecordCodecBuilder.mapCodec { instance ->
        instance.group(
            // MIGRATION2612_0 ----- DELETE START ----- //
            IntProvider.codec(0, 16).fieldOf("radius").forGetter { it.radiusProvider },
            IntProvider.codec(0, 16).fieldOf("offset").forGetter { it.offsetProvider },
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            IntProviders.codec(0, 16).fieldOf("radius").forGetter { it.radiusProvider },
            IntProviders.codec(0, 16).fieldOf("offset").forGetter { it.offsetProvider },
            // MIGRATION2612_0 +++++ ADD END +++++ */
            Codec.intRange(0, 16).fieldOf("height").forGetter { it.height },
        ).apply(instance, ::SmallPlasticTreeFoliagePlacer)
    }
    val type: FoliagePlacerType<SmallPlasticTreeFoliagePlacer> = FoliagePlacerType(codec)
}

class SmallPlasticTreeFoliagePlacer(radius: IntProvider, offset: IntProvider, val height: Int) : FoliagePlacer(radius, offset) {
    val radiusProvider: IntProvider get() = this.radius
    val offsetProvider: IntProvider get() = this.offset

    override fun type() = SmallPlasticTreeFoliagePlacerCard.type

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
        (0..foliageHeight).forEach { localY ->
            placeLeavesRow(
                level,
                blockSetter,
                random,
                config,
                attachment.pos(),
                foliageRadius + attachment.radiusOffset(),
                offset + localY,
                attachment.doubleTrunk(),
            )
        }
    }

    override fun foliageHeight(random: RandomSource, height: Int, config: TreeConfiguration) = this.height

    override fun shouldSkipLocation(random: RandomSource, localX: Int, localY: Int, localZ: Int, range: Int, large: Boolean) = false
}
