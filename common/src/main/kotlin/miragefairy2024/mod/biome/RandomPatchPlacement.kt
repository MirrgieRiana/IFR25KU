package miragefairy2024.mod.biome

import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.RandomSource
import net.minecraft.world.level.levelgen.placement.PlacementContext
import net.minecraft.world.level.levelgen.placement.PlacementModifier
import net.minecraft.world.level.levelgen.placement.PlacementModifierType
import java.util.stream.IntStream
import java.util.stream.Stream

internal class RandomPatchPlacement(private val tries: Int, private val xzSpread: Int, private val ySpread: Int) : PlacementModifier() {
    companion object {
        private val codec = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("tries").forGetter(RandomPatchPlacement::tries),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("xz_spread").forGetter(RandomPatchPlacement::xzSpread),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("y_spread").forGetter(RandomPatchPlacement::ySpread),
            ).apply(instance, ::RandomPatchPlacement)
        }
        val TYPE = PlacementModifierType { codec }
    }

    override fun type() = TYPE

    override fun getPositions(context: PlacementContext, random: RandomSource, pos: BlockPos): Stream<BlockPos> {
        if (!context.level.ensureCanWrite(pos)) return Stream.empty()

        fun offset(spread: Int) = random.nextInt(spread + 1) - random.nextInt(spread + 1)

        // Feature による配置と候補座標の抽選が交互に同じ乱数を使うよう、座標は遅延生成するのだ～🌱
        return IntStream.range(0, tries).mapToObj {
            pos.offset(offset(xzSpread), offset(ySpread), offset(xzSpread))
        }
    }
}
