package miragefairy2024.mod.magicplant

import miragefairy2024.MirageFairy2024
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.fabricmc.fabric.api.event.registry.RegistryAttribute
import net.minecraft.core.Registry
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

// api

val traitEffectKeyRegistryKey: ResourceKey<Registry<TraitEffectKey<*>>> = ResourceKey.createRegistryKey(MirageFairy2024.identifier("trait_effect_key"))
// MIGRATION2612_0 ----- DELETE START ----- //
val traitEffectKeyRegistry: Registry<TraitEffectKey<*>> = FabricRegistryBuilder.createSimple(traitEffectKeyRegistryKey).attribute(RegistryAttribute.SYNCED).buildAndRegister()
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
val traitEffectKeyRegistry: Registry<TraitEffectKey<*>> = FabricRegistryBuilder.create(traitEffectKeyRegistryKey).attribute(RegistryAttribute.SYNCED).buildAndRegister()
// MIGRATION2612_0 +++++ ADD END +++++ */

abstract class TraitEffectKey<T : Any> {

    abstract val emoji: Component

    abstract val name: Component

    abstract val sortValue: Double

    abstract val color: Int

    abstract fun getValue(power: Double): T

    abstract fun renderValue(value: T): Component

    /** 画面に表示されている数値を合計するための関数なのだ～🌱 */
    abstract fun plus(a: T, b: T): T

    abstract fun getDefaultValue(): T

}


// util

fun TraitEffectKey<*>.getIdentifier() = traitEffectKeyRegistry.getKey(this)!!
// MIGRATION2612_0 ----- DELETE START ----- //
fun Identifier.toTraitEffectKey() = traitEffectKeyRegistry.get(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Identifier.toTraitEffectKey() = traitEffectKeyRegistry.getValue(this)
// MIGRATION2612_0 +++++ ADD END +++++ */
val TraitEffectKey<*>.style: Style get() = Style.EMPTY.withColor(this.color)
