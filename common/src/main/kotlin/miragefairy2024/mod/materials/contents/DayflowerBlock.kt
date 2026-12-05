package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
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
class DayflowerBlock(settings: Properties) : BushBlock(settings) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
// だから、シダと同じ姿かたちを持つ草を、親クラスの VegetationBlock から組み立てるのだ～🌱
class DayflowerBlock(settings: Properties) : VegetationBlock(settings) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val CODEC: MapCodec<DayflowerBlock> = simpleCodec(::DayflowerBlock)

        // バニラのシダと同じ大きさなのだ～🌱
        val SHAPE: VoxelShape = box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0)
    }

    override fun codec() = CODEC

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) = SHAPE
}
