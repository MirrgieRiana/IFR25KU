package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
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
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.Item
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
// MIGRATION2612_0 ----- DELETE START ----- //
import org.joml.Matrix4f
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.function.Consumer
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
fun registerItemOverlay(matches: (Item) -> Boolean, addLayers: (ItemStack, OverlayRenderState) -> Unit) {
    RenderItemHandler.listeners.add { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (!matches(stack.item)) return@add
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
            addLayers(stack, OverlayRenderState(matrices, vertexConsumers, light, overlay))
        }
    }
}

// MIGRATION2612_0 ----- DELETE END ----- //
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
        matrices.forEachTransformation(transformations) {
            itemRenderer.render(stack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, model)
        }
    }

    fun addBlock(blockState: BlockState, vararg transformations: Matrix4f) {
        matrices.forEachTransformation(transformations) {
            Minecraft.getInstance().blockRenderer.renderSingleBlock(blockState, matrices, vertexConsumers, light, overlay)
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

    fun addBlock(blockState: BlockState, animated: Boolean, vararg transformations: Matrix4fc) {
        val blockModelRenderState = BlockModelRenderState()
        BlockModelResolver(Minecraft.getInstance().modelManager).update(blockModelRenderState, blockState, BLOCK_DISPLAY_CONTEXT)
        if (animated) output.setAnimated()
        output.appendModelIdentityElement(blockState)
        addLayer(transformations.asList(), blockModelRenderState::submit)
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
                poseStack.forEachTransformation(layer.transformations) {
                    layer.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor)
                }
            }
        }
    }

    companion object {
        private val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

// MIGRATION2612_0 ----- DELETE START ----- //
private inline fun PoseStack.forEachTransformation(transformations: Array<out Matrix4f>, render: () -> Unit) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private inline fun PoseStack.forEachTransformation(transformations: List<Matrix4fc>, render: () -> Unit) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    transformations.forEach { transformation ->
        this.stack {
            this.mulPose(transformation)
            render()
        }
    }
}
