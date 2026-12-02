package miragefairy2024.client.mixins.mixin;


@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    @Invoker("shouldRenderBlockOutline")
    boolean mirageFairy2024$shouldRenderBlockOutline();
}
