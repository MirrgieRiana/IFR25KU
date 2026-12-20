/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.mod.ItemOverlay
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.BlockModelResolver
import net.minecraft.client.renderer.block.model.BlockDisplayContext
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.client.resources.model.ResolvedModel
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.function.Consumer

class OverlayItemModel private constructor(
    private val properties: ModelRenderProperties,
    private val transformation: Matrix4fc,
) : ItemModel, SpecialModelRenderer<List<OverlayItemModel.Layer>> {
    override fun update(output: ItemStackRenderState, item: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        val overlay = ItemOverlay.of(item.item) ?: return
        val layers = mutableListOf<Layer>()
        overlay.addLayers(item, Layers(output, resolver, layers))
        if (layers.isEmpty()) return
        output.appendModelIdentityElement(this)
        output.newLayer().also {
            properties.applyToLayer(it, displayContext)
            it.setLocalTransform(transformation)
            it.setupSpecialModel(this, layers)
        }
    }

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

    class Layer(
        val transformations: List<Matrix4fc>,
        val submit: (PoseStack, SubmitNodeCollector, Int, Int, Int) -> Unit,
    )

    class Layers(
        private val output: ItemStackRenderState,
        private val resolver: ItemModelResolver,
        private val layers: MutableList<Layer>,
    ) {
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
    }

    class Unbaked(val base: Identifier) : ItemModel.Unbaked {
        override fun type() = CODEC
        override fun resolveDependencies(resolver: ResolvableModel.Resolver) = resolver.markDependency(base)

        override fun bake(context: ItemModel.BakingContext, transformation: Matrix4fc): ItemModel {
            val baker: ModelBaker = context.blockModelBaker()
            val resolved: ResolvedModel = baker.getModel(base)
            val properties: ModelRenderProperties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
            // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
            val overlayTransformation: Matrix4fc = Matrix4f(transformation).translate(0.5F, 0.5F, 0.5F)
            return OverlayItemModel(properties, overlayTransformation)
        }
    }

    companion object {
        val IDENTIFIER = MirageFairy2024.identifier("item_overlay")
        val CODEC: MapCodec<Unbaked> = Identifier.CODEC.fieldOf("base").xmap(::Unbaked) { it.base }

        private val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
