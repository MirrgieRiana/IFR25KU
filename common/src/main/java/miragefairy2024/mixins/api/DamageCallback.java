package miragefairy2024.mixins.api;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface DamageCallback {
    Event<DamageCallback> EVENT = EventFactory.of(callbacks -> (entity, source, amount) -> {
        for (DamageCallback callback : callbacks) {
            amount = callback.modifyDamageAmount(entity, source, amount);
        }
        return amount;
    });

    float modifyDamageAmount(LivingEntity entity, DamageSource source, float amount);
}
