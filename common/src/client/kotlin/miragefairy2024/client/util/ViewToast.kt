package miragefairy2024.client.util

import miragefairy2024.client.mod.recipeviewer.renderingProxy
import miragefairy2024.client.mod.recipeviewer.vanilla.VANILLA_VIEW_PLACER_REGISTRY
import miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapter
import miragefairy2024.client.mod.recipeviewer.vanilla.ViewAdapterHost
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.View
import miragefairy2024.util.Remover
import net.minecraft.client.Minecraft
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.Font
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.toasts.Toast
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.components.toasts.ToastComponent as ToastManager
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.components.toasts.ToastManager
// MIGRATION2612_0 +++++ ADD END +++++ */

/** View を Screen なしで表示するトーストなのだ～🌱 */
class ViewToast(rootView: View) : Toast {

    private class WidgetSlot(val widget: AbstractWidget)

    private val widgetSlots = mutableListOf<WidgetSlot>()
    private var size = IntPoint.ZERO
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private var visibility = Toast.Visibility.SHOW
    // MIGRATION2612_0 +++++ ADD END +++++ */

    private val viewAdapter = ViewAdapter(object : ViewAdapterHost {

        override fun getRenderingProxy() = renderingProxy
        override fun getViewPlacerRegistry() = VANILLA_VIEW_PLACER_REGISTRY

        override fun getScreen() = null
        override fun canPlaceMenuSlots() = false
        override fun getRegionSizeX() = 1000
        override fun getRegionSizeY() = 1000

        override fun createRootView(screenEventSource: ScreenEventSource) = rootView

        override fun getUiOffset() = IntPoint.ZERO
        override fun setUiSize(uiSize: IntPoint) = run { size = uiSize }

        override fun init() {
            widgetSlots.clear()
        }

        override fun addRenderableWidget(widget: AbstractWidget): Remover {
            val widgetSlot = WidgetSlot(widget)
            widgetSlots += widgetSlot
            return Remover { widgetSlots -= widgetSlot }
        }

        override fun addRenderableOnly(widget: AbstractWidget) = addRenderableWidget(widget)

        override fun registerMenuSlotPlacement(slotId: Int, clipBounds: () -> IntRectangle?) = throw UnsupportedOperationException("Menu slots cannot be registered in this host")

    })

    init {
        viewAdapter.init()
    }

    override fun width() = size.x
    override fun height() = size.y

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun render(guiGraphics: GuiGraphicsExtractor, toastComponent: ToastManager, timeSinceLastVisible: Long): Toast.Visibility {
        viewAdapter.beforeRender()
        val partialTick = Minecraft.getInstance().timer.getGameTimeDeltaPartialTick(true)
        widgetSlots.forEach {
            it.widget.render(guiGraphics, -1000, -1000, partialTick)
        }
        return if (timeSinceLastVisible >= 5000.0 * toastComponent.notificationDisplayTimeMultiplier) Toast.Visibility.HIDE else Toast.Visibility.SHOW
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getWantedVisibility() = visibility

    override fun update(toastManager: ToastManager, timeSinceLastVisible: Long) {
        visibility = if (timeSinceLastVisible >= 5000.0 * toastManager.notificationDisplayTimeMultiplier) Toast.Visibility.HIDE else Toast.Visibility.SHOW
    }

    override fun extractRenderState(guiGraphics: GuiGraphicsExtractor, font: Font, timeSinceLastVisible: Long) {
        viewAdapter.beforeRender()
        val partialTick = Minecraft.getInstance().deltaTracker.getGameTimeDeltaPartialTick(true)
        widgetSlots.forEach {
            it.widget.extractRenderState(guiGraphics, -1000, -1000, partialTick)
        }
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

}
