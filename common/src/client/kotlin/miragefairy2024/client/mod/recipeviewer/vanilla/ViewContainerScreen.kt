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
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot

/** 中身をViewのツリーで組むメニューの画面の土台なのだ～🌱 */
abstract class ViewContainerScreen<T : AbstractContainerMenu>(menu: T, playerInventory: Inventory, title: Component) : AbstractContainerScreen<T>(menu, playerInventory, title), SlotHovering {

    protected abstract fun createRootView(screenEventSource: ScreenEventSource): View

    private class SlotPlacement(val clipBounds: () -> IntRectangle?)

    /**
     * 配置解除後も Slot はメニューに残るため、未登録と解除済みを区別して保持するのだ～🌱
     * キーが存在して値が `null` の場合、そのスロットは配置解除済みなのだ～🌱
     */
    private val slotPlacementMap = mutableMapOf<Int, SlotPlacement?>()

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
            this@ViewContainerScreen.imageWidth = uiSize.x
            this@ViewContainerScreen.imageHeight = uiSize.y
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

    private var slotScissorEnabled = false

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val graphics = guiGraphics
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        viewAdapter.beforeRender()
        try {
            super.render(graphics, mouseX, mouseY, partialTick)
        } finally {
            // 通常は通らないのだ～🌱
            disableSlotScissor(graphics)
        }
        renderTooltip(graphics, mouseX, mouseY)
    }

    private fun getSlotClipBounds(slot: Slot): IntRectangle? {
        if (slot.index !in slotPlacementMap) return null
        val placement = slotPlacementMap[slot.index] ?: return IntRectangle.ZERO
        return placement.clipBounds()
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderSlot(guiGraphics: GuiGraphicsExtractor, slot: Slot) {
        val graphics = guiGraphics
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun renderSlot(graphics: GuiGraphicsExtractor, slot: Slot) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // 前のスロットの描画の終了処理なのだ～🌱
        disableSlotScissor(graphics)
        val clipBounds = getSlotClipBounds(slot)
        if (clipBounds != null) {
            val (x, y, sizeX, sizeY) = clipBounds
            graphics.enableScissor(x, y, x + sizeX, y + sizeY)
            slotScissorEnabled = true
            // ドラッグ配布中は、親の描画処理が配布先と残数も更新するのだ～🌱
            if (!isQuickCrafting) {
                // スロットから大きくはみ出すアイテムの描画も許容するため、上下左右にアイテム 1 個分の 16 px を足すのだ～🌱
                val itemBounds = IntRectangle(leftPos + slot.x, topPos + slot.y, 16, 16)
                val visibleBounds = itemBounds.grow(16).intersect(clipBounds)
                if (visibleBounds.sizeX == 0 || visibleBounds.sizeY == 0) return
            }
        }
        // 親クラスが直後に描くハイライトにもこのスロットのクリップを適用するために、クリップの着脱を変なタイミングにしているのだ～🌱
        super.renderSlot(graphics, slot)
    }

    private fun disableSlotScissor(graphics: GuiGraphicsExtractor) {
        if (!slotScissorEnabled) return
        slotScissorEnabled = false
        graphics.disableScissor()
    }

    override fun removeWidget(listener: GuiEventListener) {
        super.removeWidget(listener)
        viewAdapter.removeWidget(listener)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        viewAdapter.beforeMouseClicked()
        clearInvalidHoveredSlot(mouseX, mouseY)
        val handled = super.mouseClicked(mouseX, mouseY, button)
        viewAdapter.mouseClicked(mouseX, mouseY)
        return handled
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
        if (viewAdapter.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
        if (viewAdapter.mouseDragged(event, dx, dy)) return true
        return super.mouseDragged(event, dx, dy)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (viewAdapter.mouseReleased(mouseX, mouseY, button)) return true
        return super.mouseReleased(mouseX, mouseY, button)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (viewAdapter.mouseReleased(event)) return true
        return super.mouseReleased(event)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return viewAdapter.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (viewAdapter.keyPressed(keyCode, scanCode, modifiers)) return true
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyPressed(event: KeyEvent): Boolean {
        if (viewAdapter.keyPressed(event)) return true
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val minecraft: Minecraft = Minecraft.getInstance()
        val window: Window = minecraft.window
        val mouseX = minecraft.mouseHandler.xpos() * window.guiScaledWidth / window.screenWidth
        val mouseY = minecraft.mouseHandler.ypos() * window.guiScaledHeight / window.screenHeight
        clearInvalidHoveredSlot(mouseX, mouseY)
        // MIGRATION2612_0 ----- DELETE START ----- //
        return super.keyPressed(keyCode, scanCode, modifiers)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return super.keyPressed(event)
        // MIGRATION2612_0 +++++ ADD END +++++ */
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
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderBg(guiGraphics: GuiGraphicsExtractor, partialTick: Float, mouseX: Int, mouseY: Int) = Unit
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun renderBg(graphics: GuiGraphicsExtractor, partialTick: Float, mouseX: Int, mouseY: Int) = Unit
    // MIGRATION2612_0 +++++ ADD END +++++ */

    /** 題名とインベントリの名前もViewのツリーが描くのだ～🌱 */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderLabels(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        val graphics = guiGraphics
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun renderLabels(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // 最後のスロットのレンダリングの終了処理はここで受けるのだ～🌱
        disableSlotScissor(graphics)
    }

}
