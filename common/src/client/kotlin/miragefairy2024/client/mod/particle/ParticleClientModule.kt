package miragefairy2024.client.mod.particle

import dev.architectury.registry.client.particle.ParticleProviderRegistry
import miragefairy2024.ModContext
import miragefairy2024.mod.particle.ParticleTypeCard
import net.minecraft.client.particle.EndRodParticle
import net.minecraft.client.particle.FlyTowardsPositionParticle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.SuspendedTownParticle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType

// 滴る原木のテクスチャに描かれた、垂れている樹液の主要色に合わせてあるのだ～🌱
private const val PLASTIC_TREE_SAP_RGB = 0xFF9F32
private const val HAIMEVISKA_SAP_RGB = 0x80C8EE

fun registerParticleProviders() {
    fun <T : ParticleOptions> registerParticleProvider(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>) {
        ParticleProviderRegistry.register(particleType) { factory(it) }
    }

    registerParticleProvider(ParticleTypeCard.MISSION.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registerParticleProvider(ParticleTypeCard.COLLECTING_MAGIC.particleType, FlyTowardsPositionParticle::EnchantProvider)
    registerParticleProvider(ParticleTypeCard.DESCENDING_MAGIC.particleType, EndRodParticle::Provider)
    registerParticleProvider(ParticleTypeCard.MIRAGE_FLOUR.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registerParticleProvider(ParticleTypeCard.ATTRACTING_MAGIC.particleType, AttractingParticle::Factory)
    registerParticleProvider(ParticleTypeCard.AURA.particleType) { spriteProvider ->
        val factory = EndRodParticle.Provider(spriteProvider)
        ParticleProvider { parameters, level, x, y, z, velocityX, velocityY, velocityZ, random ->
            factory.createParticle(parameters, level, x, y, z, velocityX, velocityY, velocityZ, random)?.also { particle ->
                particle.lifetime = 20 + level.random.nextInt(12)
            }
        }
    }
    registerParticleProvider(ParticleTypeCard.CHAOS_STONE.particleType, createRollingFallingParticleFactory(0.0F))
    registerParticleProvider(ParticleTypeCard.HAIMEVISKA_BLOSSOM.particleType, createRollingFallingParticleFactory(1.0F))
    registerParticleProvider(ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB) } }
    registerParticleProvider(ParticleTypeCard.DRIPPING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB) } }
    registerParticleProvider(ParticleTypeCard.MAGIC_SQUARE.particleType, createMagicSquareParticleFactory())
    registerParticleProvider(ParticleTypeCard.SULFUR_SMOKE.particleType, createSulfurSmokeParticleFactory())
    registerParticleProvider(ParticleTypeCard.SPARKLE.particleType, createSparkleParticleFactory())
}

context(_: ModContext)
fun initParticleClientModule() {
    initMagicSquareParticle()
}
