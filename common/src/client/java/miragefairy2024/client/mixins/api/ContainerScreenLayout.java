package miragefairy2024.client.mixins.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public interface ContainerScreenLayout {
    default int mirageFairy2024$getImageWidth(int vanillaWidth) {
        return vanillaWidth;
    }

    default int mirageFairy2024$getImageHeight(int vanillaHeight) {
        return vanillaHeight;
    }

    default void mirageFairy2024$withSlotScissor(GuiGraphicsExtractor graphics, @Nullable Slot slot, Runnable draw) {
        draw.run();
    }
}
