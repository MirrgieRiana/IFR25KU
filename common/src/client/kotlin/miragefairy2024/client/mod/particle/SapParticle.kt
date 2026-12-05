package miragefairy2024.client.mod.particle

import miragefairy2024.client.util.setRgb
import net.minecraft.client.multiplayer.ClientLevel
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.particle.SpriteSet
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource

@Suppress("LeakingThis")
// MIGRATION2612_0 ----- DELETE START ----- //
open class SapParticle(level: ClientLevel, x: Double, y: Double, z: Double, rgb: Int) : TextureSheetParticle(level, x, y, z) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
open class SapParticle(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int) : SingleQuadParticle(level, x, y, z, spriteProvider.first()) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    init {
        setSize(0.01F, 0.01F)
        gravity = 0.06F
        setRgb(rgb)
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

    override fun tick() {
        xo = x
        yo = y
        zo = z

        lifetime--
        if (lifetime <= 0) {
            remove()
            onDiedByAge()
        }
        if (removed) return

        yd -= gravity
        move(xd, yd, zd)
        updateVelocity()
        if (removed) return

        xd *= 0.98F
        yd *= 0.98F
        zd *= 0.98F
    }

    open fun onDiedByAge() {

    }

    open fun updateVelocity() {

    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    class Dripping(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int, private val particleEffect: ParticleOptions) : SapParticle(level, x, y, z, rgb) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    class Dripping(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int, private val particleEffect: ParticleOptions) : SapParticle(level, x, y, z, spriteProvider, rgb) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        init {
            // MIGRATION2612_0 ----- DELETE START ----- //
            pickSprite(spriteProvider)
            // MIGRATION2612_0 ----- DELETE END ----- //
            gravity *= 0.01F
            lifetime = 100
        }

        override fun onDiedByAge() {
            level.addParticle(particleEffect, x, y, z, xd, yd, zd)
        }

        override fun updateVelocity() {
            xd *= 0.02
            yd *= 0.02
            zd *= 0.02
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    class Falling(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int, private val particleEffect: ParticleOptions) : SapParticle(level, x, y, z, rgb) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    class Falling(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int, private val particleEffect: ParticleOptions) : SapParticle(level, x, y, z, spriteProvider, rgb) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        init {
            // MIGRATION2612_0 ----- DELETE START ----- //
            pickSprite(spriteProvider)
            // MIGRATION2612_0 ----- DELETE END ----- //
            gravity = 0.01F
            lifetime = (64.0 / (level.random.nextDouble() * 0.8 + 0.2)).toInt()
        }

        override fun updateVelocity() {
            if (onGround) {
                remove()
                level.addParticle(particleEffect, x, y, z, 0.0, 0.0, 0.0)
                level.playLocalSound(x, y, z, SoundEvents.BEEHIVE_DRIP, SoundSource.BLOCKS, 0.3F + 0.7F * level.random.nextFloat(), 1.0F, false)
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    class Landing(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int) : SapParticle(level, x, y, z, rgb) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    class Landing(level: ClientLevel, x: Double, y: Double, z: Double, spriteProvider: SpriteSet, rgb: Int) : SapParticle(level, x, y, z, spriteProvider, rgb) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        init {
            // MIGRATION2612_0 ----- DELETE START ----- //
            pickSprite(spriteProvider)
            // MIGRATION2612_0 ----- DELETE END ----- //
            lifetime = (128.0 / (level.random.nextDouble() * 0.8 + 0.2)).toInt()
        }
    }
}
