package miragefairy2024.util

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.tags.TagKey
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.context.ContextMap
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplayContext
// MIGRATION2612_0 +++++ ADD END +++++ */

data class IngredientStack(val ingredient: Ingredient, val count: Int) {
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

    fun getDisplayItemStacks(): List<ItemStack> {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val itemStacks: Array<ItemStack> = ingredient.items
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val itemStacks: List<ItemStack> = ingredient.display().resolveForStacks(ingredientDisplayContext)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        return itemStacks.map { it.copyWithCount(count) }
    }
}

/* MIGRATION2612_0 +++++ ADD START +++++ //
private val ingredientDisplayContext: ContextMap = ContextMap.Builder()
    .withParameter(SlotDisplayContext.REGISTRIES, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
    .create(SlotDisplayContext.CONTEXT)

// MIGRATION2612_0 +++++ ADD END +++++ */
fun IngredientStack(ingredient: Ingredient) = ingredient.toIngredientStack()

fun IngredientStack(itemStack: ItemStack, amount: Int = 1) = IngredientStack(itemStack.toIngredient(), amount)

fun Ingredient.toIngredientStack(amount: Int = 1) = IngredientStack(this, amount)

fun ItemStack.toIngredientStack(amount: Int = 1): IngredientStack {
    return IngredientStack(this, amount)
}

fun Item.toIngredientStack(amount: Int = 1) = this.toIngredient().toIngredientStack(amount)

fun TagKey<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val ingredient = this.toIngredient()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val ingredient: Ingredient = Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(this))
    // MIGRATION2612_0 +++++ ADD END +++++ */
    return IngredientStack(ingredient, amount)
}

@JvmName("toIngredientStackFromItems")
fun Iterable<Item>.toIngredientStack(amount: Int = 1): IngredientStack {
    val itemStacks = this.map { it.createItemStack() }.filter { it.isNotEmpty }
    return IngredientStack(itemStacks.toIngredient(), amount)
}
