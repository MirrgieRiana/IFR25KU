package miragefairy2024.client.mod

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.util.OverlayRenderState
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.util.stack
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.joml.Matrix4f

private val FAIRY_TRANSFORMATION: Matrix4f = Matrix4f().scaling(0.5F)

// MIGRATION2612_0 ----- DELETE START ----- //
context(_: ModContext)
fun initFairyStatueClientModule() {
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack.item !is FairyStatueBlockItem) return@RenderItemHandler
        val motif = stack.getFairyMotif()
        val itemStack = motif?.createFairyItemStack() ?: return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
            val layers = OverlayRenderState(matrices, vertexConsumers, light, overlay)
            layers.addItem(itemStack, FAIRY_TRANSFORMATION)
        }
    }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun addFairyStatueOverlay(stack: ItemStack, layers: OverlayRenderState) {
    if (stack.item !is FairyStatueBlockItem) return
    val fairy = stack.getFairyMotif()?.createFairyItemStack() ?: return
    layers.addItem(fairy, FAIRY_TRANSFORMATION)
// MIGRATION2612_0 +++++ ADD END +++++ */
}
