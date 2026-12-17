package miragefairy2024.fabric

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.util.CustomIngredient as CommonIngredient
import miragefairy2024.util.CustomIngredientType
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier

import net.minecraft.world.item.Item
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import java.util.Optional
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

fun <T : CommonIngredient> registerFabricIngredient(type: CustomIngredientType<T>): (T) -> Ingredient {
    val serializer: CustomIngredientSerializer<FabricIngredient<T>> = object : CustomIngredientSerializer<FabricIngredient<T>> {
        override fun getIdentifier() = type.identifier

        private val mapCodec: MapCodec<FabricIngredient<T>> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                type.codec.forGetter { it.value },
                // MIGRATION2612_0 ----- DELETE START ----- //
                Identifier.CODEC.optionalFieldOf("type").forGetter { Optional.of(type.identifier) },
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Identifier.CODEC.optionalFieldOf("neoforge:ingredient_type").forGetter { Optional.of(type.identifier) },
                // MIGRATION2612_0 +++++ ADD END +++++ */
            ).apply(instance) { value, _ -> FabricIngredient(value, this) }
        }
        private val networkCodec: StreamCodec<RegistryFriendlyByteBuf, FabricIngredient<T>> = type.streamCodec.map({ FabricIngredient(it, this) }, { it.value })

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun getCodec(allowEmpty: Boolean) = mapCodec
        override fun getPacketCodec() = networkCodec
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun getCodec() = mapCodec
        override fun getStreamCodec() = networkCodec
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    CustomIngredientSerializer.register(serializer)
    return { FabricIngredient(it, serializer).toVanilla() }
}

private class FabricIngredient<T : CommonIngredient>(val value: T, private val serializer: CustomIngredientSerializer<FabricIngredient<T>>) : CustomIngredient {
    override fun test(stack: ItemStack) = value.test(stack)
    override fun requiresTesting() = true
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks() = value.getMatchingStacks()
    // MIGRATION2612_0 ----- DELETE END ----- //
    override fun getSerializer() = serializer
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = value.items()
    override fun display(): SlotDisplay = value.display()
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
