package miragefairy2024.mixins.mixin;


@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {
    @Inject(method = "onConsume", at = @At("TAIL"))
    private void eatFood(Level level, LivingEntity entity, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        EatFoodCallback.EVENT.invoker().eatFood(entity, level, stack, (FoodProperties) (Object) this);
    }
}
