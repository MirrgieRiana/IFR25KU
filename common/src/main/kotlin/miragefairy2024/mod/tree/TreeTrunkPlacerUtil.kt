package miragefairy2024.mod.tree

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.isNotIn
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.BlockPos
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.tags.BlockTags
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.RandomSource
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.LevelSimulatedReader
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.WorldGenLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import java.util.function.BiConsumer

// MIGRATION2612_0 ----- DELETE START ----- //
// バニラの TrunkPlacer.setDirtAt は、土でない地面を常に土へ置き換えるから、石化した樹脂のような地面を壊してしまうのだ～🌱
// 代わりに、置換可能なブロックだけを対象にすることで、幹が空中から始まる場合だけを埋めるのだ～🌱
fun setGroundAt(level: LevelSimulatedReader, blockSetter: BiConsumer<BlockPos, BlockState>, random: RandomSource, pos: BlockPos, config: TreeConfiguration) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
// 置換可能なブロックだけを対象にして、石化した樹脂のような地面を保持するのだ～🌱
fun setGroundAt(level: WorldGenLevel, blockSetter: BiConsumer<BlockPos, BlockState>, random: RandomSource, pos: BlockPos, config: TreeConfiguration) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    if (level.isStateAtPosition(pos) { it.canBeReplaced() }) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    if (level.isStateAtPosition(pos) { it.canBeReplaced() && it isNotIn BlockTags.CANNOT_REPLACE_BELOW_TREE_TRUNK }) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        blockSetter.accept(pos, config.dirtProvider.getState(random, pos))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val state = config.belowTrunkProvider.getOptionalState(level, random, pos) ?: return
        blockSetter.accept(pos, state)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
