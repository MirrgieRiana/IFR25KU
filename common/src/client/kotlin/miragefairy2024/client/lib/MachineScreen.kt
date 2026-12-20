package miragefairy2024.client.lib

import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import java.util.Optional

// MIGRATION2612_0 ----- DELETE START ----- //
open class MachineScreen<H : MachineScreenHandler>(private val card: MachineCard<*, *, *>, arguments: Arguments<H>) : AbstractContainerScreen<H>(arguments.handler, arguments.playerInventory, arguments.title) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
open class MachineScreen<H : MachineScreenHandler>(private val card: MachineCard<*, *, *>, arguments: Arguments<H>) : AbstractContainerScreen<H>(arguments.handler, arguments.playerInventory, arguments.title, card.guiWidth, card.guiHeight) {
// MIGRATION2612_0 +++++ ADD END +++++ */

    class Arguments<H>(val handler: H, val playerInventory: Inventory, val title: Component)

    init {
        // MIGRATION2612_0 ----- DELETE START ----- //
        imageWidth = card.guiWidth
        imageHeight = card.guiHeight
        // MIGRATION2612_0 ----- DELETE END ----- //
        inventoryLabelY = imageHeight - 94
    }

    override fun init() {
        super.init()
        titleLabelX = (imageWidth - font.width(title)) / 2
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context, mouseX, mouseY, delta)
        super.render(context, mouseX, mouseY, delta)
        renderTooltip(context, mouseX, mouseY)
    }

    override fun renderBg(context: GuiGraphicsExtractor, delta: Float, mouseX: Int, mouseY: Int) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractBackground(graphics, mouseX, mouseY, delta)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        context.blit(card.backgroundTexture, leftPos, topPos, 0, 0, imageWidth, imageHeight)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        graphics.blit(RenderPipelines.GUI_TEXTURED, card.backgroundTexture, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256)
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
            val slot = hoveredSlot ?: return@run
            val tooltip = menu.getTooltip(slot) ?: return@run
            // MIGRATION2612_0 ----- DELETE START ----- //
            context.renderTooltip(font, tooltip, Optional.empty(), x, y)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.setTooltipForNextFrame(font, tooltip, Optional.empty(), mouseX, mouseY)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

}
