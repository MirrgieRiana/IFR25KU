package miragefairy2024.client.mod.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import miragefairy2024.client.util.stack
import miragefairy2024.mod.entity.EtheroballisticBoltCard
import miragefairy2024.mod.entity.EtheroballisticBoltEntity
import miragefairy2024.util.times
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth

class EtheroballisticBoltEntityRenderer(context: EntityRendererProvider.Context) : EntityRenderer<EtheroballisticBoltEntity, BoltRenderState>(context) {
    companion object {
        val MAIN = EntityModelLayerCard(EtheroballisticBoltCard.identifier, "main", 16, 16) {
            it.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -6F, -1F, 2F, 12F, 2F), PartPose.ZERO)
        }
    }

    private val texture = "textures/entity/" * EtheroballisticBoltCard.identifier * ".png"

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
}
