package miragefairy2024.util

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

data class IngredientStack(val ingredient: Ingredient, val count: Int) {
    companion object {
        val CODEC: Codec<IngredientStack> = RecordCodecBuilder.create { instance ->
            instance.group(
                Ingredient.CODEC.fieldOf("Ingredient").forGetter { it.ingredient },
                Codec.INT.fieldOf("Amount").forGetter { it.count },
            ).apply(instance, ::IngredientStack)
        }
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, IngredientStack> = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC,
            { it.ingredient },
            ByteBufCodecs.VAR_INT,
            { it.count },
            ::IngredientStack,
        )
    }
}

fun IngredientStack(ingredient: Ingredient) = IngredientStack(ingredient, 1)
fun IngredientStack(itemStack: ItemStack, amount: Int = 1) = IngredientStack(itemStack.toIngredient(), amount)

fun Ingredient.toIngredientStack(amount: Int = 1) = IngredientStack(this, amount)
fun ItemStack.toIngredientStack(amount: Int = 1) = IngredientStack(this, amount)
fun Item.toIngredientStack(amount: Int = 1) = this.defaultInstance.toIngredientStack(amount)
fun TagKey<Item>.toIngredientStack(amount: Int = 1) = IngredientStack(this.toIngredient(), amount)

@JvmName("toIngredientStackFromItems")
fun Iterable<Item>.toIngredientStack(amount: Int = 1) = this.toIngredient().toIngredientStack(amount)

@JvmName("toIngredientStackFromItemStacks")
fun Iterable<ItemStack>.toIngredientStack(amount: Int = 1) = this.toIngredient().toIngredientStack(amount)

// MIGRATION2612_0 ----- DELETE START ----- //
fun IngredientStack.toItemStacks(): List<ItemStack> = this.ingredient.items.map { it.copyWithCount(this.count) }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun IngredientStack.toItemStacks(): List<ItemStack> {
    val customIngredient = this.ingredient.customIngredient
    if (customIngredient is MatchingStacksIngredient) {
        return customIngredient.getMatchingStacks().map { it.copyWithCount(this.count) }
    }
    val itemStacks: Stream<ItemStack> = this.ingredient.items().map { ItemStack(it, this.count) }
    return if (customIngredient != null) itemStacks.filter { customIngredient.test(it) }.toList() else itemStacks.toList()
}
// MIGRATION2612_0 +++++ ADD END +++++ */
