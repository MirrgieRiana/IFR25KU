package miragefairy2024.client.mod.recipeviewer.common

import com.mojang.blaze3d.platform.InputConstants
import miragefairy2024.client.mod.recipeviewer.RenderOverflow
import miragefairy2024.client.mod.recipeviewer.ViewRenderer
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.view.x2
import miragefairy2024.mod.recipeviewer.view.y2
import miragefairy2024.mod.recipeviewer.views.GhostRecipeItemView
import miragefairy2024.util.isNotEmpty
import mirrg.kotlin.helium.Slot
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Util
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
import net.minecraft.world.item.ItemStack
import org.lwjgl.glfw.GLFW

object GhostRecipeItemViewRenderer : ViewRenderer<GhostRecipeItemView, Double> {
    override fun createState(view: GhostRecipeItemView) = 0.0

    override fun getRenderOverflow(view: GhostRecipeItemView, bounds: IntRectangle) = RenderOverflow.UNBOUNDED

    override fun render(view: GhostRecipeItemView, state: Slot<Double>, bounds: IntRectangle, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, isHovered: Boolean, delta: Float, isFocused: Boolean) {
        val minecraft: Minecraft = Minecraft.getInstance()
        if (!minecraft.hasControlDown()) state.value += minecraft.deltaTracker.gameTimeDeltaTicks

        val itemStack = if (view.itemStacks.isEmpty()) ItemStack.EMPTY else view.itemStacks[(state.value / 30.0).toInt() % view.itemStacks.size]
        if (view.showOverlay) {
            graphics.fill(bounds.x, bounds.y, bounds.x2, bounds.y2, view.overlayArgb)
        }
        if (view.showItemStack) {
            graphics.fakeItem(itemStack, bounds.x, bounds.y)
            graphics.fill(bounds.x, bounds.y, bounds.x2, bounds.y2, 0x60FFFFFF)
            graphics.itemDecorations(minecraft.font, itemStack, bounds.x, bounds.y)
            if (isHovered && itemStack.isNotEmpty) {
                graphics.setTooltipForNextFrame(minecraft.font, itemStack, mouseX, mouseY)
            }
        }
    }

}
