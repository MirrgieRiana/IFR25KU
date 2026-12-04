package miragefairy2024.migration

import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.state.BlockBehaviour
import java.util.Optional

fun ResourceKey<*>.location__MIGRATION2612_879_ReplaceMethod(): Identifier = /* MIGRATION2612_879_ReplaceMethod this.identifier() */ this.location()

// MIGRATION2612_0 ----- DELETE START ----- //
fun <T : Any> Registry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?) = this.get(identifier)

fun <T : Any> DefaultedRegistry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T = this.get(identifier)

fun <T : Any> Registry<T>.getHolder__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<T>): Optional<Holder.Reference<T>> = this.getHolder(key)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun <T : Any> Registry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?) = this.getValue(identifier)

fun <T : Any> DefaultedRegistry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T = this.getValue(identifier)

fun <T : Any> Registry<T>.getHolder__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<T>): Optional<Holder.Reference<T>> = this.get(key)
// MIGRATION2612_0 +++++ ADD END +++++ */

fun <T : Any> RegistryAccess.registryOrThrow__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<out Registry<out T>>): Registry<T> = /* MIGRATION2612_879_ReplaceMethod this.lookupOrThrow(key) */ this.registryOrThrow(key)

fun BlockBehaviour.Properties.noCollission__MIGRATION2612_879_ReplaceMethod(): BlockBehaviour.Properties = /* MIGRATION2612_879_ReplaceMethod this.noCollision() */ this.noCollission()
