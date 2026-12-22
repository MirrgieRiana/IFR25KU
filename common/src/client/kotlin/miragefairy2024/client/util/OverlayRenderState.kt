package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.resources.model.BakedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.BlockModelResolver
import net.minecraft.client.renderer.block.model.BlockDisplayContext
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import org.joml.Matrix4f
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.function.Consumer
// MIGRATION2612_0 +++++ ADD END +++++ */

class OverlayRenderState(
    // MIGRATION2612_0 ----- DELETE START ----- //
    private val matrices: PoseStack,
    private val vertexConsumers: MultiBufferSource,
    private val light: Int,
    private val overlay: Int,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val output: ItemStackRenderState,
    private val resolver: ItemModelResolver,
    // MIGRATION2612_0 +++++ ADD END +++++ */
) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun addItem(stack: ItemStack, vararg transformations: Matrix4f) {
        val itemRenderer: ItemRenderer = Minecraft.getInstance().itemRenderer
        val model: BakedModel = itemRenderer.getModel(stack, null, null, 0)
        transformations.forEach { transformation ->
            matrices.stack {
                matrices.mulPose(transformation)
                itemRenderer.render(stack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, model)
            }
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private class Layer(
        val transformations: List<Matrix4fc>,
        val submit: (PoseStack, SubmitNodeCollector, Int, Int, Int) -> Unit,
    )

    private val layers = mutableListOf<Layer>()

    fun addItem(stack: ItemStack, vararg transformations: Matrix4fc) {
        val itemStackRenderState = TrackingItemStackRenderState()
        resolver.updateForTopItem(itemStackRenderState, stack, ItemDisplayContext.GUI, null, null, 0)
        if (itemStackRenderState.isAnimated) output.setAnimated()
        output.appendModelIdentityElement(itemStackRenderState.modelIdentity)
        addLayer(transformations.asList(), itemStackRenderState::submit)
    }

    fun addBlock(blockState: BlockState, transformation: Matrix4fc, animated: Boolean) {
        val blockModelRenderState = BlockModelRenderState()
        BlockModelResolver(Minecraft.getInstance().modelManager).update(blockModelRenderState, blockState, BLOCK_DISPLAY_CONTEXT)
        if (animated) output.setAnimated()
        output.appendModelIdentityElement(blockState)
        addLayer(listOf(transformation), blockModelRenderState::submit)
    }

    private fun addLayer(transformations: List<Matrix4fc>, submit: (PoseStack, SubmitNodeCollector, Int, Int, Int) -> Unit) {
        output.appendModelIdentityElement(transformations)
        layers += Layer(transformations, submit)
    }

    fun setupLayer(model: ItemModel, configure: (ItemStackRenderState.LayerRenderState) -> Unit) {
        if (layers.isEmpty()) return
        output.appendModelIdentityElement(model)
        output.newLayer().also {
            configure(it)
            it.setupSpecialModel(Renderer, layers)
        }
    }

    private object Renderer : SpecialModelRenderer<List<Layer>> {
        // 描画用データは、ItemModelResolver を使える update からレイヤーへ直接渡すのだ～🌱
        override fun extractArgument(stack: ItemStack): List<Layer>? = null
        override fun getExtents(output: Consumer<Vector3fc>) = Unit

        override fun submit(argument: List<Layer>?, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, lightCoords: Int, overlayCoords: Int, hasFoil: Boolean, outlineColor: Int) {
            if (argument == null) return
            argument.forEach { layer ->
                layer.transformations.forEach { transformation ->
                    poseStack.stack {
                        poseStack.mulPose(transformation)
                        layer.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor)
                    }
                }
            }
        }
    }

    companion object {
        private val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
