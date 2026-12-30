package miragefairy2024.client

import miragefairy2024.ModContext
import miragefairy2024.client.mod.entity.initEntityClientModule
import miragefairy2024.client.mod.fairy.initFairyClientModule
import miragefairy2024.client.mod.initAttachmentChangedEventClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.initCommonClientModule
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.initEnchantmentClientModule
import miragefairy2024.client.mod.initFairyBuildingClientModule
import miragefairy2024.client.mod.initFairyLogisticsClientModule
import miragefairy2024.client.mod.initMachineClientModule
import miragefairy2024.client.mod.initPlacedItemClientModule
import miragefairy2024.client.mod.initSoundEventClientModule
import miragefairy2024.client.mod.initTooltipViewerClientModule
import miragefairy2024.client.mod.magicplant.initMagicPlantClientModule
import miragefairy2024.client.mod.particle.initParticleClientModule
import miragefairy2024.client.mod.recipeviewer.initRecipeViewerClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.util.registerItemOverlay
// MIGRATION2612_0 ----- DELETE END ----- //

context(_: ModContext)
fun initClientModules() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    initCommonClientModule()
    ItemOverlay.entries.forEach { overlay ->
        registerItemOverlay(overlay.matches, overlay.addLayers)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    initFairyClientModule()
    initFairyBuildingClientModule()
    initMagicPlantClientModule()
    initEntityClientModule()
    initParticleClientModule()
    initPlacedItemClientModule()
    initFairyLogisticsClientModule()
    initMachineClientModule()
    initSoundEventClientModule()
    initTooltipViewerClientModule()
    initAttachmentChangedEventClientModule()
    initRecipeViewerClientModule()
    initEnchantmentClientModule()
}
