package miragefairy2024.client.mod

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.ModEvents
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.lib.MachineScreen
import miragefairy2024.client.util.registerHandledScreen
import miragefairy2024.mod.fairybuilding.FOLIA_TRANSLATION
import miragefairy2024.mod.fairybuilding.FairyBuildingCard
import miragefairy2024.mod.fairybuilding.FairyBuildingModelCard
import miragefairy2024.mod.fairybuilding.FairyBuildingScreenHandler
import miragefairy2024.mod.fairybuilding.FairyCollectorCard
import miragefairy2024.mod.fairybuilding.FairyCollectorScreenHandler
import miragefairy2024.mod.fairybuilding.FairyFactoryCard
import miragefairy2024.mod.fairybuilding.FairyFactoryScreenHandler
import miragefairy2024.mod.fairybuilding.FairyHouseCard
import miragefairy2024.mod.fairybuilding.FairyHouseScreenHandler
import miragefairy2024.util.invoke
import miragefairy2024.util.text
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */
import java.util.Optional
import kotlin.math.roundToInt

context(_: ModContext)
fun initFairyBuildingClientModule() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    ModelLoadingPlugin.register {
        FairyBuildingModelCard.entries.forEach { card ->
            it.addModels(card.identifier)
        }
    }

    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    FairyBuildingModelCard.entries.forEach { card ->
        ModEvents.onRegisterCutoutBlockModel { card.identifier }
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    FairyHouseCard.screenHandlerType.registerHandledScreen { gui, inventory, title -> FairyHouseScreen(FairyHouseCard, MachineScreen.Arguments(gui, inventory, title)) }
    FairyCollectorCard.screenHandlerType.registerHandledScreen { gui, inventory, title -> FairyCollectorScreen(FairyCollectorCard, MachineScreen.Arguments(gui, inventory, title)) }
}

open class FairyBuildingScreen<H : FairyBuildingScreenHandler>(card: FairyBuildingCard<*, *, *>, arguments: Arguments<H>) : MachineScreen<H>(card, arguments) {
    companion object {
        val SPRITES_TEXTURE = MirageFairy2024.identifier("textures/gui/sprites/fairy_building.png")
    }
}

open class FairyFactoryScreen<H : FairyFactoryScreenHandler>(private val card: FairyFactoryCard<*, *, *>, arguments: Arguments<H>) : FairyBuildingScreen<H>(card, arguments) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderBg(context: GuiGraphicsExtractor, delta: Float, mouseX: Int, mouseY: Int) {
        super.renderBg(context, delta, mouseX, mouseY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractBackground(graphics, mouseX, mouseY, delta)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val h = (9.0 * (menu.folia / card.maxFolia.toDouble()).coerceIn(0.0, 1.0)).roundToInt()
        // MIGRATION2612_0 ----- DELETE START ----- //
        context.blit(SPRITES_TEXTURE, leftPos + 164, topPos + imageHeight - 94 + (9 - h), 32F, 0F + (9 - h).toFloat(), 5, h, 64, 64)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        graphics.blit(RenderPipelines.GUI_TEXTURED, SPRITES_TEXTURE, leftPos + 164, topPos + imageHeight - 94 + (9 - h), 32F, 0F + (9 - h).toFloat(), 5, h, 64, 64)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderTooltip(context: GuiGraphicsExtractor, x: Int, y: Int) {
        super.renderTooltip(context, x, y)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractTooltip(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        super.extractTooltip(graphics, mouseX, mouseY)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        run {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (x in this.leftPos + 164 until this.leftPos + 164 + 5 && y in this.topPos + imageHeight - 94 until this.topPos + imageHeight - 94 + 9) {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (mouseX in this.leftPos + 164 until this.leftPos + 164 + 5 && mouseY in this.topPos + imageHeight - 94 until this.topPos + imageHeight - 94 + 9) {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                val texts = listOf(
                    text { FOLIA_TRANSLATION() },
                    text { "${menu.folia} / ${card.maxFolia}"() },
                )
                // MIGRATION2612_0 ----- DELETE START ----- //
                context.renderTooltip(font, texts, Optional.empty(), x, y)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                graphics.setTooltipForNextFrame(font, texts, Optional.empty(), mouseX, mouseY)
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }
}

class FairyHouseScreen(card: FairyHouseCard, arguments: Arguments<FairyHouseScreenHandler>) : FairyFactoryScreen<FairyHouseScreenHandler>(card, arguments)

class FairyCollectorScreen(card: FairyCollectorCard, arguments: Arguments<FairyCollectorScreenHandler>) : FairyFactoryScreen<FairyCollectorScreenHandler>(card, arguments) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderBg(context: GuiGraphicsExtractor, delta: Float, mouseX: Int, mouseY: Int) {
        super.renderBg(context, delta, mouseX, mouseY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractBackground(graphics, mouseX, mouseY, delta)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        context.blit(SPRITES_TEXTURE, leftPos + 14, topPos + 28, 0F, 0F, (18.0 * (menu.collectionProgress / 10000.0).coerceIn(0.0, 1.0)).roundToInt(), 4, 64, 64)
        context.blit(SPRITES_TEXTURE, leftPos + 80, topPos + 28, 0F, 0F, (18.0 * (menu.sortProgress / 10000.0).coerceIn(0.0, 1.0)).roundToInt(), 4, 64, 64)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        graphics.blit(RenderPipelines.GUI_TEXTURED, SPRITES_TEXTURE, leftPos + 14, topPos + 28, 0F, 0F, (18.0 * (menu.collectionProgress / 10000.0).coerceIn(0.0, 1.0)).roundToInt(), 4, 64, 64)
        graphics.blit(RenderPipelines.GUI_TEXTURED, SPRITES_TEXTURE, leftPos + 80, topPos + 28, 0F, 0F, (18.0 * (menu.sortProgress / 10000.0).coerceIn(0.0, 1.0)).roundToInt(), 4, 64, 64)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderTooltip(context: GuiGraphicsExtractor, x: Int, y: Int) {
        super.renderTooltip(context, x, y)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractTooltip(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        super.extractTooltip(graphics, mouseX, mouseY)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        run {
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (x in this.leftPos + 14 until this.leftPos + 14 + 18 && y in this.topPos + 28 until this.topPos + 28 + 4) {
                context.renderTooltip(font, listOf(text { "${menu.collectionProgress} / 10000 (+${menu.collectionSpeed * 20}/s)"() }), Optional.empty(), x, y)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (mouseX in this.leftPos + 14 until this.leftPos + 14 + 18 && mouseY in this.topPos + 28 until this.topPos + 28 + 4) {
                graphics.setTooltipForNextFrame(font, listOf(text { "${menu.collectionProgress} / 10000 (+${menu.collectionSpeed * 20}/s)"() }), Optional.empty(), mouseX, mouseY)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (x in this.leftPos + 80 until this.leftPos + 80 + 18 && y in this.topPos + 28 until this.topPos + 28 + 4) {
                context.renderTooltip(font, listOf(text { "${menu.sortProgress} / 10000 (+${menu.sortSpeed * 20}/s)"() }), Optional.empty(), x, y)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (mouseX in this.leftPos + 80 until this.leftPos + 80 + 18 && mouseY in this.topPos + 28 until this.topPos + 28 + 4) {
                graphics.setTooltipForNextFrame(font, listOf(text { "${menu.sortProgress} / 10000 (+${menu.sortSpeed * 20}/s)"() }), Optional.empty(), mouseX, mouseY)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }
}
