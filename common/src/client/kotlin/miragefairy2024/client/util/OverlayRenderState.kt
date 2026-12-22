package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.util.createItemStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f

class OverlayRenderState(
    private val matrices: PoseStack,
    private val vertexConsumers: MultiBufferSource,
    private val light: Int,
    private val overlay: Int,
) {
    fun addItem(stack: ItemStack, vararg transformations: Matrix4f) {
        val model: BakedModel = Minecraft.getInstance().itemRenderer.getModel(stack, null, null, 0)
        transformations.forEach { transformation ->
            renderModel(stack, model, transformation)
        }
    }

    fun addBlock(blockState: BlockState, transformation: Matrix4f) {
        val model: BakedModel = Minecraft.getInstance().blockRenderer.getBlockModel(blockState)
        // アイテムを持たないブロックも従来と同じ描画タイプで描くため、ItemRenderer にはダミーの土を渡すのだ～🌱
        renderModel(Items.DIRT.createItemStack(), model, transformation)
    }

    private fun renderModel(stack: ItemStack, model: BakedModel, transformation: Matrix4f) {
        matrices.stack {
            matrices.mulPose(transformation)
            Minecraft.getInstance().itemRenderer.render(stack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, model)
        }
    }
}
