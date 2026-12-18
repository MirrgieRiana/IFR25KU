package miragefairy2024

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.Item
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments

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
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun modifyItemEnchantments(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
