package miragefairy2024.util

import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup as FabricCreativeModeTab
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents as CreativeModeTabEvents
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
// MIGRATION2612_0 +++++ ADD END +++++ */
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

context(_: ModContext)
fun (() -> Item).registerItemGroup(itemGroup: ResourceKey<CreativeModeTab>) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    CreativeModeTabEvents.modifyEntriesEvent(itemGroup).register {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    CreativeModeTabEvents.modifyOutputEvent(itemGroup).register {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        it.accept(this())
    }
}

context(_: ModContext)
@Suppress("UnusedReceiverParameter")
fun (() -> Item).registerItemGroup(itemGroup: ResourceKey<CreativeModeTab>, supplier: () -> List<ItemStack>) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    CreativeModeTabEvents.modifyEntriesEvent(itemGroup).register {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    CreativeModeTabEvents.modifyOutputEvent(itemGroup).register {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        supplier().forEach { itemStack ->
            it.accept(itemStack)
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
    val itemGroup: CreativeModeTab = FabricCreativeModeTab.builder()
        .icon(icon)
        .title(text { translation() })
        .build()

    context(_: ModContext)
    fun init() {
        Registration(BuiltInRegistries.CREATIVE_MODE_TAB, identifier) { itemGroup }.register()
        translation.enJa()
    }
}
