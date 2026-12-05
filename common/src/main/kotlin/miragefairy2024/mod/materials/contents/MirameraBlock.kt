package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
import miragefairy2024.mod.particle.ParticleTypeCard
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.block.BushBlock
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.VegetationBlock
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

// シダの TallGrassBlock は、シダ以外だと骨粉で背の高い草に化けてしまううえ、codec の型が固定されていて継承できないのだ～🌱
// MIGRATION2612_0 ----- DELETE START ----- //
// だから、シダと同じ姿かたちを持つ草を、親クラスの BushBlock から組み立てるのだ～🌱
class MirameraBlock(settings: Properties) : BushBlock(settings) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
// だから、シダと同じ姿かたちを持つ草を、親クラスの VegetationBlock から組み立てるのだ～🌱
class MirameraBlock(settings: Properties) : VegetationBlock(settings) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val CODEC: MapCodec<MirameraBlock> = simpleCodec(::MirameraBlock)

        // バニラのシダと同じ大きさなのだ～🌱
        val SHAPE: VoxelShape = box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0)
    }

    override fun codec() = CODEC

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) = SHAPE

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        super.animateTick(state, level, pos, random)
        if (random.nextInt(10) != 0) return
        level.addParticle(
            ParticleTypeCard.SPARKLE.particleType,
            pos.x + 3.0 / 16.0 + random.nextDouble() * 10.0 / 16.0,
            pos.y + 10.0 / 16.0 + random.nextDouble() * 3.0 / 16.0,
            pos.z + 3.0 / 16.0 + random.nextDouble() * 10.0 / 16.0,
            0.0, 0.0, 0.0,
        )
    }
}
