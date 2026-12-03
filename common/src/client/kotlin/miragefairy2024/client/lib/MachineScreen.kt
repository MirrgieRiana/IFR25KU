package miragefairy2024.client.lib

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.migration.renderTooltip__MIGRATION2612_886_ReplaceMethod
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import java.util.Optional

open class MachineScreen<H : MachineScreenHandler>(private val card: MachineCard<*, *, *>, arguments: Arguments<H>) : AbstractContainerScreen<H>(arguments.handler, arguments.playerInventory, arguments.title, card.guiWidth, card.guiHeight) {

    class Arguments<H>(val handler: H, val playerInventory: Inventory, val title: Component)

    init {
        inventoryLabelY = imageHeight - 94
    }

    override fun init() {
        super.init()
        titleLabelX = (imageWidth - font.width(title)) / 2
    }

    override fun extractBackground(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        extractTransparentBackground(context)
        context.blit(RenderPipelines.GUI_TEXTURED, card.backgroundTexture, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256)
    }

    override fun extractTooltip(context: GuiGraphicsExtractor, x: Int, y: Int) {
        super.extractTooltip(context, x, y)
        run {
            val slot = hoveredSlot ?: return@run
            val tooltip = menu.getTooltip(slot) ?: return@run
            context.renderTooltip__MIGRATION2612_886_ReplaceMethod(font, tooltip, Optional.empty(), x, y)
        }
    }

}
