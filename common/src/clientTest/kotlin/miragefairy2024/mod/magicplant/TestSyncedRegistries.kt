package miragefairy2024.mod.magicplant

import com.mojang.serialization.Lifecycle
import miragefairy2024.PlatformProxy
import miragefairy2024.platformProxy
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import org.mockito.Mockito

fun withTestSyncedRegistries(block: () -> Unit) {
    val previous = platformProxy
    platformProxy = object : PlatformProxy by Mockito.mock(PlatformProxy::class.java) {
        override fun <T : Any> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> {
            return MappedRegistry(key, Lifecycle.stable(), false)
        }
    }
    try {
        block()
    } finally {
        platformProxy = previous
    }
}
