package miragefairy2024.util

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.EntityType

/** レジストリに登録する前に呼び出すことはできません。 */
fun EntityType<*>.getIdentifier() = BuiltInRegistries.ENTITY_TYPE.getKey(this)

fun Identifier.toEntityType(): EntityType<*> = BuiltInRegistries.ENTITY_TYPE.getValue(this)
