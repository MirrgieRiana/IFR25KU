package miragefairy2024.client.mod.particle

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import miragefairy2024.MirageFairy2024
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager

val additiveParticleLayer = SingleQuadParticle.Layer(
    true,
    SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(),
    RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
        .withLocation(MirageFairy2024.identifier("pipeline/additive_particle"))
        .withColorTargetState(ColorTargetState(BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE)))
        .build(),
)
