package miragefairy2024.client.fabric.mixins.mixin;

import miragefairy2024.client.fabric.mixins.api.TagsProviderApi;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

@Mixin(TagsProvider.class)
public class TagsProviderMixin {
    // TagsProvider.run で全エントリの検証後に作る TagFile のエントリ一覧を差し替えるのだ～🌱
    // MIGRATION2612_0 ----- DELETE START ----- //
    @ModifyArg(method = "method_27046", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagFile;<init>(Ljava/util/List;Z)V"), index = 0)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @ModifyArg(method = "lambda$run$5", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagFile;<init>(Ljava/util/List;Z)V"), index = 0)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private List<TagEntry> sortAndDeduplicateEntries(List<TagEntry> entries) {
        if (!TagsProviderApi.sorting) return entries;

        // TagEntry の文字列表現は、先頭の # でタグ参照を、末尾の ? で任意参照を区別するのだ～🌱
        TreeSet<TagEntry> sortedEntries = new TreeSet<>(Comparator.comparing(TagEntry::toString));
        sortedEntries.addAll(entries);
        return List.copyOf(sortedEntries);
    }
}
