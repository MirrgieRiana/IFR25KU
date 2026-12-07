package miragefairy2024.client.mixins.api;

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.inventory.Slot;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.jspecify.annotations.Nullable;
// MIGRATION2612_0 +++++ ADD END +++++ */

public interface SlotHovering {
    /** 画面座標のマウス位置と元の判定結果を受け取るのだ～🌱 */
    default boolean mirageFairy2024$isHovering(Slot slot, double mouseX, double mouseY, boolean hovering) {
        return hovering;
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    default void mirageFairy2024$withSlotScissor(GuiGraphicsExtractor graphics, @Nullable Slot slot, Runnable draw) {
        draw.run();
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
