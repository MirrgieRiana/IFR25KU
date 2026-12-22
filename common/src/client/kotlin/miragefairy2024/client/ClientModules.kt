package miragefairy2024.client

import miragefairy2024.ModContext
import miragefairy2024.client.mod.entity.initEntityClientModule
import miragefairy2024.client.mod.fairy.initFairyClientModule
import miragefairy2024.client.mod.fairyquest.initFairyQuestClientModule
import miragefairy2024.client.mod.initAttachmentChangedEventClientModule
import miragefairy2024.client.mod.initCommonClientModule
import miragefairy2024.client.mod.initEnchantmentClientModule
import miragefairy2024.client.mod.initFairyBuildingClientModule
import miragefairy2024.client.mod.initFairyLogisticsClientModule
import miragefairy2024.client.mod.initFairyStatueClientModule
import miragefairy2024.client.mod.initMachineClientModule
import miragefairy2024.client.mod.initPlacedItemClientModule
import miragefairy2024.client.mod.initSoundEventClientModule
import miragefairy2024.client.mod.initTooltipViewerClientModule
import miragefairy2024.client.mod.magicplant.initMagicPlantClientModule
import miragefairy2024.client.mod.particle.initParticleClientModule
import miragefairy2024.client.mod.recipeviewer.initRecipeViewerClientModule
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
// MIGRATION2612_0 ----- DELETE END ----- //

context(_: ModContext)
fun initClientModules() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    ModelLoadingPlugin.register { context ->
        registerAdditionalBlockModels {
            context.addModels(it)
        }
    }

    // MIGRATION2612_0 ----- DELETE END ----- //
    initCommonClientModule()
    initFairyQuestClientModule()
    initFairyClientModule()
    initFairyBuildingClientModule()
    initMagicPlantClientModule()
    initEntityClientModule()
    initParticleClientModule()
    initFairyStatueClientModule()
    initPlacedItemClientModule()
    initFairyLogisticsClientModule()
    initMachineClientModule()
    initSoundEventClientModule()
    initTooltipViewerClientModule()
    initAttachmentChangedEventClientModule()
    initRecipeViewerClientModule()
    initEnchantmentClientModule()
}
