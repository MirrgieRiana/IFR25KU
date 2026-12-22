package miragefairy2024.client.mod.entity

import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.sqrt
import miragefairy2024.mod.entity.ChaosCubeCard
import miragefairy2024.mod.entity.ChaosCubeEntity
import miragefairy2024.util.times
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.util.Mth
import org.joml.Matrix3d
import org.joml.Quaterniond
import org.joml.Quaternionf

class ChaosCubeEntityRenderer(context: EntityRendererProvider.Context) : MobRenderer<ChaosCubeEntity, ChaosCubeRenderState, ChaosCubeEntityModel>(context, ChaosCubeEntityModel(context.bakeLayer(ROOT.entityModelLayer)), 0.5F) {
    companion object {
        private val ROLL = atan(sqrt(2.0F) / 2.0F)
        private val PITCH = 45.0F / 180F * Mth.PI

        val ROOT = EntityModelLayerCard(ChaosCubeCard.identifier, "root", 64, 64) { root ->
            val spin = root.addOrReplaceChild("spin", CubeListBuilder.create(), PartPose.offset(0F, 8F, 0F))
            val tilt = spin.addOrReplaceChild("tilt", CubeListBuilder.create(), PartPose.rotation(PITCH, 0F, ROLL))
            (0..1).forEach { x ->
                (0..1).forEach { y ->
                    (0..1).forEach { z ->
                        val part = tilt.addOrReplaceChild(
                            "part${x * 4 + y * 2 + z}",
                            CubeListBuilder.create(),
                            PartPose.ZERO,
                        )
                        part.addOrReplaceChild(
                            "cube",
                            CubeListBuilder.create().texOffs(0 + x * 20, 0 + y * 20 + (1 - z) * 10).addBox(0F, 0F, 0F, 5F, 5F, 5F),
                            PartPose.offset(-5.5F + 6F * x, -5.5F + 6F * y, -5.5F + 6F * z),
                        )
                    }
                }
            }
        }
    }

    private val texture = "textures/entity/" * ChaosCubeCard.identifier * ".png"

    override fun getTextureLocation(state: ChaosCubeRenderState) = texture

    override fun createRenderState() = ChaosCubeRenderState()

    override fun extractRenderState(entity: ChaosCubeEntity, state: ChaosCubeRenderState, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.updateSegments(entity)
    }
}

class ChaosCubeRenderState : LivingEntityRenderState() {
    val rotations = Array(8) { Quaternionf() }

    fun updateSegments(entity: ChaosCubeEntity) {
        val delta = ageInTicks - entity.tickCount
        entity.segments.forEach { segment ->
            rotations[segment.partIndex].set(
                Mth.lerp(delta, segment.prevRotation.x, segment.rotation.x),
                Mth.lerp(delta, segment.prevRotation.y, segment.rotation.y),
                Mth.lerp(delta, segment.prevRotation.z, segment.rotation.z),
                Mth.lerp(delta, segment.prevRotation.w, segment.rotation.w),
            )
        }
    }
}

class ChaosCubeEntityModel(root: ModelPart) : EntityModel<ChaosCubeRenderState>(root) {
    private val spin = root.getChild("spin")
    private val tilt = spin.getChild("tilt")
    private val parts = Array(8) { tilt.getChild("part$it") }
    private val matrix = Matrix3d()
    private val quaternion = Quaterniond()

    override fun setupAnim(state: ChaosCubeRenderState) {
        super.setupAnim(state)
        spin.yRot = state.ageInTicks * 2 * Mth.PI / 100

        state.rotations.forEachIndexed { partIndex, rotation ->
            val part = parts[partIndex]
            val scale = rotation.lengthSquared()
            matrix.rotation(quaternion.set(rotation))
            val cosY = sqrt(matrix.m00() * matrix.m00() + matrix.m01() * matrix.m01())
            val y = atan2(-matrix.m02(), cosY).toFloat()
            // Y が ±90 度に近いと、丸め誤差で X と Z の分離が不安定になるので、Z にまとめるのだ～🌱
            if (cosY <= 1e-5 * scale) {
                part.setRotation(0F, y, atan2(-matrix.m10(), matrix.m11()).toFloat())
            } else {
                part.setRotation(atan2(matrix.m12(), matrix.m22()).toFloat(), y, atan2(matrix.m01(), matrix.m00()).toFloat())
            }
            // 正規化せずに補間したクォータニオンが作っていた拡縮も保持するのだ～🌱
            part.xScale = scale
            part.yScale = scale
            part.zScale = scale
        }
    }
}
