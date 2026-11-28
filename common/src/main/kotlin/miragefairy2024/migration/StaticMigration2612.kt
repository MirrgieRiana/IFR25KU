package miragefairy2024.migration

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey

object FabricRegistryBuilder__MIGRATION2612_Static {
    @JvmStatic
    fun <T : Any> createSimple__MIGRATION2612_ReplaceMethod(registryKey: ResourceKey<Registry<T>>): FabricRegistryBuilder<T, MappedRegistry<T>> = /* MIGRATION2612 ReplaceMethod FabricRegistryBuilder.create(registryKey) */ FabricRegistryBuilder.createSimple(registryKey)
}
