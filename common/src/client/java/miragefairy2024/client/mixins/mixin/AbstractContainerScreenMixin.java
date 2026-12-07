package miragefairy2024.client.mixins.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miragefairy2024.client.mixins.api.ContainerScreenLayout;
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mixins.api.SlotHovering;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.spongepowered.asm.mixin.Mixin;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
// MIGRATION2612_0 ----- DELETE START ----- //
public class AbstractContainerScreenMixin implements SlotHovering {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
public class AbstractContainerScreenMixin implements ContainerScreenLayout, SlotHovering {
// MIGRATION2612_0 +++++ ADD END +++++ */
    @ModifyReturnValue(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("RETURN"))
    private boolean isHovering(boolean hovering, Slot slot, double mouseX, double mouseY) {
        return mirageFairy2024$isHovering(slot, mouseX, mouseY, hovering);
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Shadow
    @Final
    @Mutable
    protected int imageWidth;

    @Shadow
    @Final
    @Mutable
    protected int imageHeight;

    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Override
    public void mirageFairy2024$setImageSize(int width, int height) {
        imageWidth = width;
        imageHeight = height;
    }

    @WrapOperation(method = "extractContents", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlotHighlightBack(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlotHighlightFront(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
    })
    private void extractClippedSlotHighlight(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        mirageFairy2024$withSlotScissor(graphics, hoveredSlot, () -> original.call(screen, graphics));
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
