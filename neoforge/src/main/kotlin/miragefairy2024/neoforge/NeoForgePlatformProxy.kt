package miragefairy2024.neoforge

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.BlockRenderLayer
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.Block
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent

/* MIGRATION2612_0 +++++ ADD START +++++ //
private val blockRenderLayers = mutableMapOf<Block, BlockRenderLayer>()

// MIGRATION2612_0 +++++ ADD END +++++ */
class NeoForgePlatformProxy : PlatformProxy {
    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        NeoForge.EVENT_BUS.addListener(GetEnchantmentLevelEvent::class.java) { e ->
            handler.modifyItemEnchantments(e.stack, e.enchantments, e.lookup)
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        // nop
    }
    /* MIGRATION2612_0 +++++ ADD START +++++ //

    override fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer) {
        blockRenderLayers[block] = layer
    }

    override fun getBlockRenderLayer(block: Block) = blockRenderLayers[block]
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
