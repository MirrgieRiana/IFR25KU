package miragefairy2024.mixins.mixin;

import miragefairy2024.mixins.api.TagBuilderApi;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

@Mixin(TagBuilder.class)
public class TagBuilderMixin {
    @Inject(method = "build", at = @At("RETURN"), cancellable = true)
    private void build(CallbackInfoReturnable<List<TagEntry>> cir) {
        if (TagBuilderApi.sorting) {
            TreeSet<TagEntry> entries = new TreeSet<>(Comparator.comparing(TagEntry::toString));
            entries.addAll(cir.getReturnValue());
            cir.setReturnValue(List.copyOf(entries));
        }
    }
}
