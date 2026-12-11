package miragefairy2024.client.mixins.mixin;

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.vertex.PoseStack;
import miragefairy2024.mixin.client.api.RenderItemHandler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
// MIGRATION2612_0 ----- DELETE END ----- //
import org.spongepowered.asm.mixin.Mixin;
// MIGRATION2612_0 ----- DELETE START ----- //
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.spongepowered.asm.mixin.Pseudo;
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
@Mixin(ItemRenderer.class)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.entity.ItemRenderer")
// MIGRATION2612_0 +++++ ADD END +++++ */
public abstract class ItemRendererMixin {
    // MIGRATION2612_0 ----- DELETE START ----- //
    @Inject(method = "render", at = @At(value = "HEAD"))
    private void renderItem(ItemStack stack, ItemDisplayContext renderMode, boolean leftHanded, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, BakedModel model, CallbackInfo ci) {
        RenderItemHandler.Companion.getINSTANCE().renderItem(stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model);
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
}
