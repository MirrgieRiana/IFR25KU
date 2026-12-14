package miragefairy2024.util

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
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

// TODO Minecraft 26.1.2 への移行時には、表示候補を受け取らないこのヘルパーは削除されるのだ～🌱
@Deprecated("Use the IngredientStack constructor with an explicit display item stack provider.")
fun IngredientStack(ingredient: Ingredient) = ingredient.toIngredientStack()

fun IngredientStack(itemStack: ItemStack, amount: Int = 1): IngredientStack {
    val itemStacks = listOf(itemStack).filter { it.isNotEmpty }
    return IngredientStack(itemStack.toIngredient(), amount) { itemStacks.map { it.copyWithCount(amount) } }
}

@Deprecated("Use the IngredientStack constructor with an explicit display item stack provider.")
fun Ingredient.toIngredientStack(amount: Int = 1): IngredientStack {
    return IngredientStack(this, amount) {
        // TODO 表示候補を別途受け取れるようになったら、Minecraft 26.1.2 で消える Ingredient からの表示候補の取得を削除するのだ～🌱
        this.items.map { it.copyWithCount(amount) }
    }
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

fun TagKey<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val items: HolderGetter<Item> = BuiltInRegistries.ITEM.asLookup()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val items: HolderGetter<Item> = BuiltInRegistries.ITEM
    // MIGRATION2612_0 +++++ ADD END +++++ */
    return IngredientStack(this.toIngredient(items), amount) { BuiltInRegistries.ITEM.getTagOrEmpty(this).map { it.value().createItemStack(amount) } }
}

@JvmName("toIngredientStackFromItems")
fun Iterable<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    val itemStacks = this.map { it.createItemStack() }.filter { it.isNotEmpty }
    return IngredientStack(itemStacks.toIngredient(), amount) { itemStacks.map { it.copyWithCount(amount) } }
}
