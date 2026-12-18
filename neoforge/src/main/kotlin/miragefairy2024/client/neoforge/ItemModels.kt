package miragefairy2024.client.neoforge

import miragefairy2024.client.getItemTints
import miragefairy2024.client.hasItemColorProvider
import miragefairy2024.client.util.CuboidItemModelOverlay
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent

fun registerItemModels(modEventBus: IEventBus) {
    modEventBus.addListener(ModelEvent.ModifyBakingResult::class.java) { event ->
        event.bakingResult.itemStackModels().replaceAll { identifier, model ->
            if (model !is CuboidItemModelWrapper) return@replaceAll model
            val tintedModel = if (hasItemColorProvider(identifier)) {
                val tints = getItemTints(model.quads, model.tints)
                if (tints === model.tints) model else CuboidItemModelWrapper(tints, model.quads, model.properties, model.transformation)
            } else {
                model
            }
            val overlay = CuboidItemModelOverlay[identifier] ?: return@replaceAll tintedModel
            overlay(tintedModel, model.properties, model.transformation)
        }
    }
}
