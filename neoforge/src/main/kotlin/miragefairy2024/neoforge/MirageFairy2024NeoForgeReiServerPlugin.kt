package miragefairy2024.neoforge

import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry
// MIGRATION2612_0 ----- DELETE START ----- //
import me.shedaniel.rei.api.common.plugins.REIServerPlugin as REICommonPlugin
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import me.shedaniel.rei.api.common.plugins.REICommonPlugin
// MIGRATION2612_0 +++++ ADD END +++++ */
import me.shedaniel.rei.forge.REIPluginCommon
import miragefairy2024.mod.recipeviewer.rei.ReiEvents

@REIPluginCommon
@Suppress("unused")
class MirageFairy2024NeoForgeReiServerPlugin : REICommonPlugin {
    override fun registerDisplays(registry: ServerDisplayRegistry) {
        ReiEvents.onRegisterDisplays.fire { it(registry) }
    }

    override fun registerDisplaySerializer(registry: DisplaySerializerRegistry) {
        ReiEvents.onRegisterDisplaySerializer.fire { it(registry) }
    }

    override fun registerItemComparators(registry: ItemComparatorRegistry) {
        ReiEvents.onRegisterItemComparators.fire { it(registry) }
    }
}
