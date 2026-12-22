package miragefairy2024.client.fabric

import miragefairy2024.ModEvents
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.Variant
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.resources.Identifier

private val modelKeys = mutableMapOf<Identifier, ExtraModelKey<BlockStateModelPart>>()

fun registerCutoutBlockModels() {
    ModEvents.onRegisterCutoutBlockModel.fire {
        val identifier = it()
        modelKeys[identifier] = ExtraModelKey.create<BlockStateModelPart> { identifier.toString() }
    }
    ModelLoadingPlugin.register { context ->
        modelKeys.forEach { (identifier, key) ->
            val variant = Variant(identifier)
            context.addModel(key, object : UnbakedExtraModel<BlockStateModelPart> {
                override fun resolveDependencies(resolver: ResolvableModel.Resolver) = variant.resolveDependencies(resolver)
                override fun bake(baker: ModelBaker): BlockStateModelPart = variant.bake(baker)
            })
        }
    }
}

fun getCutoutBlockModel(identifier: Identifier): BlockStateModelPart {
    val key = checkNotNull(modelKeys[identifier]) { "Unregistered cutout block model: $identifier" }
    return checkNotNull(Minecraft.getInstance().modelManager.getModel(key)) { "Failed to load cutout block model: $identifier" }
}
