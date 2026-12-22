package miragefairy2024.client.fabric

import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.ModEvents
import miragefairy2024.client.mod.OutlineDrawState
import miragefairy2024.client.mod.extractBlockPosesOutline
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.particle.ParticleProviderRegistry
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.client.mod.particle.registerParticleProviders
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.renderer.MultiBufferSource
// MIGRATION2612_0 +++++ ADD END +++++ */

context(_: ModContext)
fun initFabricClientModules() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    registerParticleProviders(object : ParticleProviderRegistry {
        override fun <T : ParticleOptions> register(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>) {
            ParticleFactoryRegistry.getInstance().register(particleType) { factory(it) }
        }
    }) { (it as FabricSpriteProvider).sprites }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerParticleProviders()

    ModEvents.onClientInit {
        val outlineDrawStateKey: RenderStateDataKey<OutlineDrawState> = RenderStateDataKey.create()

        LevelRenderEvents.END_EXTRACTION.register { context ->
            (context.levelState() as FabricRenderState).setData(outlineDrawStateKey, extractBlockPosesOutline(context.level()))
        }

        LevelRenderEvents.END_MAIN.register { context ->
            val drawState = (context.levelState() as FabricRenderState).getData(outlineDrawStateKey) ?: return@register
            val bufferSource: MultiBufferSource.BufferSource = context.bufferSource()
            drawState.render(bufferSource, context.poseStack().last().pose(), context.levelState().cameraRenderState.pos)
        }
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
