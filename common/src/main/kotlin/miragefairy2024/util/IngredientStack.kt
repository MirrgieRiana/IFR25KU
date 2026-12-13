package miragefairy2024.util

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.tags.TagKey
import net.minecraft.util.context.ContextKeySet
import net.minecraft.util.context.ContextMap
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient

data class IngredientStack(val ingredient: Ingredient, val count: Int, val getDisplayItemStacks: () -> List<ItemStack>) {
    companion object {
        val CODEC: Codec<IngredientStack> = RecordCodecBuilder.create { instance ->
            instance.group(
                Ingredient.CODEC.fieldOf("Ingredient").forGetter { it.ingredient },
                Codec.INT.fieldOf("Amount").forGetter { it.count },
            ).apply(instance, Ingredient::toIngredientStack)
        }
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, IngredientStack> = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC,
            { it.ingredient },
            ByteBufCodecs.VAR_INT,
            { it.count },
            Ingredient::toIngredientStack,
        )
    }
}

private val emptyDisplayContext = ContextMap.Builder().create(ContextKeySet.Builder().build())

fun Ingredient.toIngredientStack(amount: Int = 1): IngredientStack {
    return IngredientStack(this, amount) {
        val customIngredient = this.customIngredient
        if (customIngredient != null) {
            customIngredient.display().resolveForStacks(emptyDisplayContext).map { it.copyWithCount(amount) }
        } else {
            this.items().map { ItemStack(it, amount) }.toList()
        }
    }
}

fun IngredientStack(itemStack: ItemStack, amount: Int = 1): IngredientStack {
    val itemStacks = listOf(itemStack).filter { it.isNotEmpty }
    return IngredientStack(itemStack.toIngredient(), amount) { itemStacks.map { it.copyWithCount(amount) } }
}

fun ItemStack.toIngredientStack(amount: Int = 1): IngredientStack {
    return IngredientStack(this, amount)
}

fun Item.toIngredientStack(amount: Int = 1): IngredientStack {
    return IngredientStack(this.toIngredient(), amount) {
        val itemStack: ItemStack = this.defaultInstance
        if (itemStack.isEmpty) emptyList() else listOf(itemStack.copyWithCount(amount))
    }
}

fun TagKey<Item>.toIngredientStack(items: HolderGetter<Item>, amount: Int = 1): IngredientStack {
    val holders: HolderSet.Named<Item> = items.getOrThrow(this)
    return IngredientStack(Ingredient.of(holders), amount) { holders.map { it.value().createItemStack(amount) } }
}

@JvmName("toIngredientStackFromItems")
fun Iterable<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    val items = this.filter { it != Items.AIR }
    return IngredientStack(items.toIngredient(), amount) { items.map { it.createItemStack().copyWithCount(amount) } }
}

@JvmName("toIngredientStackFromItemStacks")
fun Iterable<ItemStack>.toIngredientStack(amount: Int = 1): IngredientStack {
    val itemStacks = this.filter { it.isNotEmpty }
    return IngredientStack(itemStacks.toIngredient(), amount) { itemStacks.map { it.copyWithCount(amount) } }
}
