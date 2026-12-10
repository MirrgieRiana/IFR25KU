package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
import net.minecraft.client.renderer.item.ItemModels
// MIGRATION2612_0 +++++ ADD END +++++ */

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        CuboidItemModelOverlay.Type.entries.forEach { type ->
            ItemModels.ID_MAPPER.put(type.identifier, type.codec)
        }

        // MIGRATION2612_0 +++++ ADD END +++++ */
        with(ModContext()) {
            initClientModules()
        }

        clientProxy = ClientProxyImpl()
        ModEvents.onClientInit.fire { it() }
    }
}
