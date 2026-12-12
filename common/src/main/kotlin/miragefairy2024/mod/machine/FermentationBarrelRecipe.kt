package miragefairy2024.mod.machine

import miragefairy2024.MirageFairy2024
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */

object FermentationBarrelRecipeCard : SimpleMachineRecipeCard<FermentationBarrelRecipe>() {
    override val identifier = MirageFairy2024.identifier("fermentation_barrel")
    override fun getIcon() = FermentationBarrelCard.item().createItemStack()
    override val recipeClass = FermentationBarrelRecipe::class.java
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStack>, duration: Int): FermentationBarrelRecipe {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStackTemplate>, duration: Int): FermentationBarrelRecipe {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return FermentationBarrelRecipe(this, group, inputs, outputs, duration)
    }
}

class FermentationBarrelRecipe(
    card: FermentationBarrelRecipeCard,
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
