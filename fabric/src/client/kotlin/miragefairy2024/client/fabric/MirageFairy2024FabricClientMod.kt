package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.registerBlockTintSources
import miragefairy2024.client.util.registerItemTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.color.item.ItemTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        with(ModContext()) {
            initClientModules()
            initFabricClientModules()
        }

        clientProxy = ClientProxyImpl()
        ModEvents.onClientInit.fire { it() }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        registerItemModels()
        registerItemTintSources { identifier, codec ->
            ItemTintSources.ID_MAPPER.put(identifier, codec)
        }
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
