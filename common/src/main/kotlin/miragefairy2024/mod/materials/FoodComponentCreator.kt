package miragefairy2024.mod.materials

import net.minecraft.world.food.FoodProperties

class FoodComponentCreator {
    val configurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
}

fun FoodComponentCreator.configure(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also { it.configurations += configuration }
