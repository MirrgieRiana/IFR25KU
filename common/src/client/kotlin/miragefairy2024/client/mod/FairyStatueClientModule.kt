package miragefairy2024.client.mod

import miragefairy2024.ModContext
import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.client.util.stack
import miragefairy2024.mixin.client.api.RenderItemHandler
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
import org.joml.Matrix4f

private val FAIRY_TRANSFORMATION: Matrix4f = Matrix4f().scaling(0.5F)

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
}
