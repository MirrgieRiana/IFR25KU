package miragefairy2024.mod.tree.contents

import miragefairy2024.util.get
import miragefairy2024.util.isNotIn
import miragefairy2024.util.with
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.ItemInteractionResult
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.entity.LivingEntity
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult

@Suppress("OVERRIDE_DEPRECATION")
abstract class IncisableLogBlock(settings: Properties) : RotatedPillarBlock(settings) {
    protected abstract fun getIncisedLogBlock(): Block

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun useItemOn(stack: ItemStack, state: BlockState, level: Level, pos: BlockPos, player: Player, hand: InteractionHand, hitResult: BlockHitResult): ItemInteractionResult {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun useItemOn(stack: ItemStack, state: BlockState, level: Level, pos: BlockPos, player: Player, hand: InteractionHand, hitResult: BlockHitResult): InteractionResult {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (state[AXIS] != Direction.Axis.Y) @Suppress("DEPRECATION") return super.useItemOn(stack, state, level, pos, player, hand, hitResult) // 縦方向でなければスルー
        if (stack isNotIn ItemTags.SWORDS) @Suppress("DEPRECATION") return super.useItemOn(stack, state, level, pos, player, hand, hitResult) // 剣でなければスルー
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (level.isClientSide()) return InteractionResult.SUCCESS
        // MIGRATION2612_0 +++++ ADD END +++++ */
        val direction = if (hitResult.direction.axis === Direction.Axis.Y) player.direction.opposite else hitResult.direction

        // 加工
        // MIGRATION2612_0 ----- DELETE START ----- //
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        stack.hurtAndBreak(1, player, hand.asEquipmentSlot())
        // MIGRATION2612_0 +++++ ADD END +++++ */
        level.setBlock(pos, getIncisedLogBlock().defaultBlockState().with(HorizontalDirectionalBlock.FACING, direction), UPDATE_ALL or UPDATE_IMMEDIATE)
        level.gameEvent(player, GameEvent.SHEAR, pos)
        player.awardStat(Stats.ITEM_USED.get(stack.item))

        // エフェクト
        level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F)

        // MIGRATION2612_0 ----- DELETE START ----- //
        return ItemInteractionResult.CONSUME
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return InteractionResult.CONSUME
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
