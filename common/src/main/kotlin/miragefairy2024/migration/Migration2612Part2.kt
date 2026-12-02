package miragefairy2024.migration

import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.state.BlockState

fun Player.displayClientMessage__MIGRATION2612_886_ReplaceMethod(message: Component, overlay: Boolean) = /* MIGRATION2612_886_ReplaceMethod if (overlay) this.sendOverlayMessage(message) else this.sendSystemMessage(message) */ this.displayClientMessage(message, overlay)

fun BlockState.isSolidRender__MIGRATION2612_886_ReplaceMethod(level: BlockGetter, pos: BlockPos): Boolean = /* MIGRATION2612_886_ReplaceMethod this.isSolidRender() */ this.isSolidRender(level, pos)
