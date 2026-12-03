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
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import java.util.Optional

fun ResourceKey<*>.location__MIGRATION2612_879_ReplaceMethod(): Identifier = /* MIGRATION2612_879_ReplaceMethod this.identifier() */ this.location()

fun <T> Registry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T? = /* MIGRATION2612_879_ReplaceMethod this.getValue(identifier) */ this.get(identifier)

fun <T> DefaultedRegistry<T>.get__MIGRATION2612_879_ReplaceMethod(identifier: Identifier?): T & Any = /* MIGRATION2612_879_ReplaceMethod this.getValue(identifier) */ this.get(identifier)

fun <T : Any> Registry<T>.getHolder__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<T>): Optional<Holder.Reference<T>> = /* MIGRATION2612_879_ReplaceMethod this.get(key) */ this.getHolder(key)

fun <T : Any> RegistryAccess.registryOrThrow__MIGRATION2612_879_ReplaceMethod(key: ResourceKey<out Registry<out T>>): Registry<T> = /* MIGRATION2612_879_ReplaceMethod this.lookupOrThrow(key) */ this.registryOrThrow(key)

fun BlockBehaviour.Properties.noCollission__MIGRATION2612_879_ReplaceMethod(): BlockBehaviour.Properties = /* MIGRATION2612_879_ReplaceMethod this.noCollision() */ this.noCollission()

fun TreeConfiguration.TreeConfigurationBuilder.dirt__MIGRATION2612_879_ReplaceMethod(provider: BlockStateProvider): TreeConfiguration.TreeConfigurationBuilder = /* MIGRATION2612_879_ReplaceMethod this.belowTrunkProvider(provider) */ this.dirt(provider)

fun Entity.moveTo__MIGRATION2612_879_ReplaceMethod(x: Double, y: Double, z: Double, yaw: Float, pitch: Float) = /* MIGRATION2612_879_ReplaceMethod this.snapTo(x, y, z, yaw, pitch) */ this.moveTo(x, y, z, yaw, pitch)
