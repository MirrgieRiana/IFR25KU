package miragefairy2024.mixins.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import miragefairy2024.util.SaveDataMigration;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DataFixTypes.class)
public abstract class DataFixTypesMixin {
    @WrapOperation(
        method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;",
        at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/DataFixer;update(Lcom/mojang/datafixers/DSL$TypeReference;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;")
    )
    private <T> Dynamic<T> migrateSaveData(DataFixer fixer, DSL.TypeReference reference, Dynamic<T> input, int fromVersion, int toVersion, Operation<Dynamic<T>> original) {
        var migrated = SaveDataMigration.update((DataFixTypes) (Object) this, fixer, input, fromVersion, toVersion);
        return original.call(fixer, reference, migrated, fromVersion, toVersion);
    }
}
