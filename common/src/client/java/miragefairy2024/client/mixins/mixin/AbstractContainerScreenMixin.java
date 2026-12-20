package miragefairy2024.client.mixins.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miragefairy2024.client.mixins.api.ContainerScreenLayout;
import miragefairy2024.client.mixins.api.SlotHovering;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin implements ContainerScreenLayout, SlotHovering {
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

    @ModifyReturnValue(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("RETURN"))
    private boolean isHovering(boolean hovering, Slot slot, double mouseX, double mouseY) {
        return mirageFairy2024$isHovering(slot, mouseX, mouseY, hovering);
    }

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
}
