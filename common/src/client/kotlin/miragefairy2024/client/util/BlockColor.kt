package miragefairy2024.client.util
/* MIGRATION2612_0 +++++ ADD START +++++ //

import miragefairy2024.ModEvents
import net.minecraft.client.color.block.BlockTintSource
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.util.ARGB
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

fun registerBlockTintSources(register: (List<BlockTintSource>, Block) -> Unit) {
    ModEvents.onRegisterBlockColorProvider.fire {
        val (block, provider) = it()
        val tintSource: BlockTintSource = object : BlockTintSource {
            override fun color(state: BlockState) = ARGB.opaque(provider(state, null, null, 0))
            override fun colorInWorld(state: BlockState, level: BlockAndTintGetter, pos: BlockPos) = ARGB.opaque(provider(state, level, pos, 0))
        }
        register(listOf(tintSource), block)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
