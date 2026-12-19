package miragefairy2024.fabric.mixins.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public interface ItemEnchantmentsCallback {
    Event<ItemEnchantmentsCallback> EVENT = EventFactory.createArrayBacked(ItemEnchantmentsCallback.class, callbacks -> (itemInstance, mutableItemEnchantments) -> {
        for (ItemEnchantmentsCallback callback : callbacks) {
            callback.modifyItemEnchantments(itemInstance, mutableItemEnchantments);
        }
    });

    void modifyItemEnchantments(ItemInstance itemInstance, ItemEnchantments.Mutable mutableItemEnchantments);
}
