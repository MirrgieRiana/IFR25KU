package miragefairy2024.mod.common

import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.util.hasSameItemAndComponents
import miragefairy2024.util.isNotEmpty
import miragefairy2024.util.list
import miragefairy2024.util.validateNonEmptyList
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
import net.minecraft.core.Holder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream

class ItemStackIngredient(itemStacks: List<ItemStack>) : CustomIngredient {
    companion object {
        val ID = MirageFairy2024.identifier("item_stack")
        val SERIALIZER = object : CustomIngredientSerializer<ItemStackIngredient> {
            private val itemStackCodec = ItemStack.CODEC.validate { itemStack ->
                if (itemStack.count != 1) return@validate DataResult.error { "Ingredient candidate stacks must have a count of 1." }
                DataResult.success(itemStack)
            }
            private val codec = itemStackCodec.listOf().validateNonEmptyList().fieldOf("stacks").xmap(::ItemStackIngredient, ItemStackIngredient::itemStacksCache)
            private val streamCodec = ItemStack.STREAM_CODEC.list().map(::ItemStackIngredient, ItemStackIngredient::itemStacksCache)

            override fun getIdentifier() = ID
            override fun getCodec(): MapCodec<ItemStackIngredient> = codec
            override fun getStreamCodec(): StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> = streamCodec
        }
    }

    private val itemStacksCache = itemStacks.map {
        require(it.count == 1) { "Ingredient candidate stacks must have a count of 1." }
        it.copy()
    }

    init {
        require(itemStacksCache.isNotEmpty()) { "Ingredient must have at least one candidate stack." }
    }

    override fun requiresTesting() = true

    override fun test(stack: ItemStack) = stack.isNotEmpty && itemStacksCache.any { it hasSameItemAndComponents stack }

    override fun items(): Stream<Holder<Item>> = itemStacksCache.stream().map<Holder<Item>> { it.item.builtInRegistryHolder() }.distinct()
    override fun display(): SlotDisplay = SlotDisplay.Composite(itemStacksCache.map { SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(it)) })
    override fun getSerializer() = SERIALIZER
}
