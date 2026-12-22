package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
// MIGRATION2612_0 +++++ ADD END +++++ */

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        with(ModContext()) {
            initClientModules()
            initFabricClientModules()
        }

        // MIGRATION2612_0 ----- DELETE START ----- //
        clientProxy = ClientProxyImpl()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        clientProxy = ClientProxyImpl(::getAdditionalBlockModel)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        ModEvents.onClientInit.fire { it() }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        registerStandaloneBlockModels()
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
