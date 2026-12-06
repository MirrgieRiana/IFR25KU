package miragefairy2024.client.mod.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleRenderType
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.particle.SingleQuadParticle
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.particle.SpriteSet
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.TextureSheetParticle
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.particles.SimpleParticleType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.RandomSource
// MIGRATION2612_0 +++++ ADD END +++++ */

class AttractingParticle internal constructor(
    level: ClientLevel,
    fromX: Double, fromY: Double, fromZ: Double,
    toX: Double, toY: Double, toZ: Double,
    // MIGRATION2612_0 ----- DELETE START ----- //
) : TextureSheetParticle(level, fromX, fromY, fromZ, 0.0, 0.0, 0.0) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    spriteProvider: SpriteSet,
) : SingleQuadParticle(level, fromX, fromY, fromZ, 0.0, 0.0, 0.0, spriteProvider.first()) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private val aX: Double
    private val aY: Double
    private val aZ: Double

    init {
        xd = 0.0
        yd = 0.0
        zd = 0.0
        lifetime = 40
        aX = (toX - fromX) / (lifetime * (lifetime + 1) / 2.0)
        aY = (toY - fromY) / (lifetime * (lifetime + 1) / 2.0)
        aZ = (toZ - fromZ) / (lifetime * (lifetime + 1) / 2.0)
        quadSize *= 0.3F
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        setSprite(spriteProvider.get(random))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_OPAQUE
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getLayer(): Layer = Layer.OPAQUE
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun move(dx: Double, dy: Double, dz: Double) {
        boundingBox = boundingBox.move(dx, dy, dz)
        setLocationFromBoundingbox()
    }

    override fun tick() {
        xd += aX
        yd += aY
        zd += aZ
        super.tick()
    }

    class Factory(private val spriteProvider: SpriteSet) : ParticleProvider<SimpleParticleType> {
        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun createParticle(defaultParticleType: SimpleParticleType, level: ClientLevel, d: Double, e: Double, f: Double, g: Double, h: Double, i: Double): Particle {
            val particle = AttractingParticle(level, d, e, f, g, h, i)
            particle.pickSprite(spriteProvider)
            return particle
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun createParticle(defaultParticleType: SimpleParticleType, level: ClientLevel, d: Double, e: Double, f: Double, g: Double, h: Double, i: Double, random: RandomSource): Particle = AttractingParticle(level, d, e, f, g, h, i, spriteProvider)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
