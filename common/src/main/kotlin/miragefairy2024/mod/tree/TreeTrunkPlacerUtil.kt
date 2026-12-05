package miragefairy2024.mod.tree

import miragefairy2024.util.isNotIn
import net.minecraft.core.BlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.world.level.WorldGenLevel
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import java.util.function.BiConsumer

// 置換可能なブロックだけを対象にして、石化した樹脂のような地面を保持するのだ～🌱
fun setGroundAt(level: WorldGenLevel, blockSetter: BiConsumer<BlockPos, BlockState>, random: RandomSource, pos: BlockPos, config: TreeConfiguration) {
    if (level.isStateAtPosition(pos) { it.canBeReplaced() && it isNotIn BlockTags.CANNOT_REPLACE_BELOW_TREE_TRUNK }) {
        val state = config.belowTrunkProvider.getOptionalState(level, random, pos) ?: return
        blockSetter.accept(pos, state)
    }
}
