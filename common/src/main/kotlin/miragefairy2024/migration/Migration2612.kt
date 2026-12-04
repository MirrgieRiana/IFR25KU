package miragefairy2024.migration

import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.Identifier
import java.util.Optional

fun ResourceKey<*>.location__MIGRATION2612_879_ReplaceMethod(): Identifier = this.identifier()

fun <T : Any> Registry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T? = this.getValue(identifier)

fun <T : Any> DefaultedRegistry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T = this.getValue(identifier)

fun <T : Any> Registry<T>.getHolder__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<T>): Optional<Holder.Reference<T>> = this.get(key)

fun <T : Any> RegistryAccess.registryOrThrow__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<out Registry<out T>>): Registry<T> = this.lookupOrThrow(key)
