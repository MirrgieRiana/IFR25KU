package miragefairy2024.client.mod.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import miragefairy2024.client.util.stack
import miragefairy2024.mod.entity.EtheroballisticBoltCard
import miragefairy2024.mod.entity.EtheroballisticBoltEntity
import miragefairy2024.util.times
import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth

class EtheroballisticBoltEntityRenderer(context: EntityRendererProvider.Context) : EntityRenderer<EtheroballisticBoltEntity>(context) {
    companion object {
        val MAIN = EntityModelLayerCard(EtheroballisticBoltCard.identifier, "main", 16, 16) {
            it.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -6F, -1F, 2F, 12F, 2F), PartPose.ZERO)
        }
    }

    private val texture = "textures/entity/" * EtheroballisticBoltCard.identifier * ".png"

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
}
