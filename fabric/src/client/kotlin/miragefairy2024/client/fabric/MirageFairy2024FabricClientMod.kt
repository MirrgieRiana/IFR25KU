package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.renderer.item.ItemModels
// MIGRATION2612_0 +++++ ADD END +++++ */

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ItemModels.ID_MAPPER.put(CuboidItemModelOverlay.IDENTIFIER, CuboidItemModelOverlay.CODEC)

        // MIGRATION2612_0 +++++ ADD END +++++ */
        with(ModContext()) {
            initClientModules()
            initFabricClientModules()
        }

        clientProxy = ClientProxyImpl()
        ModEvents.onClientInit.fire { it() }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
