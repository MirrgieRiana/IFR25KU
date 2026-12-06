package miragefairy2024.client.mod.recipeviewer.common

/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.platform.InputConstants
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.x2
import miragefairy2024.mod.recipeviewer.view.y2
import miragefairy2024.mod.recipeviewer.views.GhostRecipeItemView
import miragefairy2024.util.isNotEmpty
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.renderer.RenderType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.Util
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.lwjgl.glfw.GLFW
// MIGRATION2612_0 +++++ ADD END +++++ */

object GhostRecipeItemViewRenderer : ViewRenderer<GhostRecipeItemView, Double> {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val pauseKeys = if (Util.getPlatform() == Util.OS.OSX) {
        Pair(GLFW.GLFW_KEY_LEFT_SUPER, GLFW.GLFW_KEY_RIGHT_SUPER)
    } else {
        Pair(GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL)
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun createState(view: GhostRecipeItemView) = 0.0

    override fun getRenderOverflow(view: GhostRecipeItemView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: GhostRecipeItemView, state: Slot<Double>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        val minecraft: Minecraft = Minecraft.getInstance()
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (!Screen.hasControlDown()) state.value += minecraft.timer.realtimeDeltaTicks
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val (leftControl, rightControl) = pauseKeys
        if (!InputConstants.isKeyDown(minecraft.window, leftControl) && !InputConstants.isKeyDown(minecraft.window, rightControl)) {
            state.value += minecraft.deltaTracker.realtimeDeltaTicks
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */

        val itemStack = if (view.itemStacks.isEmpty()) ItemStack.EMPTY else view.itemStacks[(state.value / 30.0).toInt() % view.itemStacks.size]
        if (view.showOverlay) {
            graphics.fill(bounds.x, bounds.y, bounds.x2, bounds.y2, view.overlayArgb)
        }
        if (view.showItemStack) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.renderFakeItem(itemStack, bounds.x, bounds.y)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.fakeItem(itemStack, bounds.x, bounds.y)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            graphics.fill(RenderType.guiGhostRecipeOverlay(), bounds.x, bounds.y, bounds.x2, bounds.y2, 0x60FFFFFF)
            // MIGRATION2612_0 ----- DELETE START ----- //
            graphics.renderItemDecorations(minecraft.font, itemStack, bounds.x, bounds.y)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            graphics.itemDecorations(minecraft.font, itemStack, bounds.x, bounds.y)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            if (isHovered && itemStack.isNotEmpty) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                minecraft.screen?.setTooltipForNextRenderPass(Screen.getTooltipFromItem(minecraft, itemStack).map { it.visualOrderText })
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                if (minecraft.screen != null) {
                    graphics.setTooltipForNextFrame(minecraft.font, Screen.getTooltipFromItem(minecraft, itemStack).map { it.visualOrderText }, DefaultTooltipPositioner.INSTANCE, mouseX, mouseY, true)
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }

}
