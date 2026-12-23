package miragefairy2024.client.util
/* MIGRATION2612_0 +++++ ADD START +++++ //

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import miragefairy2024.ItemColorProvider
import miragefairy2024.MirageFairy2024
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

val itemColorProviders = mutableMapOf<Identifier, ItemColorProvider>()

fun registerItemTintSources(register: (Identifier, MapCodec<out ItemTintSource>) -> Unit) {
    register(MirageFairy2024.identifier("registered_item_tint"), RegisteredItemTint.MAP_CODEC)
}

private class RegisteredItemTint(private val index: Int) : ItemTintSource {
    companion object {
        val MAP_CODEC: MapCodec<RegisteredItemTint> = Codec.INT.fieldOf("index").xmap(::RegisteredItemTint, RegisteredItemTint::index)
    }

    override fun calculate(itemStack: ItemStack, level: ClientLevel?, owner: LivingEntity?) = itemColorProviders[BuiltInRegistries.ITEM.getKey(itemStack.item)]?.invoke(itemStack, index) ?: -1

    override fun type() = MAP_CODEC
}
// MIGRATION2612_0 +++++ ADD END +++++ */
