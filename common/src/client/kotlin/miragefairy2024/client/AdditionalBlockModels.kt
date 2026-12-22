/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client

import miragefairy2024.mod.fairybuilding.FairyBuildingModelCard
import net.minecraft.resources.Identifier

fun registerAdditionalBlockModels(register: (Identifier) -> Unit) {
    FairyBuildingModelCard.entries.forEach { card ->
        register(card.identifier)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
