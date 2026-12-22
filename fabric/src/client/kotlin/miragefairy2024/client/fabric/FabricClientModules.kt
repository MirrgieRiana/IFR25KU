package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.client.mod.particle.registerParticleProviders

context(_: ModContext)
fun initFabricClientModules() {
    registerParticleProviders()
}
