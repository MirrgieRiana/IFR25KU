package miragefairy2024.client.mod.particle

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.vertex.VertexConsumer
// MIGRATION2612_0 ----- DELETE END ----- //
import mirrg.kotlin.helium.atLeast
import mirrg.kotlin.helium.atMost
import net.minecraft.client.Camera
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
import net.minecraft.client.renderer.LightTexture
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.particles.SimpleParticleType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.LightCoordsUtil
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.Mth
import org.joml.Quaternionf

/** パーティクルが消えるまでにかかる tick 数なのだ～🌱 */
private const val LIFETIME_TICKS = 120

/** パーティクルが上へ昇る、1 tick あたりの加速度なのだ～🌱 */
private const val RISE_ACCELERATION = 0.00014

/** 表示サイズの倍率が 0 倍から 1 倍まで増え終わる、寿命に対する割合なのだ～🌱 */
private const val GROW_END_RATE = 0.05F

/** 不透明度の倍率が 1 倍から減り始める、寿命に対する割合なのだ～🌱 */
private const val FADE_START_RATE = 0.7F

/** 瞬きが 1 往復するのにかかる tick 数なのだ～🌱 */
private const val TWINKLE_PERIOD_TICKS = 42

/** 瞬きで縮んだときの、表示サイズの倍率なのだ～🌱 */
private const val TWINKLE_MIN_SCALE = 0.55F

/** 瞬きで暗くなったときの、不透明度の倍率なのだ～🌱 */
private const val TWINKLE_MIN_ALPHA = 0.7F

/** 内側のレイヤーの、表示サイズの倍率なのだ～🌱 */
private const val INNER_LAYER_SCALE = 0.65F

/** 内側のレイヤーが 1 回転するのにかかる tick 数なのだ～🌱 */
private const val INNER_LAYER_SPIN_TICKS = 18.0F

/** 外側のレイヤーの、表示サイズの倍率なのだ～🌱 */
private const val OUTER_LAYER_SCALE = 1.35F

/**
 * 外側のレイヤーが 1 回転するのにかかる tick 数なのだ～🌱
 */
private const val OUTER_LAYER_SPIN_TICKS = -54.0F

/** 瞬きの位相から、[minRate] 倍と 1 倍の間を正弦で往復する倍率を求めるのだ～🌱 */
private fun getTwinkleFactor(ticks: Float, minRate: Float): Float {
    val phase = ticks / TWINKLE_PERIOD_TICKS * Mth.TWO_PI
    // MIGRATION2612_0 ----- DELETE START ----- //
    val rate = (Mth.sin(phase) + 1.0F) / 2.0F
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val rate = (Mth.sin(phase.toDouble()) + 1.0F) / 2.0F
    // MIGRATION2612_0 +++++ ADD END +++++ */
    return Mth.lerp(rate, minRate, 1.0F)
}

fun createSparkleParticleFactory() = { spriteProvider: SpriteSet ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    ParticleProvider<SimpleParticleType> { _, level, x, y, z, _, _, _ ->
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    ParticleProvider<SimpleParticleType> { _, level, x, y, z, _, _, _, _ ->
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        object : TextureSheetParticle(level, x, y, z) {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        object : SingleQuadParticle(level, x, y, z, spriteProvider.first()) {
        // MIGRATION2612_0 +++++ ADD END +++++ */

            /** 描いている最中のレイヤーの、表示サイズの倍率なのだ～🌱 */
            private var layerScale = 1.0F

            init {
                quadSize *= 0.4F + Math.random().toFloat() * 0.2F
                lifetime = LIFETIME_TICKS
                // MIGRATION2612_0 ----- DELETE START ----- //
                pickSprite(spriteProvider)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                setSprite(spriteProvider.get(random))
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }

            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun getRenderType(): ParticleRenderType = AdditiveParticleRenderType
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun getLayer() = additiveParticleLayer
            // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
            /** [net.minecraft.client.particle.GlowParticle.getLightColor] と同じく、周りの明るさに関わらず自分で光るのだ～🌱 */
            override fun getLightColor(partialTick: Float): Int {
                val originalLightColor = super.getLightColor(partialTick)
                return LightTexture.pack(15, LightTexture.sky(originalLightColor))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            /** [net.minecraft.client.particle.GlowParticle.getLightCoords] と同じく、周りの明るさに関わらず自分で光るのだ～🌱 */
            override fun getLightCoords(partialTick: Float): Int {
                val originalLightColor = super.getLightCoords(partialTick)
                return LightCoordsUtil.pack(15, LightCoordsUtil.sky(originalLightColor))
            // MIGRATION2612_0 +++++ ADD END +++++ */
            }

            // 瞬きは、1 枚のテクスチャの表示サイズを伸び縮みさせることで表すのだ～🌱
            // scaleFactor は嘘で、実際に渡って来るのは partialTicks なのだ～🌱
            override fun getQuadSize(scaleFactor: Float): Float {
                val lifeRate = (age.toFloat() + scaleFactor) / lifetime.toFloat()
                val lifeFactor = lifeRate / GROW_END_RATE atMost 1.0F
                val twinkleFactor = getTwinkleFactor(age.toFloat() + scaleFactor, TWINKLE_MIN_SCALE)
                return super.getQuadSize(scaleFactor) * lifeFactor * twinkleFactor * layerScale
            }

            /**
             * 同じテクスチャを、大きさと回転の向きだけを変えて 2 枚重ねるのだ～🌱
             * バニラの既定の実装は 1 枚だけを描画するため、レイヤーごとに向きを組み立てるのだ～🌱
             */
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun render(buffer: VertexConsumer, camera: Camera, partialTicks: Float) {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun extract(particleTypeRenderState: QuadParticleRenderState, camera: Camera, partialTickTime: Float) {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                /**
                 * @param spinTicks 負の値にすると、内側とは逆向きに回るのだ～🌱
                 */
                fun addLayer(scale: Float, spinTicks: Float) {
                    // 表示サイズは getQuadSize が返すから、どのレイヤーを描いている最中かをそこへ伝えるのだ～🌱
                    layerScale = scale
                    val quaternion = Quaternionf()
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    facingCameraMode.setRotation(quaternion, camera, partialTicks)
                    quaternion.rotateZ((age.toFloat() + partialTicks) / spinTicks * Mth.TWO_PI)
                    renderRotatedQuad(buffer, camera, quaternion, partialTicks)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    facingCameraMode.setRotation(quaternion, camera, partialTickTime)
                    quaternion.rotateZ((age.toFloat() + partialTickTime) / spinTicks * Mth.TWO_PI)
                    extractRotatedQuad(particleTypeRenderState, camera, quaternion, partialTickTime)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                }

                addLayer(INNER_LAYER_SCALE, INNER_LAYER_SPIN_TICKS)
                addLayer(OUTER_LAYER_SCALE, OUTER_LAYER_SPIN_TICKS)
            }

            override fun tick() {
                xo = this.x
                yo = this.y
                zo = this.z

                age++
                if (age >= lifetime) {
                    remove()
                    return
                }

                yd += RISE_ACCELERATION
                move(xd, yd, zd)
                // ブロックの下面に当たったら、そこで昇るのをやめるのだ～🌱
                if (this.y == yo) yd = 0.0

                val lifeRate = age.toFloat() / lifetime.toFloat()
                val fadeAlpha = (1.0F - lifeRate) / (1.0F - FADE_START_RATE) atLeast 0.0F atMost 1.0F
                setAlpha(fadeAlpha * getTwinkleFactor(age.toFloat(), TWINKLE_MIN_ALPHA))
            }
        }
    }
}
