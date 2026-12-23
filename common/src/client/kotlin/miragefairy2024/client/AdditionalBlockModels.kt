package miragefairy2024.client

import miragefairy2024.mod.fairybuilding.FairyBuildingModelCard
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

fun registerAdditionalBlockModels(register: (Identifier) -> Unit) {
    FairyBuildingModelCard.entries.forEach { card ->
        register(card.identifier)
    }
}
/* MIGRATION2612_0 +++++ ADD START +++++ //

private val additionalBlockModelGetters = mutableMapOf<Identifier, () -> BlockStateModelPart>()

fun registerAdditionalBlockModelGetter(identifier: Identifier, getter: () -> BlockStateModelPart) {
    additionalBlockModelGetters[identifier] = getter
}

fun getAdditionalBlockModel(identifier: Identifier) = additionalBlockModelGetters.getValue(identifier)()
// MIGRATION2612_0 +++++ ADD END +++++ */
