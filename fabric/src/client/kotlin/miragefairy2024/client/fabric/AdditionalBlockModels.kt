/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.fabric

import miragefairy2024.ModEvents
import miragefairy2024.client.registerAdditionalBlockModelGetter
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.Variant
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel

fun registerStandaloneBlockModels() {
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
        registerAdditionalBlockModelGetter(identifier) {
            checkNotNull(Minecraft.getInstance().modelManager.getModel(key)) { "Failed to load additional block model: $identifier" }
        }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
