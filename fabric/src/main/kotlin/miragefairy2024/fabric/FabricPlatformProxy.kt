package miragefairy2024.fabric

import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.ComposterBlock

private val blockRenderLayers = mutableMapOf<Block, BlockRenderLayer>()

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

    override fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer) {
        blockRenderLayers[block] = layer
    }

    override fun getBlockRenderLayer(block: Block) = blockRenderLayers[block]
}
