package miragefairy2024.client.mixins.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miragefairy2024.client.mixins.api.ContainerScreenLayout;
import miragefairy2024.client.mixins.api.SlotHovering;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin implements SlotHovering, ContainerScreenLayout {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @ModifyReturnValue(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("RETURN"))
    private boolean isHovering(boolean hovering, Slot slot, double mouseX, double mouseY) {
        return mirageFairy2024$isHovering(slot, mouseX, mouseY, hovering);
    }

    @ModifyExpressionValue(method = {"init()V", "hasClickedOutside", "extractSlot", "renderSlotContents", "getImageWidth()I"},
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;imageWidth:I"))
    private int getLayoutWidth(int vanillaWidth) {
        return mirageFairy2024$getImageWidth(vanillaWidth);
    }

    @ModifyExpressionValue(method = {"init()V", "hasClickedOutside", "getImageHeight()I"},
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;imageHeight:I"))
    private int getLayoutHeight(int vanillaHeight) {
        return mirageFairy2024$getImageHeight(vanillaHeight);
    }

    @WrapOperation(method = "extractContents", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlotHighlightBack(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlotHighlightFront(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
    })
    private void extractClippedSlotHighlight(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        mirageFairy2024$withSlotScissor(graphics, hoveredSlot, () -> original.call(screen, graphics));
    }
}
