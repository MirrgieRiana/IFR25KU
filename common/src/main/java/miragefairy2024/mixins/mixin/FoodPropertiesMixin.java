package miragefairy2024.mixins.mixin;

import miragefairy2024.mixins.api.EatFoodCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {
    @Inject(method = "onConsume", at = @At("TAIL"))
    private void eatFood(Level level, LivingEntity entity, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        EatFoodCallback.EVENT.invoker().eatFood(entity, level, stack, (FoodProperties) (Object) this);
    }
}
