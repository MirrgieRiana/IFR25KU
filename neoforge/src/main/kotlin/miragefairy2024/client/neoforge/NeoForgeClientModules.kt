package miragefairy2024.client.neoforge

// MIGRATION2612_0 ----- DELETE START ----- //
import dev.architectury.registry.client.particle.ParticleProviderRegistry as ArchitecturyParticleProviderRegistry
import dev.architectury.registry.client.particle.forge.ParticleProviderRegistryImpl
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.particle.ParticleProviderRegistry
import miragefairy2024.client.mod.particle.registerParticleProviders
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent
// MIGRATION2612_0 ----- DELETE END ----- //

context(_: ModContext)
// MIGRATION2612_0 ----- DELETE START ----- //
fun initNeoForgeClientModules(modEventBus: IEventBus) {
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
fun initNeoForgeClientModules() {

// MIGRATION2612_0 +++++ ADD END +++++ */
}
