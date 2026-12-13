package miragefairy2024.fabric.mixins.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import miragefairy2024.fabric.mixins.impl.ItemEnchantmentsConverterHelper;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.item.ItemInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemPredicate.class)
public class ItemPredicateMixin {
    @Inject(method = "test(Lnet/minecraft/world/item/ItemInstance;)Z", at = @At(value = "HEAD"))
    public void test(ItemInstance itemInstance, CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 0, argsOnly = true) LocalRef<ItemInstance> itemInstanceRef) {
        itemInstanceRef.set(ItemEnchantmentsConverterHelper.convertItemInstance(itemInstanceRef.get()));
    }
}
