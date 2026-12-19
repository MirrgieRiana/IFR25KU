package miragefairy2024.client.mixins.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import miragefairy2024.client.mixins.api.ChildMouseClickListener;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerEventHandler.class)
public interface ContainerEventHandlerMixin {
    @ModifyExpressionValue(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/events/GuiEventListener;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"))
    private boolean onChildMouseClicked(boolean consumed) {
        if (consumed && this instanceof ChildMouseClickListener listener) {
            listener.mirageFairy2024$onChildMouseClickConsumed();
        }
        return consumed;
    }
}
