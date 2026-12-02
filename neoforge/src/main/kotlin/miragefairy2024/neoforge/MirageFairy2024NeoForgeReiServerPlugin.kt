package miragefairy2024.neoforge

import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry
import me.shedaniel.rei.api.common.plugins.REIServerPlugin as REICommonPlugin // MIGRATION2612_868_ReplaceImport me.shedaniel.rei.api.common.plugins.REICommonPlugin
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
