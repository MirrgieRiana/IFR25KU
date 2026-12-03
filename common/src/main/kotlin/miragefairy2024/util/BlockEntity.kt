package miragefairy2024.util

import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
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
    return FabricBlockEntityTypeBuilder.create(creator, *blocks.toTypedArray()).build()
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
