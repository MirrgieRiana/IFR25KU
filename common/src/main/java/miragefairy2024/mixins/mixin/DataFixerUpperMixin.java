package miragefairy2024.mixins.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerUpper;
import com.mojang.serialization.Dynamic;
import miragefairy2024.lib.SavedItemStackDataFix;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DataFixerUpper.class, remap = false)
public abstract class DataFixerUpperMixin {
    @ModifyReturnValue(method = "update", at = @At("RETURN"), remap = false)
    private <T> Dynamic<T> fixSavedItemStacks(Dynamic<T> data, DSL.TypeReference type, Dynamic<T> input, int version, int newVersion) {
        if (version >= newVersion) return data;
        if (type == References.CHUNK || type == References.PLAYER || type == References.ENTITY_CHUNK) {
            DataFixer fixer = (DataFixer) (Object) this;
            if (fixer != DataFixers.getDataFixer()) return data; // 別の MOD などが作った独自の DataFixer に IFR の追加変換が割り込むことを防ぐのだぁ…🌧️
            return SavedItemStackDataFix.update(fixer, type, data, version, newVersion);
        } else {
            return data;
        }
    }
}
