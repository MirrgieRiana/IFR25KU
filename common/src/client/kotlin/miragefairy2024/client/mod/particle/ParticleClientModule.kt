package miragefairy2024.client.mod.particle

import miragefairy2024.ModContext
import miragefairy2024.mod.particle.ParticleTypeCard
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.particle.EndRodParticle
import net.minecraft.client.particle.FlyTowardsPositionParticle
import net.minecraft.client.particle.ParticleProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.SpriteSet
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.client.particle.SuspendedTownParticle
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
// MIGRATION2612_0 ----- DELETE END ----- //

// 滴る原木のテクスチャに描かれた、垂れている樹液の主要色に合わせてあるのだ～🌱
private const val PLASTIC_TREE_SAP_RGB = 0xFF9F32
private const val HAIMEVISKA_SAP_RGB = 0x80C8EE

// MIGRATION2612_0 ----- DELETE START ----- //
interface ParticleProviderRegistrar {
    fun <T : ParticleOptions> register(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>)
}

fun registerParticleProviders(registry: ParticleProviderRegistrar, getSprites: (SpriteSet) -> List<TextureAtlasSprite>) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private fun registerParticleProviders() {
    val registry: ParticleProviderRegistry = ParticleProviderRegistry.getInstance()
// MIGRATION2612_0 +++++ ADD END +++++ */
    registry.register(ParticleTypeCard.MISSION.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registry.register(ParticleTypeCard.COLLECTING_MAGIC.particleType, FlyTowardsPositionParticle::EnchantProvider)
    registry.register(ParticleTypeCard.DESCENDING_MAGIC.particleType, EndRodParticle::Provider)
    registry.register(ParticleTypeCard.MIRAGE_FLOUR.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registry.register(ParticleTypeCard.ATTRACTING_MAGIC.particleType, AttractingParticle::Factory)
    registry.register(ParticleTypeCard.AURA.particleType) { spriteProvider ->
        val factory = EndRodParticle.Provider(spriteProvider)
        // MIGRATION2612_0 ----- DELETE START ----- //
        ParticleProvider { parameters, level, x, y, z, velocityX, velocityY, velocityZ ->
            factory.createParticle(parameters, level, x, y, z, velocityX, velocityY, velocityZ)?.also { particle ->
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ParticleProvider { parameters, level, x, y, z, velocityX, velocityY, velocityZ, random ->
            factory.createParticle(parameters, level, x, y, z, velocityX, velocityY, velocityZ, random)?.also { particle ->
        // MIGRATION2612_0 +++++ ADD END +++++ */
                particle.lifetime = 20 + level.random.nextInt(12)
            }
        }
    }
    registry.register(ParticleTypeCard.CHAOS_STONE.particleType, createRollingFallingParticleFactory(0.0F))
    registry.register(ParticleTypeCard.HAIMEVISKA_BLOSSOM.particleType, createRollingFallingParticleFactory(1.0F))
    // MIGRATION2612_0 ----- DELETE START ----- //
    registry.register(ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) } }
    registry.register(ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) } }
    registry.register(ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB) } }
    registry.register(ParticleTypeCard.DRIPPING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) } }
    registry.register(ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) } }
    registry.register(ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB) } }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registry.register(ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) } }
    registry.register(ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) } }
    registry.register(ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB) } }
    registry.register(ParticleTypeCard.DRIPPING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) } }
    registry.register(ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) } }
    registry.register(ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB) } }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    registry.register(ParticleTypeCard.MAGIC_SQUARE.particleType, createMagicSquareParticleFactory(getSprites))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registry.register(ParticleTypeCard.MAGIC_SQUARE.particleType, createMagicSquareParticleFactory())
    // MIGRATION2612_0 +++++ ADD END +++++ */
    registry.register(ParticleTypeCard.SULFUR_SMOKE.particleType, createSulfurSmokeParticleFactory())
    registry.register(ParticleTypeCard.SPARKLE.particleType, createSparkleParticleFactory())
}

context(_: ModContext)
fun initParticleClientModule() {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerParticleProviders()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    initMagicSquareParticle()
}
