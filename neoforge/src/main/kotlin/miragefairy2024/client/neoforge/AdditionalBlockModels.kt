/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.neoforge

import miragefairy2024.client.registerAdditionalBlockModels
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.resources.Identifier
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey

private val modelKeys = mutableMapOf<Identifier, StandaloneModelKey<BlockStateModelPart>>()

fun registerStandaloneBlockModels(modEventBus: IEventBus) {
    registerAdditionalBlockModels { identifier ->
        modelKeys[identifier] = StandaloneModelKey<BlockStateModelPart> { identifier.toString() }
    }
    modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
        modelKeys.forEach { (identifier, key) ->
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(identifier))
        }
    }
}

fun getAdditionalBlockModel(identifier: Identifier) = checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(modelKeys.getValue(identifier))) { "Failed to load additional block model: $identifier" }
// MIGRATION2612_0 +++++ ADD END +++++ */
