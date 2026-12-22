package miragefairy2024.client.mixins.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public interface SlotHovering {
    /** 画面座標のマウス位置と元の判定結果を受け取るのだ～🌱 */
    default boolean mirageFairy2024$isHovering(Slot slot, double mouseX, double mouseY, boolean hovering) {
        return hovering;
    }

    default void mirageFairy2024$withSlotScissor(GuiGraphicsExtractor graphics, @Nullable Slot slot, Runnable draw) {
        draw.run();
    }
}
