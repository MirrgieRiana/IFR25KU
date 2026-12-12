package miragefairy2024.client.mixins.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    @Invoker("shouldRenderBlockOutline")
    boolean mirageFairy2024$shouldRenderBlockOutline();
}
