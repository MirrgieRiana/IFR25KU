package miragefairy2024.fabric.mixins.impl;

import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback;
import net.minecraft.core.component.DataComponents;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.ItemInstance;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class ItemEnchantmentsConverterHelper {
    // MIGRATION2612_0 ----- DELETE START ----- //
    public static ItemEnchantments convertItemEnchantments(ItemStack itemStack, ItemEnchantments itemEnchantments) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    public static ItemEnchantments convertItemEnchantments(ItemInstance itemInstance, ItemEnchantments itemEnchantments) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        ItemEnchantments.Mutable mutableItemEnchantments = new ItemEnchantments.Mutable(itemEnchantments);
        // MIGRATION2612_0 ----- DELETE START ----- //
        ItemEnchantmentsCallback.EVENT.invoker().modifyItemEnchantments(itemStack, mutableItemEnchantments);
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ItemEnchantmentsCallback.EVENT.invoker().modifyItemEnchantments(itemInstance, mutableItemEnchantments);
        // MIGRATION2612_0 +++++ ADD END +++++ */
        return mutableItemEnchantments.toImmutable();
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    public static ItemStack convertItemStack(ItemStack itemStack) {
        ItemStack itemStack2 = itemStack.copy();
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    public static ItemInstance convertItemInstance(ItemInstance itemInstance) {
        ItemStack itemStack2;
        if (itemInstance instanceof ItemStack stack) {
            itemStack2 = stack.copy();
        } else if (itemInstance instanceof ItemStackTemplate template) {
            ItemEnchantments itemEnchantments = convertItemEnchantments(template, template.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
            PatchedDataComponentMap components = new PatchedDataComponentMap(template.item().components());
            components.restorePatch(template.components());
            components.set(DataComponents.ENCHANTMENTS, itemEnchantments);
            return new ItemStackTemplate(template.item(), template.count(), components.asPatch());
        } else {
            return itemInstance;
        }
    // MIGRATION2612_0 +++++ ADD END +++++ */
        ItemEnchantments.Mutable mutableItemEnchantments = new ItemEnchantments.Mutable(itemStack2.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        ItemEnchantmentsCallback.EVENT.invoker().modifyItemEnchantments(itemStack2, mutableItemEnchantments);
        itemStack2.set(DataComponents.ENCHANTMENTS, mutableItemEnchantments.toImmutable());
        return itemStack2;
    }
}
