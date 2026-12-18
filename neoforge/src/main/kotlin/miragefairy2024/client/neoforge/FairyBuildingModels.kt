package miragefairy2024.client.neoforge

private val modelKeys = FairyBuildingModelCard.entries.associate { card ->
    card.identifier to StandaloneModelKey<BlockStateModelPart> { card.identifier.toString() }
}

fun registerFairyBuildingModels(modEventBus: IEventBus) {
    modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
        modelKeys.forEach { (identifier, key) ->
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(identifier))
        }
    }
}

fun getFairyBuildingModel(identifier: Identifier) = checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(modelKeys.getValue(identifier))) { identifier }
