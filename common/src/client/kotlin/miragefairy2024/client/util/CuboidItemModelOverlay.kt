/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.util

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Transformation
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.mod.addFairyStatueOverlay
import miragefairy2024.client.mod.fairyquest.addFairyQuestOverlay
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.model.BlockDisplayContext
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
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
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.Optional
import java.util.function.Consumer

class CuboidItemModelOverlay private constructor(
    private val baseModel: ItemModel,
    private val properties: ModelRenderProperties,
    private val transformation: Matrix4fc,
    private val overlay: Overlay,
) : ItemModel, SpecialModelRenderer<List<CuboidItemModelOverlay.Layer>> {
    override fun update(output: ItemStackRenderState, item: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        baseModel.update(output, item, resolver, displayContext, level, owner, seed)
        val layers = mutableListOf<Layer>()
        overlay.addLayers(item, Layers(output, resolver, layers))
        if (layers.isEmpty()) return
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
            Minecraft.getInstance().blockModelResolver.update(blockModelRenderState, blockState, BLOCK_DISPLAY_CONTEXT)
            if (animated) output.setAnimated()
            output.appendModelIdentityElement(blockState)
            addLayer(listOf(transformation), blockModelRenderState::submit)
        }

        private fun addLayer(transformations: List<Matrix4fc>, submit: (PoseStack, SubmitNodeCollector, Int, Int, Int) -> Unit) {
            output.appendModelIdentityElement(transformations)
            layers += Layer(transformations, submit)
        }
    }

    enum class Overlay(private val id: String, val addLayers: (ItemStack, Layers) -> Unit) : StringRepresentable {
        FAIRY_STATUE("fairy_statue", ::addFairyStatueOverlay),
        FAIRY_QUEST_CARD("fairy_quest_card", ::addFairyQuestOverlay),
        ;

        override fun getSerializedName() = id
    }

    private class Unbaked(val source: CuboidItemModelWrapper.Unbaked, val overlay: Overlay) : ItemModel.Unbaked {
        override fun type() = CODEC
        override fun resolveDependencies(resolver: ResolvableModel.Resolver) = source.resolveDependencies(resolver)

        override fun bake(context: ItemModel.BakingContext, transformation: Matrix4fc): ItemModel {
            val baker: ModelBaker = context.blockModelBaker()
            val resolved: ResolvedModel = baker.getModel(source.model())
            val properties: ModelRenderProperties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
            // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
            val overlayTransformation: Matrix4fc = Matrix4f(Transformation.compose(transformation, source.transformation())).translate(0.5F, 0.5F, 0.5F)
            return CuboidItemModelOverlay(source.bake(context, transformation), properties, overlayTransformation, overlay)
        }
    }

    companion object {
        val IDENTIFIER = MirageFairy2024.identifier("cuboid_item_model_overlay")
        val CODEC: MapCodec<out ItemModel.Unbaked> = RecordCodecBuilder.mapCodec<Unbaked> { instance ->
            instance.group(
                CuboidItemModelWrapper.Unbaked.MAP_CODEC.forGetter { it.source },
                StringRepresentable.fromEnum { Overlay.entries.toTypedArray() }.fieldOf("overlay").forGetter { it.overlay },
            ).apply(instance, ::Unbaked)
        }

        private val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()

        fun createModel(modelIdentifier: Identifier, overlay: Overlay): ItemModel.Unbaked = Unbaked(CuboidItemModelWrapper.Unbaked(modelIdentifier, Optional.empty(), emptyList()), overlay)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
