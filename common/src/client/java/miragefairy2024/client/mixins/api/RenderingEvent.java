package miragefairy2024.client.mixins.api;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.gui.Font;
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.gui.GuiGraphics;
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.gui.GuiGraphicsExtractor;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack;

public interface RenderingEvent {
    Event<RenderItemDecorationsCallback> RENDER_ITEM_DECORATIONS = EventFactory.of(callbacks -> (graphics, font, stack, x, y, text) -> {
        for (RenderItemDecorationsCallback callback : callbacks) {
            callback.renderItemDecorations(graphics, font, stack, x, y, text);
        }
    });

    interface RenderItemDecorationsCallback {
        // MIGRATION2612_0 ----- DELETE START ----- //
        void renderItemDecorations(GuiGraphics graphics, Font font, ItemStack stack, int x, int y, String text);
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        void renderItemDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y, String text);
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
