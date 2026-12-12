package miragefairy2024.mod.common

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.hasSameItemAndComponents
import miragefairy2024.util.isNotEmpty
import miragefairy2024.util.list
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.Item
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

class ItemStackIngredient(itemStacks: List<ItemStack>) : CustomIngredient {
    private val itemStacks = itemStacks.filter { it.isNotEmpty }.map { it.copy() }

    companion object {
        val ID = MirageFairy2024.identifier("item_stack")
        val SERIALIZER = object : CustomIngredientSerializer<ItemStackIngredient> {
            private val codec = ItemStack.CODEC.listOf().fieldOf("stacks").xmap(::ItemStackIngredient, ItemStackIngredient::itemStacks)
            private val streamCodec = ItemStack.STREAM_CODEC.list().map(::ItemStackIngredient, ItemStackIngredient::itemStacks)

            override fun getIdentifier() = ID
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun getCodec(allowEmpty: Boolean): MapCodec<ItemStackIngredient> = codec
            override fun getPacketCodec(): StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> = streamCodec
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun getCodec(): MapCodec<ItemStackIngredient> = codec
            override fun getStreamCodec(): StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> = streamCodec
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun requiresTesting() = true

    override fun test(stack: ItemStack) = stack.isNotEmpty && itemStacks.any { it hasSameItemAndComponents stack }

    fun getDisplayItemStacks() = itemStacks.map { it.copy() }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = getDisplayItemStacks()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = itemStacks.stream().map<Holder<Item>> { it.item.builtInRegistryHolder() }.distinct()
    override fun display(): SlotDisplay = SlotDisplay.Composite(itemStacks.map { SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(it)) })
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getSerializer() = SERIALIZER
}
