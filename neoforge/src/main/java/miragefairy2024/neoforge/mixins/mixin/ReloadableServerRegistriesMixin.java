package miragefairy2024.neoforge.mixins.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import miragefairy2024.neoforge.NeoForgeLootTables;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

@Mixin(ReloadableServerRegistries.class)
public abstract class ReloadableServerRegistriesMixin {
    // MIGRATION2612_0 ----- DELETE START ----- //
    @WrapOperation(method = "scheduleElementParse", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @WrapOperation(method = "scheduleRegistryLoad", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private static <T> CompletableFuture<T> mirageFairy2024LoadWithPackSource(Supplier<T> supplier, Executor executor, Operation<CompletableFuture<T>> original, @Local(argsOnly = true) ResourceManager resources) {
        return original.call((Supplier<T>) () -> NeoForgeLootTables.withResourceManager(resources, supplier), executor);
    }
}
