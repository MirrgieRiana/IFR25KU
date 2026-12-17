package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.PlaceableView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.gui.ComponentPath
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.FocusNavigationEvent
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component

class VanillaViewRendererWidget<V : PlaceableView, S>(private val renderer: ViewRenderer<V, S>, private val view: V, private var bounds2: IntRectangle) :
    AbstractWidget(bounds2.x, bounds2.y, bounds2.sizeX, bounds2.sizeY, Component.empty()) {

    private val state = Slot(renderer.createState(view))

    private val pressedButtons = mutableSetOf<Int>()

    override fun setPosition(x: Int, y: Int) {
        super.setPosition(x, y)
        bounds2 = IntRectangle(x, y, width, height)
    }

    fun getRenderOverflow() = renderer.getRenderOverflow(view, bounds2)

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun renderWidget(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = renderer.render(view, state, bounds2, graphics, mouseX, mouseY, isHovered, partialTick, isActive && isFocused)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = renderer.render(view, state, bounds2, graphics, mouseX, mouseY, isHovered, partialTick, isActive && isFocused)
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val mouseX = event.x()
        val mouseY = event.y()
        val button = event.button()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // 前回の解放が届かなかった場合も、今回の押下で状態を更新するのだ～🌱
        pressedButtons -= button
        if (!isMouseOver(mouseX, mouseY)) return false
        if (renderer.mouseClicked(view, state, bounds2, mouseX.toInt(), mouseY.toInt(), button)) {
            // 実際にクリックを消費した場合のみ、押下中にするのだ～🌱
            pressedButtons += button
            return true
        }
        return false
    }

    // クリックを消費しているときは、ドラッグも消費するのだ～🌱
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double) = button in pressedButtons
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double) = event.button() in pressedButtons
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // クリックを消費しているときは、離すイベントも消費するのだ～🌱
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int) = pressedButtons.remove(button)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun mouseReleased(event: MouseButtonEvent) = pressedButtons.remove(event.button())
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int) = renderer.keyPressed(view, state, bounds2, keyCode, scanCode, modifiers)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun keyPressed(event: KeyEvent) = renderer.keyPressed(view, state, bounds2, event.key(), event.scancode(), event.modifiers())
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun nextFocusPath(event: FocusNavigationEvent): ComponentPath? {
        if (!renderer.isFocusable(view, state)) return null
        return super.nextFocusPath(event)
    }

    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) {
        val narrationLabel = renderer.getNarrationLabel(view) ?: return
        narrationElementOutput.add(NarratedElementType.TITLE, narrationLabel)
    }

}
