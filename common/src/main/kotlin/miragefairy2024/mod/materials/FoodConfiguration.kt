package miragefairy2024.mod.materials

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.component.Consumable
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect

class FoodConfiguration(val isDrink: Boolean = false) {
    val foodPropertiesConfigurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
    val consumableConfigurations = mutableListOf<suspend (Consumable.Builder) -> Consumable.Builder>()
}

private fun FoodConfiguration.food(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also {
    it.foodPropertiesConfigurations += configuration
}

private fun FoodConfiguration.consumable(configuration: suspend (Consumable.Builder) -> Consumable.Builder) = this.also {
    it.consumableConfigurations += configuration
}

fun FoodConfiguration.nutrition(nutrition: Int, saturationModifier: Float) = this.food { it.nutrition(nutrition).saturationModifier(saturationModifier) }

fun FoodConfiguration.fast() = this.consumable { it.consumeSeconds(0.8F) }

fun FoodConfiguration.alwaysEdible() = this.food { it.alwaysEdible() }

fun FoodConfiguration.effect(probability: Float, effect: suspend () -> MobEffectInstance) = this.consumable { it.onConsume(ApplyStatusEffectsConsumeEffect(effect(), probability)) }
