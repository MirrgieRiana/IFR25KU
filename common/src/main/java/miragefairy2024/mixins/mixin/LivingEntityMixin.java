package miragefairy2024.mixins.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import miragefairy2024.mixins.api.DamageCallback;
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mixins.api.EatFoodCallback;
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mixins.api.EquippedItemBrokenCallback;
import miragefairy2024.mixins.api.LivingDeathCallback;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.server.level.ServerLevel;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.food.FoodProperties;
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.Item;
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack;
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    public LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void eatFood(Level level, ItemStack stack, FoodProperties foodProperties, CallbackInfoReturnable<ItemStack> info) {
        EatFoodCallback.EVENT.invoker().eatFood((LivingEntity) (Object) this, level, stack, foodProperties);
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    // MIGRATION2612_0 ----- DELETE START ----- //
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void damage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 0, argsOnly = true) LocalFloatRef amount2) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void damage(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 0, argsOnly = true) LocalFloatRef amount2) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        float newAmount2 = DamageCallback.EVENT.invoker().modifyDamageAmount((LivingEntity) (Object) this, source, amount2.get());
        if (newAmount2 <= 0F) {
            cir.setReturnValue(false);
        } else {
            amount2.set(newAmount2);
        }
    }

    @Inject(method = "onEquippedItemBroken", at = @At("TAIL"))
    private void onEquippedItemBroken(Item item, EquipmentSlot slot, CallbackInfo ci) {
        EquippedItemBrokenCallback.EVENT.invoker().onEquippedItemBroken((LivingEntity) (Object) this, item, slot);
    }

    @Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;broadcastEntityEvent(Lnet/minecraft/world/entity/Entity;B)V"))
    private void mirageFairy2024OnDeath(DamageSource source, CallbackInfo ci) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (!this.level().isClientSide) {
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (!this.level().isClientSide()) {
        // MIGRATION2612_0 +++++ ADD END +++++ */
            LivingDeathCallback.EVENT.invoker().afterDeath((LivingEntity) (Object) this, source);
        }
    }
}
