package miragefairy2024.client.mod.recipeviewer

import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import miragefairy2024.util.SubscribableBuffer
import miragefairy2024.util.plusAssign
import mirrg.kotlin.helium.Slot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component

interface ViewRenderer<in V : PlaceableView, S> {
    fun createState(view: V): S
    fun isFocusable(view: V, state: Slot<S>) = false
    fun getNarrationLabel(view: V): Component? = null
    fun mouseClicked(view: V, state: Slot<S>, bounds: IntRectangle, mouseX: Int, mouseY: Int, button: Int) = false
    fun keyPressed(view: V, state: Slot<S>, bounds: IntRectangle, keyCode: Int, scanCode: Int, modifiers: Int) = false
    fun getRenderOverflow(view: V, bounds: IntRectangle) = RenderOverflow.NONE
    fun render(view: V, state: Slot<S>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) = Unit
}

object ViewRendererRegistry {
    val registry = SubscribableBuffer<Entry<*, *>>()

    fun <V : PlaceableView, S> register(viewClass: Class<V>, viewRenderer: ViewRenderer<V, S>) {
        registry += Entry(viewClass, viewRenderer)
    }

    class Entry<V : PlaceableView, S>(val viewClass: Class<V>, val viewRenderer: ViewRenderer<V, S>)
}
