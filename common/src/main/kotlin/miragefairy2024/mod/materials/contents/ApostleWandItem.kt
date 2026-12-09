package miragefairy2024.mod.materials.contents

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */

class ApostleWandItem(settings: Properties) : Item(settings) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun hasCraftingRemainingItem() = true
    override fun getRecipeRemainder(stack: ItemStack) = stack.item.createItemStack()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getCraftingRemainder(stack: ItemStack) = ItemStackTemplate(stack.item)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
