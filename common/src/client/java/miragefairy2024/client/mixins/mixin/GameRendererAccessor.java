package miragefairy2024.client.mixins.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.spongepowered.asm.mixin.gen.Invoker;
// MIGRATION2612_0 +++++ ADD END +++++ */

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Invoker("shouldRenderBlockOutline")
    boolean mirageFairy2024$shouldRenderBlockOutline();
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
