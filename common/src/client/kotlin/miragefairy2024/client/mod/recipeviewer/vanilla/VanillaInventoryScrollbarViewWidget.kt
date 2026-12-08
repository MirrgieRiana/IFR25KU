package miragefairy2024.client.mod.recipeviewer.vanilla

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.util.drawNinePatchImage
import miragefairy2024.client.util.stack
import miragefairy2024.mod.NinePatchTextureCard
import miragefairy2024.mod.recipeviewer.view.IntRectangle
import miragefairy2024.mod.recipeviewer.views.InventoryScrollbarView
import miragefairy2024.mod.recipeviewer.views.XInventoryScrollbarView
import miragefairy2024.mod.recipeviewer.views.YInventoryScrollbarView
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Mth
import org.joml.Matrix3x2fStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.lwjgl.glfw.GLFW
import kotlin.math.roundToInt

abstract class VanillaInventoryScrollbarViewWidget(view: InventoryScrollbarView, bounds: IntRectangle) : VanillaScrollbarViewWidget<InventoryScrollbarView>(view, bounds) {

    protected fun renderVerticalScrollbar(guiGraphics: GuiGraphicsExtractor, x: Int, y: Int) {
        val range = evaluateScrollRange()
        val scrollable = range.start < range.endInclusive
        val start = evaluateThumbPosition().roundToInt()
        val length = evaluateThumbLength()

        // 背景の描画
        guiGraphics.drawNinePatchImage(IntRectangle(x, y, scrollbarThickness, scrollbarLength), NinePatchTextureCard.INVENTORY_SCROLLBAR_BACKGROUND)

        // つまみの描画
        val ninePatchTextureCard = if (scrollable) NinePatchTextureCard.INVENTORY_SCROLLBAR_SCROLLER else NinePatchTextureCard.INVENTORY_SCROLLBAR_SCROLLER_DISABLED
        val thumbX = x + 1
        val thumbY = y + start + 1
        val thumbWidth = scrollbarThickness - 2
        val thumbHeight = length - 2
        // 狭すぎる場合はつまみを描画しないのだ～🌱
        if (thumbWidth >= 4 && thumbHeight >= 4) {
            guiGraphics.drawNinePatchImage(IntRectangle(thumbX, thumbY, thumbWidth, thumbHeight), ninePatchTextureCard)
        }

    }

}

class VanillaXInventoryScrollbarViewWidget(view: XInventoryScrollbarView, bounds: IntRectangle) : VanillaInventoryScrollbarViewWidget(view, bounds) {

    // 領域とサイズなのだ～🌱

    override val scrollbarLength get() = width
    override val scrollbarThickness get() = height


    // スクロール操作なのだ～🌱

    override val backwardKey get() = GLFW.GLFW_KEY_LEFT
    override val forwardKey get() = GLFW.GLFW_KEY_RIGHT

    override fun getMousePosition(mouseX: Double, mouseY: Double) = mouseX - x
    override fun getDragAmount(dragX: Double, dragY: Double) = dragX

    // 横方向の入力がない場合は、縦方向のホイール入力で横スクロールするのだ～🌱
    override fun getScrollAmount(scrollX: Double, scrollY: Double) = if (scrollX != 0.0) scrollX else scrollY

    override fun renderScrollbar(guiGraphics: GuiGraphicsExtractor) {
        if (scrollbarThickness < 2 || scrollbarLength < 2) return
        // MIGRATION2612_0 ----- DELETE START ----- //
        val pose: PoseStack = guiGraphics.pose()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val pose: Matrix3x2fStack = guiGraphics.pose()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        pose.stack {
            // MIGRATION2612_0 ----- DELETE START ----- //
            pose.translate(x.toFloat(), (y + height).toFloat(), 0F)
            pose.mulPose(Axis.ZN.rotationDegrees(90F))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            pose.translate(x.toFloat(), (y + height).toFloat())
            pose.rotate(-Mth.HALF_PI)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            renderVerticalScrollbar(guiGraphics, 0, 0)
        }
    }

}

class VanillaYInventoryScrollbarViewWidget(view: YInventoryScrollbarView, bounds: IntRectangle) : VanillaInventoryScrollbarViewWidget(view, bounds) {

    // 領域とサイズなのだ～🌱

    override val scrollbarLength get() = height
    override val scrollbarThickness get() = width


    // スクロール操作なのだ～🌱

    override val backwardKey get() = GLFW.GLFW_KEY_UP
    override val forwardKey get() = GLFW.GLFW_KEY_DOWN

    override fun getMousePosition(mouseX: Double, mouseY: Double) = mouseY - y
    override fun getDragAmount(dragX: Double, dragY: Double) = dragY
    override fun getScrollAmount(scrollX: Double, scrollY: Double) = scrollY

    override fun renderScrollbar(guiGraphics: GuiGraphicsExtractor) {
        if (scrollbarThickness < 2 || scrollbarLength < 2) return
        renderVerticalScrollbar(guiGraphics, x, y)
    }

}
