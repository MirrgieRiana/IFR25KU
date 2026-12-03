package miragefairy2024.util

import net.minecraft.world.InteractionResult

fun successInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER
