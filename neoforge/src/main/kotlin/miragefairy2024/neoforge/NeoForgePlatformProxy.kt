package miragefairy2024.neoforge

import miragefairy2024.BlockRenderLayer
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent

private val blockRenderLayers = mutableMapOf<Block, BlockRenderLayer>()

class NeoForgePlatformProxy : PlatformProxy {
    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        NeoForge.EVENT_BUS.addListener(GetEnchantmentLevelEvent::class.java) { e ->
            handler.modifyItemEnchantments(e.stack, e.enchantments, e.lookup)
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        // nop
    }

    override fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer) {
        blockRenderLayers[block] = layer
    }

    override fun getBlockRenderLayer(block: Block) = blockRenderLayers[block]
}
