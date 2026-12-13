package miragefairy2024.fabric.mixins.impl;

import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class ItemEnchantmentsConverterHelper {
    public static ItemEnchantments convertItemEnchantments(ItemInstance itemInstance, ItemEnchantments itemEnchantments) {
        ItemEnchantments.Mutable mutableItemEnchantments = new ItemEnchantments.Mutable(itemEnchantments);
        ItemEnchantmentsCallback.EVENT.invoker().modifyItemEnchantments(itemInstance, mutableItemEnchantments);
        return mutableItemEnchantments.toImmutable();
    }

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
        ItemEnchantments.Mutable mutableItemEnchantments = new ItemEnchantments.Mutable(itemStack2.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        ItemEnchantmentsCallback.EVENT.invoker().modifyItemEnchantments(itemStack2, mutableItemEnchantments);
        itemStack2.set(DataComponents.ENCHANTMENTS, mutableItemEnchantments.toImmutable());
        return itemStack2;
    }
}
