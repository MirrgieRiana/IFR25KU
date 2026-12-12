package miragefairy2024.fabric.mixins.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack;
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.ItemEnchantments;

public interface ItemEnchantmentsCallback {
    // MIGRATION2612_0 ----- DELETE START ----- //
    Event<ItemEnchantmentsCallback> EVENT = EventFactory.createArrayBacked(ItemEnchantmentsCallback.class, callbacks -> (itemStack, mutableItemEnchantments) -> {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    Event<ItemEnchantmentsCallback> EVENT = EventFactory.createArrayBacked(ItemEnchantmentsCallback.class, callbacks -> (itemInstance, mutableItemEnchantments) -> {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        for (ItemEnchantmentsCallback callback : callbacks) {
            // MIGRATION2612_0 ----- DELETE START ----- //
            callback.modifyItemEnchantments(itemStack, mutableItemEnchantments);
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            callback.modifyItemEnchantments(itemInstance, mutableItemEnchantments);
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    });

    // MIGRATION2612_0 ----- DELETE START ----- //
    void modifyItemEnchantments(ItemStack itemStack, ItemEnchantments.Mutable mutableItemEnchantments);
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    void modifyItemEnchantments(ItemInstance itemInstance, ItemEnchantments.Mutable mutableItemEnchantments);
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
