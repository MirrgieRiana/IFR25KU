package miragefairy2024.fabric

import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.Modules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.machine.AthanorRecipeCard
import miragefairy2024.mod.machine.AuraReflectorFurnaceRecipeCard
import miragefairy2024.mod.machine.FermentationBarrelRecipeCard
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.platformProxy
import miragefairy2024.util.Registration
import miragefairy2024.util.RegistryEvents
import net.fabricmc.api.ModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.Registry

object MirageFairy2024FabricMod : ModInitializer {
    override fun onInitialize() {
        with(ModContext()) {
            platformProxy = FabricPlatformProxy()
            Modules.init()
            initFabricModule()
        }

        initializeRegistrationsIfNeeded()

        /* MIGRATION2612_0 +++++ ADD START +++++ //
        RecipeSynchronization.synchronizeRecipeSerializer(AthanorRecipeCard.serializer)
        RecipeSynchronization.synchronizeRecipeSerializer(AuraReflectorFurnaceRecipeCard.serializer)
        RecipeSynchronization.synchronizeRecipeSerializer(FermentationBarrelRecipeCard.serializer)

        // MIGRATION2612_0 +++++ ADD END +++++ */
        ModEvents.onConstruction.fire { it() }

        ModEvents.onInitialize.fire { it() }
    }

    private var initialized = false
    fun initializeRegistrationsIfNeeded() {
        if (initialized) return
        initialized = true
        runBlocking {
            RegistryEvents.registrations.forEach { registration ->
                launch {
                    suspend fun <T : Any, U : T> f(registration: Registration<T, U>) {
                        val value = registration.creator()
                        registration.complete(value, Registry.registerForHolder(registration.registry, registration.identifier, value))
                    }
                    f(registration)
                }
            }
        }
    }
}
