package miragefairy2024.client.mod.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import miragefairy2024.client.util.stack
import miragefairy2024.mod.entity.EtheroballisticBoltCard
import miragefairy2024.mod.entity.EtheroballisticBoltEntity
import miragefairy2024.util.times
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.model.HierarchicalModel
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.MultiBufferSource
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.SubmitNodeCollector
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth

// MIGRATION2612_0 ----- DELETE START ----- //
class EtheroballisticBoltEntityRenderer(context: EntityRendererProvider.Context) : EntityRenderer<EtheroballisticBoltEntity>(context) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class EtheroballisticBoltEntityRenderer(context: EntityRendererProvider.Context) : EntityRenderer<EtheroballisticBoltEntity, BoltRenderState>(context) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val MAIN = EntityModelLayerCard(EtheroballisticBoltCard.identifier, "main", 16, 16) {
            it.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -6F, -1F, 2F, 12F, 2F), PartPose.ZERO)
        }
    }

    private val texture = "textures/entity/" * EtheroballisticBoltCard.identifier * ".png"

    // MIGRATION2612_0 ----- DELETE START ----- //
    private val renderState = BoltRenderState()

    private val model = object : HierarchicalModel<EtheroballisticBoltEntity>() {
        private val modelPart: ModelPart = context.bakeLayer(MAIN.entityModelLayer)
        override fun setupAnim(entity: EtheroballisticBoltEntity, limbAngle: Float, limbDistance: Float, animationProgress: Float, headYaw: Float, headPitch: Float) = Unit
        override fun root() = modelPart
    }

    override fun getTextureLocation(entity: EtheroballisticBoltEntity) = texture

    override fun render(entity: EtheroballisticBoltEntity, yaw: Float, tickDelta: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int) {
        renderState.yRotation = (Mth.lerp(tickDelta, entity.yRotO, entity.yRot) - 90.0F) / 180F * Mth.PI
        renderState.zRotation = (Mth.lerp(tickDelta, entity.xRotO, entity.xRot) / 180F - 0.5F) * Mth.PI

        matrices.stack {
            matrices.mulPose(Axis.YP.rotation(renderState.yRotation))
            matrices.mulPose(Axis.ZP.rotation(renderState.zRotation))

            model.setupAnim(entity, tickDelta, 0.0F, -0.1F, 0.0F, 0.0F)
            val vertexConsumer = vertexConsumers.getBuffer(model.renderType(texture))
            model.renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF.toInt())
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val renderType: RenderType = RenderTypes.entityCutout(texture)
    private val modelPart: ModelPart = context.bakeLayer(MAIN.entityModelLayer)

    override fun createRenderState() = BoltRenderState()

    override fun extractRenderState(entity: EtheroballisticBoltEntity, state: BoltRenderState, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.yRotation = (Mth.lerp(partialTicks, entity.yRotO, entity.yRot) - 90.0F) / 180F * Mth.PI
        state.zRotation = (Mth.lerp(partialTicks, entity.xRotO, entity.xRot) / 180F - 0.5F) * Mth.PI
    }

    override fun submit(state: BoltRenderState, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, camera: CameraRenderState) {
        poseStack.stack {
            poseStack.mulPose(Axis.YP.rotation(state.yRotation))
            poseStack.mulPose(Axis.ZP.rotation(state.zRotation))
            submitNodeCollector.submitModelPart(modelPart, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor)
        }
        super.submit(state, poseStack, submitNodeCollector, camera)
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
