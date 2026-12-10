package miragefairy2024.mod.materials

import net.minecraft.world.food.FoodProperties
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.Consumable
// MIGRATION2612_0 +++++ ADD END +++++ */

class FoodComponentCreator {
    val configurations = mutableListOf<suspend (FoodProperties.Builder) -> FoodProperties.Builder>()
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val consumableConfigurations = mutableListOf<suspend (Consumable.Builder) -> Consumable.Builder>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

fun FoodComponentCreator.configure(configuration: suspend (FoodProperties.Builder) -> FoodProperties.Builder) = this.also { it.configurations += configuration }
/* MIGRATION2612_0 +++++ ADD START +++++ //

fun FoodComponentCreator.configureConsumable(configuration: suspend (Consumable.Builder) -> Consumable.Builder) = this.also { it.consumableConfigurations += configuration }
// MIGRATION2612_0 +++++ ADD END +++++ */
