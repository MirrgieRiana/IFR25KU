package miragefairy2024.mod.machine

import miragefairy2024.MirageFairy2024
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */

object AthanorRecipeCard : SimpleMachineRecipeCard<AthanorRecipe>() {
    override val identifier = MirageFairy2024.identifier("athanor")
    override fun getIcon() = AthanorCard.item().createItemStack()
    override val recipeClass = AthanorRecipe::class.java
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStack>, duration: Int): AthanorRecipe {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStackTemplate>, duration: Int): AthanorRecipe {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return AthanorRecipe(this, group, inputs, outputs, duration)
    }
}

class AthanorRecipe(
    card: AthanorRecipeCard,
    group: String,
    inputs: List<Input>,
    // MIGRATION2612_0 ----- DELETE START ----- //
    outputs: List<ItemStack>,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    outputs: List<ItemStackTemplate>,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    duration: Int,
) : SimpleMachineRecipe(
    card,
    group,
    inputs,
    outputs,
    duration,
)
