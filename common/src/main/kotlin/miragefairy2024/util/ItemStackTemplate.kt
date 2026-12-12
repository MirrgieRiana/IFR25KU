package miragefairy2024.util

import net.minecraft.core.component.DataComponentPatch
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStackTemplate

fun Item.toTemplate(block: (DataComponentPatch.Builder) -> Unit): ItemStackTemplate {
    val builder: DataComponentPatch.Builder = DataComponentPatch.builder()
    block(builder)
    return ItemStackTemplate(this, builder.build())
}
