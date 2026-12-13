package miragefairy2024.client.lib

import java.util.Optional
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory

open class MachineScreen<H : MachineScreenHandler>(private val card: MachineCard<*, *, *>, arguments: Arguments<H>) : AbstractContainerScreen<H>(arguments.handler, arguments.playerInventory, arguments.title, card.guiWidth, card.guiHeight) {

    class Arguments<H>(val handler: H, val playerInventory: Inventory, val title: Component)

    init {
        inventoryLabelY = imageHeight - 94
    }

    override fun init() {
        super.init()
        titleLabelX = (imageWidth - font.width(title)) / 2
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractBackground(graphics, mouseX, mouseY, delta)
        graphics.blit(RenderPipelines.GUI_TEXTURED, card.backgroundTexture, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256)
    }

    override fun extractTooltip(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        super.extractTooltip(graphics, mouseX, mouseY)
        run {
            val slot = hoveredSlot ?: return@run
            val tooltip = menu.getTooltip(slot) ?: return@run
            graphics.setTooltipForNextFrame(font, tooltip, Optional.empty(), mouseX, mouseY)
        }
    }

}
