package miragefairy2024.client.mod.particle

/* MIGRATION2612_0 +++++ ADD START +++++ //
import dev.architectury.registry.client.particle.ParticleProviderRegistry
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModContext
import miragefairy2024.mod.particle.ParticleTypeCard
import net.minecraft.client.particle.EndRodParticle
import net.minecraft.client.particle.FlyTowardsPositionParticle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.SuspendedTownParticle
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.texture.TextureAtlasSprite
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType

// 滴る原木のテクスチャに描かれた、垂れている樹液の主要色に合わせてあるのだ～🌱
private const val PLASTIC_TREE_SAP_RGB = 0xFF9F32
private const val HAIMEVISKA_SAP_RGB = 0x80C8EE

// MIGRATION2612_0 ----- DELETE START ----- //
interface ParticleProviderRegistry {
    fun <T : ParticleOptions> register(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>)
}

fun registerParticleProviders(registry: ParticleProviderRegistry, getSprites: (SpriteSet) -> List<TextureAtlasSprite>) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private fun registerParticleProviders() {
// MIGRATION2612_0 +++++ ADD END +++++ */
    fun <T : ParticleOptions> registerParticleProvider(particleType: ParticleType<T>, factory: (SpriteSet) -> ParticleProvider<T>) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        registry.register(particleType, factory)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ParticleProviderRegistry.register(particleType) { factory(it) }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    registerParticleProvider(ParticleTypeCard.MISSION.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registerParticleProvider(ParticleTypeCard.COLLECTING_MAGIC.particleType, FlyTowardsPositionParticle::EnchantProvider)
    registerParticleProvider(ParticleTypeCard.DESCENDING_MAGIC.particleType, EndRodParticle::Provider)
    registerParticleProvider(ParticleTypeCard.MIRAGE_FLOUR.particleType, SuspendedTownParticle::HappyVillagerProvider)
    registerParticleProvider(ParticleTypeCard.ATTRACTING_MAGIC.particleType, AttractingParticle::Factory)
    registerParticleProvider(ParticleTypeCard.AURA.particleType) { spriteProvider ->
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
    registerParticleProvider(ParticleTypeCard.CHAOS_STONE.particleType, createRollingFallingParticleFactory(0.0F))
    registerParticleProvider(ParticleTypeCard.HAIMEVISKA_BLOSSOM.particleType, createRollingFallingParticleFactory(1.0F))
    // MIGRATION2612_0 ----- DELETE START ----- //
    registerParticleProvider(ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB) } }
    registerParticleProvider(ParticleTypeCard.DRIPPING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB) } }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerParticleProvider(ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB, ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_HAIMEVISKA_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, HAIMEVISKA_SAP_RGB) } }
    registerParticleProvider(ParticleTypeCard.DRIPPING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Dripping(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.FALLING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Falling(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB, ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) } }
    registerParticleProvider(ParticleTypeCard.LANDING_PLASTIC_TREE_SAP.particleType) { spriteProvider -> ParticleProvider { _, level, x, y, z, _, _, _, _ -> SapParticle.Landing(level, x, y, z, spriteProvider, PLASTIC_TREE_SAP_RGB) } }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    registerParticleProvider(ParticleTypeCard.MAGIC_SQUARE.particleType, createMagicSquareParticleFactory(getSprites))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerParticleProvider(ParticleTypeCard.MAGIC_SQUARE.particleType, createMagicSquareParticleFactory())
    // MIGRATION2612_0 +++++ ADD END +++++ */
    registerParticleProvider(ParticleTypeCard.SULFUR_SMOKE.particleType, createSulfurSmokeParticleFactory())
    registerParticleProvider(ParticleTypeCard.SPARKLE.particleType, createSparkleParticleFactory())
}

context(_: ModContext)
fun initParticleClientModule() {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerParticleProviders()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    initMagicSquareParticle()
}
