package miragefairy2024.util

import net.minecraft.world.InteractionResult

fun immediateSuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.CONSUME

fun lazySuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER
