package miragefairy2024.util

import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.EntityType

/** レジストリに登録する前に呼び出すことはできません。 */
fun EntityType<*>.getIdentifier() = BuiltInRegistries.ENTITY_TYPE.getKey(this)

// MIGRATION2612_0 ----- DELETE START ----- //
fun Identifier.toEntityType(): EntityType<*> = BuiltInRegistries.ENTITY_TYPE.get(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Identifier.toEntityType(): EntityType<*> = BuiltInRegistries.ENTITY_TYPE.getValue(this)
// MIGRATION2612_0 +++++ ADD END +++++ */
