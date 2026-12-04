package miragefairy2024.mod.materials.contents

import com.mojang.serialization.MapCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.block.TransparentBlock
import net.minecraft.world.level.block.state.BlockState

class SemiOpaqueTransparentBlock(settings: Properties) : TransparentBlock(settings) {
    companion object {
        val CODEC: MapCodec<SemiOpaqueTransparentBlock> = simpleCodec(::SemiOpaqueTransparentBlock)
    }

    override fun codec() = CODEC

    @Suppress("OVERRIDE_DEPRECATION")
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getLightBlock(state: BlockState, level: BlockGetter, pos: BlockPos) = 1
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getLightDampening(state: BlockState) = 1
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
