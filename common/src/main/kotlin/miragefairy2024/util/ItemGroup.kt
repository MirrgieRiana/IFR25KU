package miragefairy2024.util

import miragefairy2024.ModContext
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

private val itemGroupEntries = mutableMapOf<ResourceKey<CreativeModeTab>, MutableList<(CreativeModeTab.Output) -> Unit>>()

context(_: ModContext)
fun (() -> Item).registerItemGroup(itemGroup: ResourceKey<CreativeModeTab>) {
    itemGroupEntries.getOrPut(itemGroup) { mutableListOf() }.add { output ->
        output.accept(this())
    }
}

context(_: ModContext)
@Suppress("UnusedReceiverParameter")
fun (() -> Item).registerItemGroup(itemGroup: ResourceKey<CreativeModeTab>, supplier: () -> List<ItemStack>) {
    itemGroupEntries.getOrPut(itemGroup) { mutableListOf() }.add { output ->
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
    val translation = Translation({ "itemGroup.${identifier.toLanguageKey()}" }, enName, jaName)
    val itemGroupKey = Registries.CREATIVE_MODE_TAB with identifier
    val itemGroup: CreativeModeTab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, -1)
        .icon(icon)
        .title(text { translation() })
        .displayItems { _, output ->
            itemGroupEntries[itemGroupKey].orEmpty().forEach { addEntry ->
                addEntry(output)
            }
        }
        .build()

    context(_: ModContext)
    fun init() {
        Registration(BuiltInRegistries.CREATIVE_MODE_TAB, identifier) { itemGroup }.register()
        translation.enJa()
    }
}
