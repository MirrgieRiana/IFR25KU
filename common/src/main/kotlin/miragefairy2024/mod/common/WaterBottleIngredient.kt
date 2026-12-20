package miragefairy2024.mod.common

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.CustomIngredient
import miragefairy2024.util.CustomIngredientType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.WATER_BOTTLE_ITEM_STACK_TEMPLATE
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.isIn
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.component.DataComponents
import net.minecraft.network.codec.StreamCodec
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.Item
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.alchemy.PotionContents
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.alchemy.Potions
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

object WaterBottleIngredient : CustomIngredient {
    val TYPE = CustomIngredientType(
        MirageFairy2024.identifier("water_bottle"),
        MapCodec.unit(WaterBottleIngredient),
        StreamCodec.unit(WaterBottleIngredient),
    )


    override fun test(stack: ItemStack): Boolean {
        if (stack isIn Items.POTION) {
            val potionContents = stack.get(DataComponents.POTION_CONTENTS) ?: return false
            if (potionContents isIn Potions.WATER) {
                return true
            }
        }
        return false
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = listOf(PotionContents.createItemStack(Items.POTION, Potions.WATER))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = Stream.of(Items.POTION.builtInRegistryHolder())
    override fun display(): SlotDisplay = SlotDisplay.ItemStackSlotDisplay(WATER_BOTTLE_ITEM_STACK_TEMPLATE)

    // MIGRATION2612_0 +++++ ADD END +++++ */
    fun toVanilla() = TYPE.toVanilla(this)
}
