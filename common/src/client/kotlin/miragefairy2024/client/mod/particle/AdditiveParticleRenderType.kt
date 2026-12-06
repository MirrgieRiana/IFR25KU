package miragefairy2024.client.mod.particle

import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.ColorTargetState
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.platform.DestFactor
import com.mojang.blaze3d.platform.SourceFactor
import miragefairy2024.MirageFairy2024
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.renderer.RenderPipelines

/** バニラのパーティクル用パイプラインで、描画時の合成関数を加算へ切り替えるのだ～🌱 */
val additiveParticleLayer = SingleQuadParticle.Layer(
    true,
    SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(),
    RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
        .withLocation(MirageFairy2024.identifier("pipeline/additive_particle"))
        .withColorTargetState(ColorTargetState(BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE)))
        .build(),
)
