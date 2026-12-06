package miragefairy2024.client.mod.entity

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import miragefairy2024.client.util.stack
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.entity.ChaosCubeCard
import miragefairy2024.mod.entity.ChaosCubeEntity
import miragefairy2024.util.times
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.Mth
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.joml.Matrix3d
import org.joml.Quaterniond
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.joml.Quaternionf
import kotlin.math.atan
/* MIGRATION2612_0 +++++ ADD START +++++ //
import kotlin.math.atan2
// MIGRATION2612_0 +++++ ADD END +++++ */
import kotlin.math.sqrt

// MIGRATION2612_0 ----- DELETE START ----- //
class ChaosCubeEntityRenderer(context: EntityRendererProvider.Context) : MobRenderer<ChaosCubeEntity, ChaosCubeEntityModel>(context, ChaosCubeEntityModel(context.bakeLayer(ROOT.entityModelLayer)), 0.5F) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class ChaosCubeEntityRenderer(context: EntityRendererProvider.Context) : MobRenderer<ChaosCubeEntity, ChaosCubeRenderState, ChaosCubeEntityModel>(context, ChaosCubeEntityModel(context.bakeLayer(ROOT.entityModelLayer)), 0.5F) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        private val ROLL = atan(sqrt(2.0F) / 2.0F)
        private val PITCH = 45.0F / 180F * Mth.PI

        // MIGRATION2612_0 +++++ ADD END +++++ */
        val ROOT = EntityModelLayerCard(ChaosCubeCard.identifier, "root", 64, 64) {
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val spin = it.addOrReplaceChild("spin", CubeListBuilder.create(), PartPose.offset(0F, 8F, 0F))
            val tilt = spin.addOrReplaceChild("tilt", CubeListBuilder.create(), PartPose.rotation(PITCH, 0F, ROLL))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            (0..1).forEach { x ->
                (0..1).forEach { y ->
                    (0..1).forEach { z ->
                        // MIGRATION2612_0 ----- DELETE START ----- //
                        it.addOrReplaceChild(
                        // MIGRATION2612_0 ----- DELETE END ----- //
                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                        tilt.addOrReplaceChild(
                        // MIGRATION2612_0 +++++ ADD END +++++ */
                            "part${x * 4 + y * 2 + z}",
                            // MIGRATION2612_0 ----- DELETE START ----- //
                            CubeListBuilder.create().texOffs(0 + x * 20, 0 + y * 20 + (1 - z) * 10).addBox(0F, 0F, 0F, 5F, 5F, 5F),
                            PartPose.offset(-5.5F + 6F * x, -5.5F + 6F * y, -5.5F + 6F * z),
                            // MIGRATION2612_0 ----- DELETE END ----- //
                            /* MIGRATION2612_0 +++++ ADD START +++++ //
                            CubeListBuilder.create().texOffs(0 + x * 20, 0 + y * 20 + (1 - z) * 10).addBox(-5.5F + 6F * x, -5.5F + 6F * y, -5.5F + 6F * z, 5F, 5F, 5F),
                            PartPose.ZERO,
                            // MIGRATION2612_0 +++++ ADD END +++++ */
                        )
                    }
                }
            }
        }
    }

    private val texture = "textures/entity/" * ChaosCubeCard.identifier * ".png"

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getTextureLocation(entity: ChaosCubeEntity) = texture
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getTextureLocation(state: ChaosCubeRenderState) = texture

    override fun createRenderState() = ChaosCubeRenderState()

    override fun extractRenderState(entity: ChaosCubeEntity, state: ChaosCubeRenderState, tickDelta: Float) {
        super.extractRenderState(entity, state, tickDelta)
        val delta = state.ageInTicks - entity.tickCount
        entity.segments.forEachIndexed { i, segment ->
            state.partIndices[i] = segment.partIndex
            state.rotations[i].set(
                Mth.lerp(delta, segment.prevRotation.x, segment.rotation.x),
                Mth.lerp(delta, segment.prevRotation.y, segment.rotation.y),
                Mth.lerp(delta, segment.prevRotation.z, segment.rotation.z),
                Mth.lerp(delta, segment.prevRotation.w, segment.rotation.w),
            )
        }
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

// MIGRATION2612_0 ----- DELETE START ----- //
private class ChaosCubeRenderState {
    var ageInTicks = 0F
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class ChaosCubeRenderState : LivingEntityRenderState() {
// MIGRATION2612_0 +++++ ADD END +++++ */
    val partIndices = IntArray(8) { it }
    val rotations = Array(8) { Quaternionf() }
}

// MIGRATION2612_0 ----- DELETE START ----- //
class ChaosCubeEntityModel(private val root: ModelPart) : EntityModel<ChaosCubeEntity>() {
    companion object {
        private val ROLL = atan(sqrt(2.0F) / 2.0F)
        private val PITCH = 45.0F / 180F * Mth.PI
    }

    private val parts = (0 until 8).map { root.getChild("part$it") }.toTypedArray()
    private val renderState = ChaosCubeRenderState()

    override fun setupAnim(entity: ChaosCubeEntity, limbAngle: Float, limbDistance: Float, animationProgress: Float, headYaw: Float, headPitch: Float) {
        renderState.ageInTicks = animationProgress
        val delta = renderState.ageInTicks - entity.tickCount
        entity.segments.forEachIndexed { i, segment ->
            renderState.partIndices[i] = segment.partIndex
            renderState.rotations[i].set(
                Mth.lerp(delta, segment.prevRotation.x, segment.rotation.x),
                Mth.lerp(delta, segment.prevRotation.y, segment.rotation.y),
                Mth.lerp(delta, segment.prevRotation.z, segment.rotation.z),
                Mth.lerp(delta, segment.prevRotation.w, segment.rotation.w),
            )
        }
        val f = renderState.ageInTicks * 2 * Mth.PI / 100
        root.yRot = f
    }

    override fun renderToBuffer(matrices: PoseStack, vertices: VertexConsumer, light: Int, overlay: Int, color: Int) {
        if (!root.visible) return
        matrices.stack {
            matrices.translate(0F, 0.5F, 0F)
            root.translateAndRotate(matrices)
            matrices.mulPose(Quaternionf().rotateZYX(ROLL, 0F, PITCH))

            repeat(8) { i ->
                matrices.stack {
                    matrices.mulPose(renderState.rotations[i])
                    parts[renderState.partIndices[i]].render(matrices, vertices, light, overlay, color)
                }
            }
        }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class ChaosCubeEntityModel(root: ModelPart) : EntityModel<ChaosCubeRenderState>(root) {
    private val spin = root.getChild("spin")
    private val tilt = spin.getChild("tilt")
    private val parts = (0 until 8).map { tilt.getChild("part$it") }.toTypedArray()
    private val matrix = Matrix3d()
    private val quaternion = Quaterniond()

    override fun setupAnim(state: ChaosCubeRenderState) {
        super.setupAnim(state)
        spin.yRot = state.ageInTicks * 2 * Mth.PI / 100
        state.rotations.forEachIndexed { i, rotation ->
            val part = parts[state.partIndices[i]]
            val scale = rotation.lengthSquared()
            matrix.rotation(quaternion.set(rotation))
            val cosY = sqrt(matrix.m00() * matrix.m00() + matrix.m01() * matrix.m01())
            val y = atan2(-matrix.m02(), cosY).toFloat()
            // Y が ±90 度のときは X と Z の回転が重なるので、Z にまとめるのだ～🌱
            if (cosY <= 1e-12 * scale) {
                part.setRotation(0F, y, atan2(-matrix.m10(), matrix.m11()).toFloat())
            } else {
                part.setRotation(atan2(matrix.m12(), matrix.m22()).toFloat(), y, atan2(matrix.m01(), matrix.m00()).toFloat())
            }
            // 正規化せずに補間したクォータニオンが作っていた拡縮も保持するのだ～🌱
            part.xScale = scale
            part.yScale = scale
            part.zScale = scale
        }
// MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
