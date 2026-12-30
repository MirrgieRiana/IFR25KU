package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.mixin.client.api.RenderItemHandler
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f

fun registerItemOverlay(matches: (Item) -> Boolean, addLayers: (ItemStack, OverlayRenderState) -> Unit) {
    RenderItemHandler.listeners.add { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (!matches(stack.item)) return@add
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
            addLayers(stack, OverlayRenderState(matrices, vertexConsumers, light, overlay))
        }
    }
}

class OverlayRenderState(
    private val matrices: PoseStack,
    private val vertexConsumers: MultiBufferSource,
    private val light: Int,
    private val overlay: Int,
) {
    fun addItem(stack: ItemStack, vararg transformations: Matrix4f) {
        val itemRenderer: ItemRenderer = Minecraft.getInstance().itemRenderer
        val model: BakedModel = itemRenderer.getModel(stack, null, null, 0)
        matrices.forEachTransformation(transformations) {
            itemRenderer.render(stack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, model)
        }
    }

    fun addBlock(blockState: BlockState, vararg transformations: Matrix4f) {
        matrices.forEachTransformation(transformations) {
            Minecraft.getInstance().blockRenderer.renderSingleBlock(blockState, matrices, vertexConsumers, light, overlay)
        }
    }
}

private inline fun PoseStack.forEachTransformation(transformations: Array<out Matrix4f>, render: () -> Unit) {
    transformations.forEach { transformation ->
        this.stack {
            this.mulPose(transformation)
            render()
        }
    }
}
