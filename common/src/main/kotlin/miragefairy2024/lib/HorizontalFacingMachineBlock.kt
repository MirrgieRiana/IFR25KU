package miragefairy2024.lib

import miragefairy2024.util.checkType
import miragefairy2024.util.getOrNull
import miragefairy2024.util.immediateSuccessInteractionResultOf
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.isNotIn
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.withId
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory as ExtendedMenuProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult

// MIGRATION2612_0 ----- DELETE START ----- //
abstract class HorizontalFacingMachineBlock(private val card: MachineCard<*, *, *>) : SimpleHorizontalFacingBlock(card.createBlockSettings()), EntityBlock {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
abstract class HorizontalFacingMachineBlock(private val card: MachineCard<*, *, *>) : SimpleHorizontalFacingBlock(card.createBlockSettings().withId(card.identifier)), EntityBlock {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        fun getActualSide(blockState: BlockState, side: Direction): Direction {
            return when (side) {
                Direction.UP, Direction.DOWN -> side

                else -> {
                    val direction = blockState.getOrNull(FACING) ?: Direction.NORTH
                    Direction.from2DDataValue((side.get2DDataValue() - direction.get2DDataValue() + 4) % 4)
                }
            }
        }
    }

    // Block Entity

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = card.blockEntityAccessor.create(pos, state)

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun triggerEvent(state: BlockState, level: Level, pos: BlockPos, type: Int, data: Int): Boolean {
        super.triggerEvent(state, level, pos, type, data)
        val blockEntity = level.getBlockEntity(pos) ?: return false
        return blockEntity.triggerEvent(type, data)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, moved: Boolean) {
        if (state isNotIn newState.block) {
            card.blockEntityAccessor.castOrNull(level.getBlockEntity(pos))?.dropItems()
            super.onRemove(state, level, pos, newState, moved)
        }
    }

    // MIGRATION2612_0 ----- DELETE END ----- //

    // Move

    override fun <T : BlockEntity> getTicker(level: Level, state: BlockState, type: BlockEntityType<T>): BlockEntityTicker<T>? {
        return if (level.isClientSide()) {
            checkType(type, card.blockEntityType()) { level2, pos, state2, blockEntity ->
                blockEntity.clientTick(level2, pos, state2)
            }
        } else {
            checkType(type, card.blockEntityType()) { level2, pos, state2, blockEntity ->
                blockEntity.serverTick(level2, pos, state2)
            }
        }
    }


    // Gui

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getMenuProvider(state: BlockState, level: Level, pos: BlockPos) = level.getBlockEntity(pos) as? MenuProvider

    @Suppress("OVERRIDE_DEPRECATION")
    override fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
        openMenu(level, pos, player)
        return immediateSuccessInteractionResultOf(level.isClientSide())
    }

    protected fun openMenu(level: Level, pos: BlockPos, player: Player) {
        if (level.isClientSide()) return
        val blockEntity = card.blockEntityAccessor.castOrNull(level.getBlockEntity(pos)) ?: return
        player.openMenu(object : ExtendedMenuProvider<Unit> {
            override fun createMenu(syncId: Int, playerInventory: Inventory, player: Player) = blockEntity.createMenu(syncId, playerInventory, player)
            override fun getDisplayName() = blockEntity.displayName
            override fun getScreenOpeningData(player: ServerPlayer) = Unit
        })
        player.awardStat(Stats.ITEM_USED.get(this.asItem()))
    }

}
