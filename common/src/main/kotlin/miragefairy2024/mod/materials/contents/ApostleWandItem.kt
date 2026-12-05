package miragefairy2024.mod.materials.contents

import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate

class ApostleWandItem(settings: Properties) : Item(settings) {
    override fun getCraftingRemainder(stack: ItemStack) = ItemStackTemplate(stack.item)
}
