package miragefairy2024.util

import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item

/** レジストリに登録する前に呼び出すことはできません。 */
fun Item.getIdentifier() = BuiltInRegistries.ITEM.getKey(this)

// MIGRATION2612_0 ----- DELETE START ----- //
fun Identifier.toItem(): Item = BuiltInRegistries.ITEM.get(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Identifier.toItem(): Item = BuiltInRegistries.ITEM.getValue(this)
// MIGRATION2612_0 +++++ ADD END +++++ */
/* MIGRATION2612_0 +++++ ADD START +++++ //

fun Identifier.itemProperties(): Item.Properties = Item.Properties().setId(Registries.ITEM with this)
// MIGRATION2612_0 +++++ ADD END +++++ */
