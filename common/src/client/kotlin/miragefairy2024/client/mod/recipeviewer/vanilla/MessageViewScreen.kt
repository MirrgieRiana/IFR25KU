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

    override fun extractBackground(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (definition.transparentBackground) {
            extractTransparentBackground(guiGraphics)
        } else {
            super.extractBackground(guiGraphics, mouseX, mouseY, partialTick)
        }
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (super.keyPressed(event)) return true

        // インベントリキーで閉じるのだ～🌱
        if (definition.closeOnInventoryKey && minecraft!!.options.keyInventory.matches(event)) {
            onClose()
            return true
        }

        // 追加の閉じるキーで閉じるのだ～🌱
        val additionalCloseKey = definition.additionalCloseKey
        if (additionalCloseKey != null) {
            if (getKeyMapping(additionalCloseKey).matches(event)) {
                onClose()
                return true
            }
        }

        return false
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (super.mouseClicked(event, doubleClick)) return true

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
