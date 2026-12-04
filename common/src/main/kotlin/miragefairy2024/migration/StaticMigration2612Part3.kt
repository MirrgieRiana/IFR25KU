package miragefairy2024.migration

import net.minecraft.core.Holder
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffects

object MobEffects__MIGRATION2612_893_Static {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val CONFUSION__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.CONFUSION
    val DAMAGE_BOOST__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.DAMAGE_BOOST
    val DAMAGE_RESISTANCE__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.DAMAGE_RESISTANCE
    val DIG_SPEED__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.DIG_SPEED
    val HARM__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.HARM
    val JUMP__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.JUMP
    val MOVEMENT_SLOWDOWN__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.MOVEMENT_SLOWDOWN
    val MOVEMENT_SPEED__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.MOVEMENT_SPEED
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val CONFUSION__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.NAUSEA
    val DAMAGE_BOOST__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.STRENGTH
    val DAMAGE_RESISTANCE__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.RESISTANCE
    val DIG_SPEED__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.HASTE
    val HARM__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.INSTANT_DAMAGE
    val JUMP__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.JUMP_BOOST
    val MOVEMENT_SLOWDOWN__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.SLOWNESS
    val MOVEMENT_SPEED__MIGRATION2612_893_ReplaceField: Holder<MobEffect> get() = MobEffects.SPEED
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
