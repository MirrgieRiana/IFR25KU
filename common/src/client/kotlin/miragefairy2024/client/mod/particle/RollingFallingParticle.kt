package miragefairy2024.client.mod.particle

import mirrg.kotlin.helium.atLeast
import mirrg.kotlin.helium.atMost
import net.minecraft.client.particle.ParticleProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.particle.SpriteSet
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.util.Mth

fun createRollingFallingParticleFactory(velocityAngleFactor: Float) = { spriteProvider: SpriteSet ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    ParticleProvider<SimpleParticleType> { _, level, x, y, z, _, _, _ ->
        object : TextureSheetParticle(level, x, y, z) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    ParticleProvider<SimpleParticleType> { _, level, x, y, z, _, _, _, _ ->
        object : SingleQuadParticle(level, x, y, z, spriteProvider.first()) {
    // MIGRATION2612_0 +++++ ADD END +++++ */

            private var velocityAngle = 0F

            init {
                quadSize *= 0.675F
                lifetime = (32.0 / (0.2 + 0.8 * Math.random()) * 0.9).toInt() atLeast 1
                roll = if (velocityAngleFactor != 0F) Math.random().toFloat() * Mth.PI * 2F else 0F
                velocityAngle = Mth.PI * 0.1F * (Math.random().toFloat() * 2F - 1F) * velocityAngleFactor
                setSpriteFromAge(spriteProvider)
            }

            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_OPAQUE
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun getLayer(): Layer = Layer.OPAQUE
            // MIGRATION2612_0 +++++ ADD END +++++ */
            override fun getQuadSize(tickDelta: Float): Float {
                val actualAge = age.toFloat() + tickDelta
                val lifeRate = actualAge / lifetime.toFloat()

                if (lifeRate < 1F / 32F) return quadSize * (lifeRate * 32F atLeast 0F atMost 1F)
                if (lifeRate > 24F / 32F) return quadSize * ((1F - lifeRate) * 4F atLeast 0F atMost 1F)
                return quadSize * (32F * lifeRate atLeast 0F atMost 1F)
            }

            override fun tick() {
                xo = this.x
                yo = this.y
                zo = this.z
                oRoll = roll

                age++
                if (age >= lifetime) {
                    remove()
                    return
                }

                setSpriteFromAge(spriteProvider)

                move(xd, yd, zd)
                roll += velocityAngle

                yd = yd - 0.003 atLeast -0.14
                if (onGround) velocityAngle = 0F

            }
        }
    }
}
