package miragefairy2024.client.fabric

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
