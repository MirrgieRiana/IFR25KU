package miragefairy2024.mixins.mixin;

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mixins.api.EatFoodCallback;
import net.minecraft.world.entity.LivingEntity;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.food.FoodProperties;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.spongepowered.asm.mixin.Mixin;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
// MIGRATION2612_0 +++++ ADD END +++++ */

@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Inject(method = "onConsume", at = @At("TAIL"))
    private void eatFood(Level level, LivingEntity entity, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        EatFoodCallback.EVENT.invoker().eatFood(entity, level, stack, (FoodProperties) (Object) this);
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
