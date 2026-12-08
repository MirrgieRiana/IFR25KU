package miragefairy2024.client.mixins.mixin;

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.spongepowered.asm.mixin.Mixin;
// MIGRATION2612_0 ----- DELETE START ----- //
import org.spongepowered.asm.mixin.Pseudo;
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.spongepowered.asm.mixin.gen.Accessor;
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen", remap = false)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
@Mixin(AbstractRecipeBookScreen.class)
// MIGRATION2612_0 +++++ ADD END +++++ */
public interface AbstractRecipeBookScreenAccessor {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Accessor("recipeBookComponent")
    RecipeBookComponent<?> mirageFairy2024$getRecipeBookComponent();
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
