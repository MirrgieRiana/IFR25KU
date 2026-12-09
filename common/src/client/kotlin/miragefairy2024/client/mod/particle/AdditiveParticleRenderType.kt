package miragefairy2024.client.mod.particle

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.ColorTargetState
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.platform.DestFactor
import com.mojang.blaze3d.platform.SourceFactor
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.MirageFairy2024
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.renderer.RenderPipelines
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
/**
 * バニラの [net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT] から、合成関数だけを加算へ替えたものなのだ～🌱
 *
 * [net.minecraft.client.particle.ParticleEngine.render] は、この種別ごとに [miragefairy2024.client.mod.particle.AdditiveParticleRenderType.begin] を 1 回だけ呼んで、そのキューの全頂点をまとめて描画するのだ～🌱
 * だから、専用の種別を持つことで、他の MOD のパーティクルを巻き込まずに合成関数を選べるのだ～🌱
 */
object AdditiveParticleRenderType : ParticleRenderType {
    override fun begin(tesselator: Tesselator, textureManager: TextureManager): BufferBuilder {
        RenderSystem.depthMask(true)
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE)
        return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE)
    }

    // バニラの種別と同じく、クラッシュレポートに出る名前を与えるのだ～🌱
    override fun toString() = "${MirageFairy2024.MOD_ID}:additive"
}
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
/** バニラのパーティクル用パイプラインで、描画時の合成関数を加算へ切り替えるのだ～🌱 */
val additiveParticleLayer = SingleQuadParticle.Layer(
    true,
    SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(),
    RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
        .withLocation(MirageFairy2024.identifier("pipeline/additive_particle"))
        .withColorTargetState(ColorTargetState(BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE)))
        .build(),
)
// MIGRATION2612_0 +++++ ADD END +++++ */
