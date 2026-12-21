package miragefairy2024.mixins.mixin;

import miragefairy2024.mixins.api.LivingDeathCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("TAIL"))
    private void mirageFairy2024OnDeath(DamageSource source, CallbackInfo ci) {
        LivingDeathCallback.EVENT.invoker().afterDeath((ServerPlayer) (Object) this, source);
    }
}
