package miragefairy2024.client.mod.recipeviewer.common

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.systems.RenderSystem
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.TooltipBackgroundView
import mirrg.kotlin.helium.Slot
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil

object TooltipBackgroundViewRenderer : ViewRenderer<TooltipBackgroundView, Unit> {
    override fun createState(view: TooltipBackgroundView) = Unit
    override fun render(view: TooltipBackgroundView, state: Slot<Unit>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        // 左右・上下の枠線が重ならずに収まる最小寸法は 4 × 4 GUI 単位なのだ～🌱
        if (bounds.sizeX < 4 || bounds.sizeY < 4) return
        // MIGRATION2612_0 ----- DELETE START ----- //
        @Suppress("DEPRECATION")
        graphics.drawManaged {
            RenderSystem.enableBlend()
            RenderSystem.defaultBlendFunc()
            TooltipRenderUtil.renderTooltipBackground(
                graphics,
                bounds.x + 4,
                bounds.y + 4,
                bounds.sizeX - 8,
                bounds.sizeY - 8,
                0,
            )
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        TooltipRenderUtil.extractTooltipBackground(
            graphics,
            bounds.x + 4,
            bounds.y + 4,
            bounds.sizeX - 8,
            bounds.sizeY - 8,
            null,
        )
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
