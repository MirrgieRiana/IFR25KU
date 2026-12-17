package miragefairy2024.fabric

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.BlockRenderLayer
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.Block
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.ComposterBlock

/* MIGRATION2612_0 +++++ ADD START +++++ //
private val blockRenderLayers = mutableMapOf<Block, BlockRenderLayer>()

// MIGRATION2612_0 +++++ ADD END +++++ */
class FabricPlatformProxy : PlatformProxy {
    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        ItemEnchantmentsCallback.EVENT.register { itemStack, mutableItemEnchantments ->
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ItemEnchantmentsCallback.EVENT.register { itemInstance, mutableItemEnchantments ->
        // MIGRATION2612_0 +++++ ADD END +++++ */
            val server = currentServer ?: return@register
            // MIGRATION2612_0 ----- DELETE START ----- //
            handler.modifyItemEnchantments(itemStack, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            handler.modifyItemEnchantments(itemInstance, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        ComposterBlock.COMPOSTABLES.put(item, chance)
    }
    /* MIGRATION2612_0 +++++ ADD START +++++ //

    override fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer) {
        blockRenderLayers[block] = layer
    }

    override fun getBlockRenderLayer(block: Block) = blockRenderLayers[block]
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
