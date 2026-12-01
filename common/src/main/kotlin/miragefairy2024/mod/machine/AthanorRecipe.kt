package miragefairy2024.mod.machine

import miragefairy2024.MirageFairy2024
import miragefairy2024.util.createItemStack
import net.minecraft.world.item.ItemStackTemplate

object AthanorRecipeCard : SimpleMachineRecipeCard<AthanorRecipe>() {
    override val identifier = MirageFairy2024.identifier("athanor")
    override fun getIcon() = AthanorCard.item().createItemStack()
    override val recipeClass = AthanorRecipe::class.java
    override fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStackTemplate>, duration: Int): AthanorRecipe {
        return AthanorRecipe(this, group, inputs, outputs, duration)
    }
}

class AthanorRecipe(
    card: AthanorRecipeCard,
    group: String,
    inputs: List<Input>,
    outputs: List<ItemStackTemplate>,
    duration: Int,
) : SimpleMachineRecipe(
    card,
    group,
    inputs,
    outputs,
    duration,
)
