package miragefairy2024.util

import com.mojang.serialization.MapCodec
import miragefairy2024.ModContext
import miragefairy2024.platformProxy
import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import java.util.stream.Stream

fun Item.toIngredient(): Ingredient = Ingredient.of(this)
fun ItemStack.toIngredient(): Ingredient = Ingredient.of(this)
// MIGRATION2612_0 ----- DELETE START ----- //
fun TagKey<Item>.toIngredient(): Ingredient = Ingredient.of(this)
fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(items.getOrThrow(this))
// MIGRATION2612_0 +++++ ADD END +++++ */

@JvmName("toIngredientFromItems")
fun Iterable<Item>.toIngredient(): Ingredient = Ingredient.of(*this.toList().toTypedArray())

@JvmName("toIngredientFromItemStacks")
fun Iterable<ItemStack>.toIngredient(): Ingredient = Ingredient.of(*this.toList().toTypedArray())

interface CustomIngredient {
    fun test(stack: ItemStack): Boolean
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun getMatchingStacks(): List<ItemStack>
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun items(): Stream<Holder<Item>>

    fun display(): SlotDisplay
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

class CustomIngredientType<T : CustomIngredient>(
    val identifier: Identifier,
    val codec: MapCodec<T>,
    val streamCodec: StreamCodec<RegistryFriendlyByteBuf, T>,
) {
    private lateinit var factory: (T) -> Ingredient

    context(_: ModContext)
    fun register() {
        factory = platformProxy!!.registerIngredient(this)
    }

    fun toVanilla(value: T) = factory(value)
}
