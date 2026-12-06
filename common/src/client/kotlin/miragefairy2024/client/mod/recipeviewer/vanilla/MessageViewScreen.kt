package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.MessageViewScreenDefinition
import miragefairy2024.client.mod.getKeyMapping
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.Screen

class MessageViewScreen<T>(private val parent: Screen?, private val definition: MessageViewScreenDefinition<T>) : ViewScreen(definition.title) {

    private val state = definition.createScreenState()

    override fun createRootView(screenEventSource: ScreenEventSource) = definition.rootViewFactory(screenEventSource, state)

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderBackground(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val graphics = guiGraphics
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun renderBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        if (definition.transparentBackground) {
            renderTransparentBackground(graphics)
        } else {
            super.renderBackground(graphics, mouseX, mouseY, partialTick)
        }
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true

        // インベントリキーで閉じるのだ～🌱
        if (definition.closeOnInventoryKey && minecraft!!.options.keyInventory.matches(keyCode, scanCode)) {
            onClose()
            return true
        }

        // 追加の閉じるキーで閉じるのだ～🌱
        val additionalCloseKey = definition.additionalCloseKey
        if (additionalCloseKey != null) {
            if (getKeyMapping(additionalCloseKey).matches(keyCode, scanCode)) {
                onClose()
                return true
            }
        }

        return false
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (super.mouseClicked(mouseX, mouseY, button)) return true

        // GUI 外部をクリックで閉じるのだ～🌱
        if (definition.closeOnOutsideClick) {
            onClose()
            return true
        }

        return false
    }

    override fun onClose() {
        minecraft!!.setScreen(parent)
    }

}
