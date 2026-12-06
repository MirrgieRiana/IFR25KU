package miragefairy2024.mod.tree.contents

import miragefairy2024.util.get
import miragefairy2024.util.lightProxy
import miragefairy2024.util.randomBoolean
import miragefairy2024.util.with
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty

// MIGRATION2612_0 ----- DELETE START ----- //
abstract class ChargeableLeavesBlock(settings: Properties) : LeavesBlock(settings) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
abstract class ChargeableLeavesBlock(leafParticleChance: Float, settings: Properties) : LeavesBlock(leafParticleChance, settings) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val CHARGED: BooleanProperty = BooleanProperty.create("charged")
    }

    init {
        registerDefaultState(defaultBlockState().with(CHARGED, true))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(CHARGED)
    }

    override fun isRandomlyTicking(state: BlockState) = super.isRandomlyTicking(state) || !state[CHARGED]

    @Suppress("OVERRIDE_DEPRECATION")
    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        super.randomTick(state, level, pos, random)
        if (level.getBlockState(pos) != state) return // 親クラスの処理で葉が枯れ落ちた場合はスルー
        if (!state[CHARGED]) {
            if (random.randomBoolean(15, level.lightProxy.getLightLevel(pos))) {
                level.setBlock(pos, state.with(CHARGED, true), UPDATE_CLIENTS)
            }
        }
    }
}
