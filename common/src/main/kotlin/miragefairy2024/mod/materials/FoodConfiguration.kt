package miragefairy2024.mod.materials

import net.minecraft.world.food.FoodProperties

class FoodConfiguration {
    val foodPropertiesConfigurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
}

fun FoodConfiguration.food(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also {
    it.foodPropertiesConfigurations += configuration
}
