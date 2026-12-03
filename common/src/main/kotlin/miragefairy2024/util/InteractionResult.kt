package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult

fun successInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER
// MIGRATION2612_0 +++++ ADD END +++++ */

fun successInteractionResultOf(isClientSide: Boolean): InteractionResult = if (isClientSide) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER
