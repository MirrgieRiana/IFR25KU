package miragefairy2024.mixins.api;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface LivingDeathCallback {
    Event<LivingDeathCallback> EVENT = EventFactory.createLoop(LivingDeathCallback.class);

    void afterDeath(LivingEntity entity, DamageSource source);
}
