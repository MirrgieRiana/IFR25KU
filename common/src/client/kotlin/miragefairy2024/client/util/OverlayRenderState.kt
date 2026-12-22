package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f

class OverlayRenderState(
    private val matrices: PoseStack,
    private val collector: SubmitNodeCollector,
    private val light: Int,
    private val overlay: Int,
    private val outlineColor: Int,
) {
    fun addItem(state: ItemStackRenderState, vararg transformations: Matrix4f) {
        transformations.forEach { transformation ->
            matrices.stack {
                matrices.mulPose(transformation)
                state.submit(matrices, collector, light, overlay, outlineColor)
            }
        }
    }
}
