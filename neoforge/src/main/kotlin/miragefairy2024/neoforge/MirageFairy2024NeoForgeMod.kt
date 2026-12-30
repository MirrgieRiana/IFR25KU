package miragefairy2024.neoforge

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.Modules
import miragefairy2024.client.ClientProxyImpl
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.additionalBlockModelGetters
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.initClientModules
import miragefairy2024.client.neoforge.initNeoForgeClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import miragefairy2024.platformProxy
import miragefairy2024.util.Registration
import miragefairy2024.util.RegistryEvents
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.Registry
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.neoforged.neoforge.client.event.ModelEvent
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(MirageFairy2024.MOD_ID)
class MirageFairy2024NeoForgeMod(modEventBus: IEventBus, modContainer: ModContainer) {
    init {
        with(ModContext()) {
            platformProxy = NeoForgePlatformProxy(modEventBus)
            Modules.init()
            initNeoForgeModule()
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (FMLEnvironment.dist == Dist.CLIENT) {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            if (FMLEnvironment.getDist() == Dist.CLIENT) {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                initClientModules()
                initNeoForgeClientModules(modEventBus)
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                modEventBus.addListener(RegisterItemModelsEvent::class.java) { event ->
                    event.register(CuboidItemModelOverlay.IDENTIFIER, CuboidItemModelOverlay.CODEC)
                }
                ModEvents.onRegisterAdditionalBlockModel.fire {
                    val identifier = it()
                    val key = StandaloneModelKey<BlockStateModelPart> { identifier.toString() }
                    modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
                        event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(identifier))
                    }
                    additionalBlockModelGetters[identifier] = {
                        checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(key)) { "Failed to load additional block model: $identifier" }
                    }
                }
                modEventBus.addListener(RegisterColorHandlersEvent.BlockTintSources::class.java) { event ->
                    registerBlockTintSources { tintSources, block ->
                        event.register(tintSources, block)
                    }
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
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
