package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
import miragefairy2024.client.registerItemTintSources
import miragefairy2024.client.util.registerBlockTintSources
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.color.item.ItemTintSources

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        with(ModContext()) {
            initClientModules()
            initFabricClientModules()
        }

        clientProxy = ClientProxyImpl(::getCutoutBlockModel)
        ModEvents.onClientInit.fire { it() }
        registerItemTintSources { identifier, codec ->
            ItemTintSources.ID_MAPPER.put(identifier, codec)
        }
        registerItemModels()
        registerCutoutBlockModels()
        registerBlockPosesOutline()
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
    }
}
