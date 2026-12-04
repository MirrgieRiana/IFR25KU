package miragefairy2024.util

import net.minecraft.world.InteractionResult

fun immediateSuccessInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.CONSUME

fun lazySuccessInteractionResultOf(isClientSide: Boolean): InteractionResult {
    if (isClientSide) return InteractionResult.SUCCESS
    // MIGRATION2612_0 ----- DELETE START ----- //
    return InteractionResult.SUCCESS
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    return InteractionResult.SUCCESS_SERVER
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
