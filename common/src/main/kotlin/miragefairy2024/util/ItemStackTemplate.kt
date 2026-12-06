package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions

val WATER_BOTTLE_ITEM_STACK_TEMPLATE: ItemStackTemplate = ItemStackTemplate(
    Items.POTION,
    DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, PotionContents(Potions.WATER)).build(),
)
// MIGRATION2612_0 +++++ ADD END +++++ */
