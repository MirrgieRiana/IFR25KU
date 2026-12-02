package miragefairy2024.client.mod.recipeviewer.common

import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.ImageView
import mirrg.kotlin.helium.Slot
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor // MIGRATION2612_868_ReplaceImport net.minecraft.client.gui.GuiGraphicsExtractor

object ImageViewRenderer : ViewRenderer<ImageView, Unit> {
    override fun createState(view: ImageView) = Unit
    override fun render(view: ImageView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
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
