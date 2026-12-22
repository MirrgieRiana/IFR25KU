package miragefairy2024.client.neoforge

// MIGRATION2612_0 ----- DELETE START ----- //
import dev.architectury.registry.client.particle.ParticleProviderRegistry as ArchitecturyParticleProviderRegistry
import dev.architectury.registry.client.particle.forge.ParticleProviderRegistryImpl
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.MirageFairy2024
// MIGRATION2612_0 +++++ ADD END +++++ */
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
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.Minecraft
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.registries.Registries
import net.minecraft.util.context.ContextKey
import net.neoforged.bus.api.EventPriority
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.bus.api.IEventBus
// MIGRATION2612_0 ----- DELETE START ----- //
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.registries.RegisterEvent
// MIGRATION2612_0 +++++ ADD END +++++ */

context(_: ModContext)
fun initNeoForgeClientModules(modEventBus: IEventBus) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    modEventBus.addListener(FMLConstructModEvent::class.java) { event ->
        // Architectury の登録待ちリストに他の MOD と並列に追加しないように、全 MOD の構築後に登録するのだ～🌱
        event.enqueueWork {
            registerParticleProviders(object : ParticleProviderRegistry {
                override fun <T : ParticleOptions> register(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>) {
                    // Architectury 13.0.8 の共通の register は空実装なので、NeoForge 側の実装を直接呼ぶのだ～🌱
                    ParticleProviderRegistryImpl.register(particleType) { factory(it) }
                }
            }) { (it as ArchitecturyParticleProviderRegistry.ExtendedSpriteSet).sprites }
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    // MOD の並列構築中に Architectury の登録待ちリストへの追加が競合しないように、パーティクル型の登録後に描画プロバイダーを登録するのだ～🌱
    modEventBus.addListener(EventPriority.LOW, RegisterEvent::class.java) { event ->
        if (event.registryKey == Registries.PARTICLE_TYPE) registerParticleProviders()
    }

    ModEvents.onClientInit {
        val outlineDrawStateKey = ContextKey<OutlineDrawState>(MirageFairy2024.identifier("block_poses_outline"))

        NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent::class.java) { event ->
            event.renderState.setRenderData(outlineDrawStateKey, extractBlockPosesOutline(event.level))
        }

        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterTranslucentParticles::class.java) { event ->
            val drawState = event.levelRenderState.getRenderData(outlineDrawStateKey) ?: return@addListener
            val bufferSource: MultiBufferSource.BufferSource = Minecraft.getInstance().renderBuffers().bufferSource()
            drawState.render(bufferSource, event.poseStack.last().pose(), event.levelRenderState.cameraRenderState.pos)
        }
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
