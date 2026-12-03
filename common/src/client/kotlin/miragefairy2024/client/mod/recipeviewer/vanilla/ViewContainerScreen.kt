package miragefairy2024.client.mod.recipeviewer.vanilla

import com.mojang.blaze3d.platform.Window
import miragefairy2024.client.mixins.api.SlotHovering
import miragefairy2024.client.mod.recipeviewer.renderingProxy
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.mod.recipeviewer.view.contains
import miragefairy2024.mod.recipeviewer.view.grow
import miragefairy2024.mod.recipeviewer.view.intersect
import miragefairy2024.util.Remover
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot

/** 中身をViewのツリーで組むメニューの画面の土台なのだ～🌱 */
abstract class ViewContainerScreen<T : AbstractContainerMenu>(menu: T, playerInventory: Inventory, title: Component) : AbstractContainerScreen<T>(menu, playerInventory, title), SlotHovering, ContainerScreenLayout {

    protected abstract fun createRootView(screenEventSource: ScreenEventSource): View

    private class SlotPlacement(val clipBounds: () -> IntRectangle?)

    /**
     * 配置解除後も Slot はメニューに残るため、未登録と解除済みを区別して保持するのだ～🌱
     * キーが存在して値が `null` の場合、そのスロットは配置解除済みなのだ～🌱
     */
    private val slotPlacementMap = mutableMapOf<Int, SlotPlacement?>()
    private var viewSize = IntPoint.ZERO

    private val viewAdapter = ViewAdapter(object : ViewAdapterHost {

        override fun getRenderingProxy() = renderingProxy
        override fun getViewPlacerRegistry() = VANILLA_VIEW_PLACER_REGISTRY

        override fun getScreen() = this@ViewContainerScreen
        override fun canPlaceMenuSlots() = true
        override fun getRegionSizeX() = this@ViewContainerScreen.width
        override fun getRegionSizeY() = this@ViewContainerScreen.height

        override fun createRootView(screenEventSource: ScreenEventSource) = this@ViewContainerScreen.createRootView(screenEventSource)

        override fun getUiOffset() = IntPoint(this@ViewContainerScreen.leftPos, this@ViewContainerScreen.topPos)
        override fun setUiSize(uiSize: IntPoint) {
            viewSize = uiSize
        }

        override fun init() {
            slotPlacementMap.clear()
            super@ViewContainerScreen.init()
        }

        override fun <T> addWidget(widget: T): Remover where T : GuiEventListener, T : NarratableEntry {
            this@ViewContainerScreen.addWidget(widget)
            return Remover { this@ViewContainerScreen.removeWidget(widget) }
        }

        override fun addRenderableWidget(widget: AbstractWidget): Remover {
            this@ViewContainerScreen.addRenderableWidget(widget)
            return Remover { this@ViewContainerScreen.removeWidget(widget) }
        }

        override fun addRenderableOnly(widget: AbstractWidget): Remover {
            this@ViewContainerScreen.addRenderableOnly(widget)
            return Remover { this@ViewContainerScreen.removeWidget(widget) }
        }

        /** [clipBounds] は取得時点の画面座標で返し、クリップしない場合は null を返すのだ～🌱 */
        override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?): Remover {
            val slotPlacement = SlotPlacement(clipBounds)
            slotPlacementMap[slotId] = slotPlacement
            return Remover {
                if (slotPlacementMap[slotId] === slotPlacement) slotPlacementMap[slotId] = null
            }
        }

    })

    override fun init() {
        viewAdapter.init()
        viewAdapter.opened()
    }

    override fun removed() {
        viewAdapter.removed()
        slotPlacementMap.clear()
        super.removed()
    }

    override fun containerTick() {
        super.containerTick()
        viewAdapter.tick()
    }

    override fun extractRenderState(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        viewAdapter.beforeRender()
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick)
    }

    private fun getSlotClipBounds(slot: Slot): IntRectangle? {
        if (slot.index !in slotPlacementMap) return null
        val placement = slotPlacementMap[slot.index] ?: return IntRectangle.ZERO
        return placement.clipBounds()
    }

    override fun extractSlot(guiGraphics: GuiGraphicsExtractor, slot: Slot, mouseX: Int, mouseY: Int) {
        `mirageFairy2024$withSlotScissor`(guiGraphics, slot) slotScissor@{
            val clipBounds = getSlotClipBounds(slot)
            if (clipBounds != null && !isQuickCrafting) {
                // スロットから大きくはみ出すアイテムの描画も許容するため、上下左右にアイテム 1 個分の 16 px を足すのだ～🌱
                val itemBounds = IntRectangle(leftPos + slot.x, topPos + slot.y, 16, 16)
                val visibleBounds = itemBounds.grow(16).intersect(clipBounds)
                if (visibleBounds.sizeX == 0 || visibleBounds.sizeY == 0) return@slotScissor
            }
            super.extractSlot(guiGraphics, slot, mouseX, mouseY)
        }
    }

    override fun `mirageFairy2024$getImageWidth`(vanillaWidth: Int) = viewSize.x
    override fun `mirageFairy2024$getImageHeight`(vanillaHeight: Int) = viewSize.y

    override fun `mirageFairy2024$withSlotScissor`(guiGraphics: GuiGraphicsExtractor, slot: Slot?, draw: Runnable) {
        val clipBounds = slot?.let { getSlotClipBounds(it) }
        if (clipBounds == null) {
            draw.run()
            return
        }
        // 描画原点は画面の左上からメニューの左上に移っているのだ～🌱
        val x = clipBounds.x - leftPos
        val y = clipBounds.y - topPos
        guiGraphics.enableScissor(x, y, x + clipBounds.sizeX, y + clipBounds.sizeY)
        try {
            draw.run()
        } finally {
            guiGraphics.disableScissor()
        }
    }

    override fun removeWidget(listener: GuiEventListener) {
        super.removeWidget(listener)
        viewAdapter.removeWidget(listener)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val mouseX = event.x()
        val mouseY = event.y()
        val clickedChild = getChildAt(mouseX, mouseY).isPresent
        clearInvalidHoveredSlot(mouseX, mouseY)
        val handled = super.mouseClicked(event, doubleClick)
        viewAdapter.mouseClicked(mouseX, mouseY, clickedChild)
        return handled
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        if (viewAdapter.mouseDragged(event, dragX, dragY)) return true
        return super.mouseDragged(event, dragX, dragY)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (viewAdapter.mouseReleased(event)) return true
        return super.mouseReleased(event)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return viewAdapter.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (viewAdapter.keyPressed(event)) return true
        val minecraft: Minecraft = Minecraft.getInstance()
        val window: Window = minecraft.window
        val mouseX = minecraft.mouseHandler.xpos() * window.guiScaledWidth / window.screenWidth
        val mouseY = minecraft.mouseHandler.ypos() * window.guiScaledHeight / window.screenHeight
        clearInvalidHoveredSlot(mouseX, mouseY)
        return super.keyPressed(event)
    }

    private fun clearInvalidHoveredSlot(mouseX: Double, mouseY: Double) {
        val slot = hoveredSlot ?: return
        val clipBounds = getSlotClipBounds(slot) ?: return
        // ショートカットは描画時の hoveredSlot を参照するため、スクロール後の位置で再判定するのだ～🌱
        if (!slot.isActive || !isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY) || !clipBounds.contains(mouseX, mouseY)) hoveredSlot = null
    }

    override fun `mirageFairy2024$isHovering`(slot: Slot, mouseX: Double, mouseY: Double, hovering: Boolean): Boolean {
        if (!hovering) return false
        val clipBounds = getSlotClipBounds(slot) ?: return true
        return clipBounds.contains(mouseX, mouseY)
    }

    /** 枠の絵はViewのツリーが描くのだ～🌱 */
    override fun extractBackground(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit

    /** 題名とインベントリの名前もViewのツリーが描くのだ～🌱 */
    override fun extractLabels(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) = Unit

}
