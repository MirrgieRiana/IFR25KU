package miragefairy2024

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.block.Block

var platformProxy: PlatformProxy? = null


interface PlatformProxy {
    fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler)
    fun registerComposterInput(item: Item, chance: Float)
    fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer)
    fun getBlockRenderLayer(block: Block): BlockRenderLayer?
}

enum class BlockRenderLayer {
    CUTOUT,
    TRANSLUCENT,
}

fun interface ModifyItemEnchantmentsHandler {
    fun modifyItemEnchantments(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
}
