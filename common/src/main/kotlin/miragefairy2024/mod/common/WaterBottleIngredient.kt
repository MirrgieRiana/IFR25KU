package miragefairy2024.mod.common

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.MatchingStacksIngredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.WATER_BOTTLE_ITEM_STACK_TEMPLATE
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.isIn
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.component.DataComponents
import net.minecraft.network.RegistryFriendlyByteBuf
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

object WaterBottleIngredient : MatchingStacksIngredient {
    val ID = MirageFairy2024.identifier("water_bottle")
    val SERIALIZER = object : CustomIngredientSerializer<WaterBottleIngredient> {
        override fun getIdentifier() = ID
        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun getCodec(allowEmpty: Boolean): MapCodec<WaterBottleIngredient> = MapCodec.unit(WaterBottleIngredient)
        override fun getPacketCodec(): StreamCodec<RegistryFriendlyByteBuf, WaterBottleIngredient> = StreamCodec.unit(WaterBottleIngredient)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun getCodec(): MapCodec<WaterBottleIngredient> = MapCodec.unit(WaterBottleIngredient)
        override fun getStreamCodec(): StreamCodec<RegistryFriendlyByteBuf, WaterBottleIngredient> = StreamCodec.unit(WaterBottleIngredient)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun requiresTesting() = true

    override fun test(stack: ItemStack): Boolean {
        if (stack isIn Items.POTION) {
            val potionContents = stack.get(DataComponents.POTION_CONTENTS) ?: return false
            if (potionContents isIn Potions.WATER) {
                return true
            }
        }
        return false
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = Stream.of(Items.POTION.builtInRegistryHolder())

    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = listOf(PotionContents.createItemStack(Items.POTION, Potions.WATER))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getMatchingStacks() = listOf(WATER_BOTTLE_ITEM_STACK_TEMPLATE.create())

    override fun display(): SlotDisplay = SlotDisplay.ItemStackSlotDisplay(WATER_BOTTLE_ITEM_STACK_TEMPLATE)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getSerializer() = SERIALIZER
}
