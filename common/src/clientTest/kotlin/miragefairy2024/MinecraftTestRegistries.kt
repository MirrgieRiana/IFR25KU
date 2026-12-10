/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.server.Bootstrap

private val registries by lazy {
    Bootstrap.bootStrap()
    BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createLookup()).forEach {
        it.apply()
    }
}

internal fun bootstrapMinecraftTestRegistries() = registries
// MIGRATION2612_0 +++++ ADD END +++++ */
