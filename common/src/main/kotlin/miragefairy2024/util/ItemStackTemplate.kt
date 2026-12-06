package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStackTemplate

fun Item.toTemplate(configure: (DataComponentPatch.Builder) -> Unit): ItemStackTemplate {
    val builder: DataComponentPatch.Builder = DataComponentPatch.builder()
    configure(builder)
    return ItemStackTemplate(this, builder.build())
}
// MIGRATION2612_0 +++++ ADD END +++++ */
