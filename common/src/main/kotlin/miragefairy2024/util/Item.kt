package miragefairy2024.util

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.migration.get__MIGRATION2612_879_ReplaceMethod
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item

/** レジストリに登録する前に呼び出すことはできません。 */
fun Item.getIdentifier() = BuiltInRegistries.ITEM.getKey(this)

fun Identifier.toItem() = BuiltInRegistries.ITEM.get__MIGRATION2612_879_ReplaceMethod(this)

fun Identifier.itemProperties() = Item.Properties().setId(Registries.ITEM with this)
