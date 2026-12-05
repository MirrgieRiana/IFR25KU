package miragefairy2024.util

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Item

/** レジストリに登録する前に呼び出すことはできません。 */
fun Item.getIdentifier() = BuiltInRegistries.ITEM.getKey(this)

fun Identifier.toItem(): Item = BuiltInRegistries.ITEM.getValue(this)
fun Identifier.itemProperties() = Item.Properties().setId(Registries.ITEM with this)
