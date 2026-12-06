package miragefairy2024.client.mixins.mixin;


@Mixin(AbstractRecipeBookScreen.class)
public interface AbstractRecipeBookScreenAccessor {
    @Accessor("recipeBookComponent")
    RecipeBookComponent<?> mirageFairy2024$getRecipeBookComponent();
}
