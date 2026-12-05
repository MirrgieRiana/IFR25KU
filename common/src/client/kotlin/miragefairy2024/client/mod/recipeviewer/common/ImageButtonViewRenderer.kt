package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.ViewTexture
import miragefairy2024.mod.recipeviewer.views.ImageButtonView
import miragefairy2024.util.fire
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.sounds.SoundEvents

object ImageButtonViewRenderer : ViewRenderer<ImageButtonView, Unit> {
    override fun createState(view: ImageButtonView) = Unit

    override fun isFocusable(view: ImageButtonView, state: Slot<Unit>) = view.enabled.value

    override fun mouseClicked(view: ImageButtonView, state: Slot<Unit>, bounds: IntRectangle, mouseX: Int, mouseY: Int, button: Int): Boolean {
        if (!view.enabled.value) return false
        if (button != 0) return false
        view.onClick.fire {
            if (it()) {
                Minecraft.getInstance().soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F))
                return true
            }
        }
        return false
    }

    override fun render(view: ImageButtonView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        if (!view.enabled.value) {
            drawTexture(bounds, graphics, view.disabledTexture ?: view.texture!!)
        } else if (isHovered) {
            drawTexture(bounds, graphics, view.hoveredTexture ?: view.texture!!)
        } else {
            drawTexture(bounds, graphics, view.texture!!)
        }
    }

    private fun drawTexture(bounds: IntRectangle, graphics: GuiGraphicsExtractor, texture: ViewTexture) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            texture.id,
            bounds.x,
            bounds.y,
            texture.bounds.x.toFloat(),
            texture.bounds.y.toFloat(),
            texture.bounds.sizeX,
            texture.bounds.sizeY,
            texture.bounds.sizeX,
            texture.bounds.sizeY,
            texture.size.x,
            texture.size.y,
        )
    }

}
