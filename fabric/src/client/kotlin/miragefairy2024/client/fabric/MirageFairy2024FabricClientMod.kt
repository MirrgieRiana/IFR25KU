package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
import miragefairy2024.client.util.registerBlockTintSources
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        with(ModContext()) {
            initClientModules()
            initFabricClientModules()
        }

        clientProxy = ClientProxyImpl(::getFairyBuildingModel)
        ModEvents.onClientInit.fire { it() }
        registerItemModels()
        registerFairyBuildingModels()
        registerBlockPosesOutline()
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
    }
}
