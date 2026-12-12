package miragefairy2024

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.Block
// MIGRATION2612_0 +++++ ADD END +++++ */

var platformProxy: PlatformProxy? = null


interface PlatformProxy {
    fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler)
    fun registerComposterInput(item: Item, chance: Float)
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun registerBlockRenderLayer(block: Block, layer: BlockRenderLayer)
    fun getBlockRenderLayer(block: Block): BlockRenderLayer?
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

/* MIGRATION2612_0 +++++ ADD START +++++ //
enum class BlockRenderLayer {
    CUTOUT,
    TRANSLUCENT,
}

// MIGRATION2612_0 +++++ ADD END +++++ */
fun interface ModifyItemEnchantmentsHandler {
    fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
}
