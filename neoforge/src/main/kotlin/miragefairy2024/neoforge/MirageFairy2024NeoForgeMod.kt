package miragefairy2024.neoforge

// MIGRATION2612_0 ----- DELETE START ----- //
import dev.architectury.registry.client.particle.ParticleProviderRegistry as ArchitecturyParticleProviderRegistry
import dev.architectury.registry.client.particle.forge.ParticleProviderRegistryImpl
// MIGRATION2612_0 ----- DELETE END ----- //
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.Modules
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.particle.ParticleProviderRegistry
import miragefairy2024.client.mod.particle.registerParticleProviders
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import miragefairy2024.platformProxy
import miragefairy2024.util.Registration
import miragefairy2024.util.RegistryEvents
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.Registry
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
// MIGRATION2612_0 ----- DELETE END ----- //
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
// MIGRATION2612_0 ----- DELETE START ----- //
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent
// MIGRATION2612_0 ----- DELETE END ----- //
import net.neoforged.fml.loading.FMLEnvironment
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(MirageFairy2024.MOD_ID)
class MirageFairy2024NeoForgeMod(modEventBus: IEventBus, modContainer: ModContainer) {
    init {
        with(ModContext()) {
            platformProxy = NeoForgePlatformProxy()
            Modules.init()
            initNeoForgeModule()
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (FMLEnvironment.dist == Dist.CLIENT) {
                initClientModules()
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
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (FMLEnvironment.getDist() == Dist.CLIENT) {
                initClientModules()
                modEventBus.addListener(RegisterColorHandlersEvent.BlockTintSources::class.java) { event ->
                    registerBlockTintSources { tintSources, block ->
                        event.register(tintSources, block)
                    }
                }
            }
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }

        ModEvents.onConstruction.fire { it() }

        modEventBus.addListener(RegisterEvent::class.java) { event ->
            RegistryEvents.registrations.forEach { registration ->
                fun <T : Any, U : T> f(registration: Registration<T, U>) {
                    if (event.registry == registration.registry) {
                        val value = runBlocking {
                            val deferred = CompletableDeferred<U>()

                            launch {
                                deferred.complete(registration.creator())
                            }
                            yield()

                            if (deferred.isActive) throw IllegalStateException("Illegal suspend for initialization: ${registration.identifier}")
                            deferred.await()
                        }
                        registration.complete(value, Registry.registerForHolder(registration.registry, registration.identifier, value))
                    }
                }
                f(registration)
            }
        }
        modEventBus.addListener(FMLCommonSetupEvent::class.java) {
            ModEvents.onInitialize.fire { it() }
            it.enqueueWork {
                ModEvents.onTerraBlenderInitialized.fire { it() }
            }
        }
        modEventBus.addListener(FMLClientSetupEvent::class.java) {
            clientProxy = ClientProxyImpl()
            ModEvents.onClientInit.fire { it() }
        }
    }
}
