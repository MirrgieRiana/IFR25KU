package miragefairy2024.client.mixins.mixin;

import miragefairy2024.client.mixins.api.RenderingEvent;
import net.minecraft.client.gui.Font;
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics;
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// MIGRATION2612_0 ----- DELETE START ----- //
@Mixin(GuiGraphics.class)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
@Mixin(GuiGraphicsExtractor.class)
// MIGRATION2612_0 +++++ ADD END +++++ */
public class GuiGraphicsMixin {
    // MIGRATION2612_0 ----- DELETE START ----- //
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "TAIL"))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Inject(method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "TAIL"))
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private void renderItemDecorations(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        RenderingEvent.RENDER_ITEM_DECORATIONS.invoker().renderItemDecorations((GuiGraphics) (Object) this, font, stack, x, y, text);
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        RenderingEvent.RENDER_ITEM_DECORATIONS.invoker().renderItemDecorations((GuiGraphicsExtractor) (Object) this, font, stack, x, y, text);
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
