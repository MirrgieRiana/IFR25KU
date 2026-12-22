package miragefairy2024.client.neoforge

private val modelKeys = mutableMapOf<Identifier, StandaloneModelKey<BlockStateModelPart>>()

fun collectCutoutBlockModels() {
    ModEvents.onRegisterCutoutBlockModel.fire {
        val identifier = it()
        modelKeys[identifier] = StandaloneModelKey<BlockStateModelPart> { identifier.toString() }
    }
}

fun registerCutoutBlockModels(modEventBus: IEventBus) {
    modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
        modelKeys.forEach { (identifier, key) ->
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(identifier))
        }
    }
}

fun getCutoutBlockModel(identifier: Identifier): BlockStateModelPart {
    val key = checkNotNull(modelKeys[identifier]) { "Unregistered cutout block model: $identifier" }
    return checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(key)) { "Failed to load cutout block model: $identifier" }
}
