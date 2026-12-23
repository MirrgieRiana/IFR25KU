package miragefairy2024.client

import miragefairy2024.ModContext
import miragefairy2024.client.mod.entity.initEntityClientModule
import miragefairy2024.client.mod.fairy.initFairyClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.fairyquest.initFairyQuestClientModule
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.initAttachmentChangedEventClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.initCommonClientModule
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.initEnchantmentClientModule
import miragefairy2024.client.mod.initFairyBuildingClientModule
import miragefairy2024.client.mod.initFairyLogisticsClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.initFairyStatueClientModule
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.initMachineClientModule
import miragefairy2024.client.mod.initPlacedItemClientModule
import miragefairy2024.client.mod.initSoundEventClientModule
import miragefairy2024.client.mod.initTooltipViewerClientModule
import miragefairy2024.client.mod.magicplant.initMagicPlantClientModule
import miragefairy2024.client.mod.particle.initParticleClientModule
import miragefairy2024.client.mod.recipeviewer.initRecipeViewerClientModule

context(_: ModContext)
fun initClientModules() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    initCommonClientModule()
    initFairyQuestClientModule()
    // MIGRATION2612_0 ----- DELETE END ----- //
    initFairyClientModule()
    initFairyBuildingClientModule()
    initMagicPlantClientModule()
    initEntityClientModule()
    initParticleClientModule()
    // MIGRATION2612_0 ----- DELETE START ----- //
    initFairyStatueClientModule()
    // MIGRATION2612_0 ----- DELETE END ----- //
    initPlacedItemClientModule()
    initFairyLogisticsClientModule()
    initMachineClientModule()
    initSoundEventClientModule()
    initTooltipViewerClientModule()
    initAttachmentChangedEventClientModule()
    initRecipeViewerClientModule()
    initEnchantmentClientModule()
}
