package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.additionalBlockModelGetters
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.initClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.Variant
import net.minecraft.client.renderer.item.ItemModels
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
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
        ModEvents.onRegisterAdditionalBlockModel.fire {
            val identifier = it()
            val key: ExtraModelKey<BlockStateModelPart> = ExtraModelKey.create { identifier.toString() }
            ModelLoadingPlugin.register { context ->
                val variant = Variant(identifier)
                context.addModel(key, object : UnbakedExtraModel<BlockStateModelPart> {
                    override fun resolveDependencies(resolver: ResolvableModel.Resolver) = variant.resolveDependencies(resolver)
                    override fun bake(baker: ModelBaker): BlockStateModelPart = variant.bake(baker)
                })
            }
            additionalBlockModelGetters[identifier] = {
                checkNotNull(Minecraft.getInstance().modelManager.getModel(key)) { "Failed to load additional block model: $identifier" }
            }
        }
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
