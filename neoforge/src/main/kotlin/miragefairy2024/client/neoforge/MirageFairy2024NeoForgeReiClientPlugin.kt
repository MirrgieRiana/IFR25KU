package miragefairy2024.client.neoforge

import me.shedaniel.rei.api.client.plugins.REIClientPlugin
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry
// MIGRATION2612_0 ----- DELETE START ----- //
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry
// MIGRATION2612_0 ----- DELETE END ----- //
import me.shedaniel.rei.forge.REIPluginClient
import miragefairy2024.client.mod.recipeviewer.rei.ReiClientEvents
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mod.recipeviewer.rei.ReiEvents
// MIGRATION2612_0 ----- DELETE END ----- //

@REIPluginClient
@Suppress("unused")
class MirageFairy2024NeoForgeReiClientPlugin : REIClientPlugin {
    override fun registerCategories(registry: CategoryRegistry) {
        ReiClientEvents.onRegisterCategories.fire { it(registry) }
    }

    override fun registerDisplays(registry: DisplayRegistry) {
        ReiClientEvents.onRegisterDisplays.fire { it(registry) }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun registerItemComparators(registry: ItemComparatorRegistry) {
        ReiEvents.onRegisterItemComparators.fire { it(registry) }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    override fun registerScreens(registry: ScreenRegistry) {
        ReiClientEvents.onRegisterScreens.fire { it(registry) }
    }
}
