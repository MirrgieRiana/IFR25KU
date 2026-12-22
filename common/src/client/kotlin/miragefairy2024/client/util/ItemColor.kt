package miragefairy2024.client.util
/* MIGRATION2612_0 +++++ ADD START +++++ //

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import miragefairy2024.ItemColorProvider
import miragefairy2024.MirageFairy2024
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.model.geometry.QuadCollection
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

private val itemColorProviders = mutableMapOf<Identifier, ItemColorProvider>()

fun registerItemTintSources(register: (Identifier, MapCodec<out ItemTintSource>) -> Unit) {
    register(MirageFairy2024.identifier("registered_item_tint"), RegisteredItemTint.MAP_CODEC)
}

fun registerItemTintProvider(item: Item, provider: ItemColorProvider) {
    itemColorProviders[BuiltInRegistries.ITEM.getKey(item)] = provider
}

fun hasItemColorProvider(identifier: Identifier) = identifier in itemColorProviders

fun getItemTints(quads: QuadCollection, existingTints: List<ItemTintSource>): List<ItemTintSource> {
    val tintCount = (quads.getAll().maxOfOrNull { it.materialInfo().tintIndex() } ?: -1) + 1
    if (tintCount <= existingTints.size) return existingTints
    return existingTints + (existingTints.size until tintCount).map(::RegisteredItemTint)
}

private class RegisteredItemTint(private val index: Int) : ItemTintSource {
    companion object {
        val MAP_CODEC: MapCodec<RegisteredItemTint> = Codec.INT.fieldOf("index").xmap(::RegisteredItemTint, RegisteredItemTint::index)
    }

    override fun calculate(itemStack: ItemStack, level: ClientLevel?, owner: LivingEntity?) = itemColorProviders[BuiltInRegistries.ITEM.getKey(itemStack.item)]?.invoke(itemStack, index) ?: -1

    override fun type() = MAP_CODEC
}
// MIGRATION2612_0 +++++ ADD END +++++ */
