package miragefairy2024.mod.materials

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.food.FoodProperties

class FoodConfiguration {
    val foodPropertiesConfigurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
}

private fun FoodConfiguration.food(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also {
    it.foodPropertiesConfigurations += configuration
}

fun FoodConfiguration.nutrition(nutrition: Int, saturationModifier: Float) = this.food { it.nutrition(nutrition).saturationModifier(saturationModifier) }

fun FoodConfiguration.fast() = this.food { it.fast() }

fun FoodConfiguration.alwaysEdible() = this.food { it.alwaysEdible() }

fun FoodConfiguration.effect(probability: Float, effect: suspend () -> MobEffectInstance) = this.food { it.effect(effect(), probability) }
