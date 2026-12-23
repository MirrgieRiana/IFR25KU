/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.neoforge

import miragefairy2024.client.registerAdditionalBlockModelGetter
import miragefairy2024.client.registerAdditionalBlockModels
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey

fun registerStandaloneBlockModels(modEventBus: IEventBus) {
    registerAdditionalBlockModels { identifier ->
        val key = StandaloneModelKey<BlockStateModelPart> { identifier.toString() }
        modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(identifier))
        }
        registerAdditionalBlockModelGetter(identifier) {
            checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(key)) { "Failed to load additional block model: $identifier" }
        }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
