package miragefairy2024.mod.common

import com.mojang.serialization.DataResult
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
    companion object {
        private const val STACK_COUNT_ERROR = "Ingredient candidate stacks must have a count of 1."

        val ID = MirageFairy2024.identifier("item_stack")
        val SERIALIZER = object : CustomIngredientSerializer<ItemStackIngredient> {
            private val itemStackCodec = ItemStack.CODEC.validate { itemStack ->
                if (itemStack.count == 1) DataResult.success(itemStack) else DataResult.error { STACK_COUNT_ERROR }
            }
            private val allowEmptyCodec = itemStackCodec.listOf().fieldOf("stacks").xmap(::ItemStackIngredient, ItemStackIngredient::itemStacksCache)
            private val nonEmptyCodec = allowEmptyCodec.validate { ingredient ->
                if (ingredient.itemStacksCache.isNotEmpty()) DataResult.success(ingredient) else DataResult.error { "Ingredient must have at least one candidate stack." }
            }
            private val streamCodec = ItemStack.STREAM_CODEC.list().map(::ItemStackIngredient, ItemStackIngredient::itemStacksCache)

            override fun getIdentifier() = ID
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun getCodec(allowEmpty: Boolean): MapCodec<ItemStackIngredient> = if (allowEmpty) allowEmptyCodec else nonEmptyCodec
            override fun getPacketCodec(): StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> = streamCodec
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun getCodec(): MapCodec<ItemStackIngredient> = nonEmptyCodec
            override fun getStreamCodec(): StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> = streamCodec
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    private val itemStacksCache = itemStacks.filter { it.isNotEmpty }.map {
        require(it.count == 1) { STACK_COUNT_ERROR }
        it.copy()
    }

    override fun requiresTesting() = true

    override fun test(stack: ItemStack) = stack.isNotEmpty && itemStacksCache.any { it hasSameItemAndComponents stack }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = itemStacksCache.map { it.copy() }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = itemStacksCache.stream().map<Holder<Item>> { it.item.builtInRegistryHolder() }.distinct()
    override fun display(): SlotDisplay = SlotDisplay.Composite(itemStacksCache.map { SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(it)) })
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getSerializer() = SERIALIZER
}
