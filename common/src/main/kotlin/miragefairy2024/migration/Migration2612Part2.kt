package miragefairy2024.migration

import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player

fun Player.displayClientMessage__MIGRATION2612_886_ReplaceMethod(message: Component, overlay: Boolean) {
    if (overlay) this.sendOverlayMessage(message) else this.sendSystemMessage(message)
}
