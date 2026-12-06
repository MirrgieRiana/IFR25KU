package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.ImageView
import mirrg.kotlin.helium.Slot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */

object ImageViewRenderer : ViewRenderer<ImageView, Unit> {
    override fun createState(view: ImageView) = Unit
    override fun render(view: ImageView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        graphics.blit(
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            RenderPipelines.GUI_TEXTURED,
            // MIGRATION2612_0 +++++ ADD END +++++ */
            view.texture.id,
            bounds.x,
            bounds.y,
            view.texture.bounds.x.toFloat(),
            view.texture.bounds.y.toFloat(),
            view.texture.bounds.sizeX,
            view.texture.bounds.sizeY,
            view.texture.size.x,
            view.texture.size.y,
        )
    }
}
