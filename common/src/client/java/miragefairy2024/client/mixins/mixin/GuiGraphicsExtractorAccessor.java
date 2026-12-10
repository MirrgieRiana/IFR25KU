package miragefairy2024.client.mixins.mixin;


@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessor {
    @Invoker("componentHoverEffect")
    void mirageFairy2024$componentHoverEffect(Font font, Style style, int mouseX, int mouseY);
}
