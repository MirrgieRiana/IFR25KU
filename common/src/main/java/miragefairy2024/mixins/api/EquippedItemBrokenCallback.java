package miragefairy2024.mixins.api;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

public interface EquippedItemBrokenCallback {
    Event<EquippedItemBrokenCallback> EVENT = EventFactory.of(callbacks -> (entity, item, slot) -> {
        for (EquippedItemBrokenCallback callback : callbacks) {
            callback.onEquippedItemBroken(entity, item, slot);
        }
    });

    void onEquippedItemBroken(LivingEntity entity, Item item, EquipmentSlot slot);
}
