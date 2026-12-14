package miragefairy2024.util

import miragefairy2024.ModContext
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

context(_: ModContext)
fun (() -> Item).registerItemGroup(itemGroup: ItemGroupCard) {
    itemGroup.addEntry { output ->
        output.accept(this())
    }
}

context(_: ModContext)
@Suppress("UnusedReceiverParameter")
fun (() -> Item).registerItemGroup(itemGroup: ItemGroupCard, supplier: () -> List<ItemStack>) {
    itemGroup.addEntry { output ->
        supplier().forEach { itemStack ->
            output.accept(itemStack)
        }
    }
}


class ItemGroupCard(
    val identifier: Identifier,
    val enName: String,
    val jaName: String,
    icon: () -> ItemStack,
) {
    private val entries = mutableListOf<(CreativeModeTab.Output) -> Unit>()

    val translation = Translation({ "itemGroup.${identifier.toLanguageKey()}" }, enName, jaName)
    val itemGroup: CreativeModeTab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, -1)
        .icon(icon)
        .title(text { translation() })
        .displayItems { _, output ->
            entries.forEach { addEntry ->
                addEntry(output)
            }
        }
        .build()

    context(_: ModContext)
    fun addEntry(entry: (CreativeModeTab.Output) -> Unit) {
        entries += entry
    }

    context(_: ModContext)
    fun init() {
        Registration(BuiltInRegistries.CREATIVE_MODE_TAB, identifier) { itemGroup }.register()
        translation.enJa()
    }
}
