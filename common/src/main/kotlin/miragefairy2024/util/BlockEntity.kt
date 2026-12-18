package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.platformProxy
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

fun <E : BlockEntity> BlockEntityType(
    creator: (BlockPos, BlockState) -> E,
    blocks: Set<Block>,
): BlockEntityType<E> {
    // MIGRATION2612_0 ----- DELETE START ----- //
    return BlockEntityType.Builder.of({ pos, state -> creator(pos, state) }, *blocks.toTypedArray()).build(null)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    return platformProxy!!.createBlockEntityType(creator, blocks)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

fun <A : BlockEntity, E : BlockEntity> checkType(
    actualType: BlockEntityType<A>,
    expectedType: BlockEntityType<E>,
    ticker: BlockEntityTicker<E>,
): BlockEntityTicker<A>? {
    return if (actualType === expectedType) {
        @Suppress("UNCHECKED_CAST")
        ticker as BlockEntityTicker<A>
    } else {
        null
    }
}
