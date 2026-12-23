package miragefairy2024.client.neoforge
/* MIGRATION2612_0 +++++ ADD START +++++ //

import miragefairy2024.client.util.getItemTints
import miragefairy2024.client.util.itemColorProviders
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.core.registries.BuiltInRegistries
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent

fun registerItemModels(modEventBus: IEventBus) {
    modEventBus.addListener(ModelEvent.ModifyBakingResult::class.java) { event ->
        event.bakingResult.itemStackModels().replaceAll { identifier, model ->
            val item = BuiltInRegistries.ITEM.getOptional(identifier).orElse(null) ?: return@replaceAll model
            if (item !in itemColorProviders || model !is CuboidItemModelWrapper) return@replaceAll model
            val tints = getItemTints(model.quads, model.tints)
            if (tints === model.tints) model else CuboidItemModelWrapper(tints, model.quads, model.properties, model.transformation)
        }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
