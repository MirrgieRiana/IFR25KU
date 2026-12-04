package miragefairy2024.util

import net.minecraft.world.InteractionResult

fun immediateSuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.CONSUME

// MIGRATION2612_0 ----- DELETE START ----- //
fun lazySuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = InteractionResult.SUCCESS
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun lazySuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER
// MIGRATION2612_0 +++++ ADD END +++++ */
