package miragefairy2024.client.fabric

import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.mod.particle.ParticleProviderRegistry
import miragefairy2024.client.mod.particle.registerParticleProviders
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
// MIGRATION2612_0 ----- DELETE END ----- //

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

    // MIGRATION2612_0 +++++ ADD END +++++ */
}
