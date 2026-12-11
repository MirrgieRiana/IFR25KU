package miragefairy2024.mod.materials

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.food.FoodProperties
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.Consumable
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect
// MIGRATION2612_0 +++++ ADD END +++++ */

class FoodConfiguration(val isDrink: Boolean = false) {
    val foodPropertiesConfigurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val consumableConfigurations = mutableListOf<suspend (Consumable.Builder) -> Consumable.Builder>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

private fun FoodConfiguration.food(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also {
    it.foodPropertiesConfigurations += configuration
}
/* MIGRATION2612_0 +++++ ADD START +++++ //

private fun FoodConfiguration.consumable(configuration: suspend (Consumable.Builder) -> Consumable.Builder) = this.also {
    it.consumableConfigurations += configuration
}
// MIGRATION2612_0 +++++ ADD END +++++ */

fun FoodConfiguration.nutrition(nutrition: Int, saturationModifier: Float) = this.food { it.nutrition(nutrition).saturationModifier(saturationModifier) }

// MIGRATION2612_0 ----- DELETE START ----- //
fun FoodConfiguration.fast() = this.food { it.fast() }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun FoodConfiguration.fast() = this.consumable { it.consumeSeconds(0.8F) }
// MIGRATION2612_0 +++++ ADD END +++++ */

fun FoodConfiguration.alwaysEdible() = this.food { it.alwaysEdible() }

// MIGRATION2612_0 ----- DELETE START ----- //
fun FoodConfiguration.effect(probability: Float, effect: suspend () -> MobEffectInstance) = this.food { it.effect(effect(), probability) }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun FoodConfiguration.effect(probability: Float, effect: suspend () -> MobEffectInstance) = this.consumable { it.onConsume(ApplyStatusEffectsConsumeEffect(effect(), probability)) }
// MIGRATION2612_0 +++++ ADD END +++++ */
