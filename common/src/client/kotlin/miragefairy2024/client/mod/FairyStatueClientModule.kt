package miragefairy2024.client.mod

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.client.util.CuboidItemModelOverlay
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.util.stack
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemDisplayContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4fc
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
context(_: ModContext)
fun initFairyStatueClientModule() {
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack.item !is FairyStatueBlockItem) return@RenderItemHandler
        val motif = stack.getFairyMotif()
        val itemStack = motif?.createFairyItemStack() ?: return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class FairyStatueItemModel(model: ItemModel, properties: ModelRenderProperties, transformation: Matrix4fc) :
    CuboidItemModelOverlay<ItemStackRenderState>(model, properties, transformation) {
// MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
            matrices.stack {
                matrices.scale(0.5F, 0.5F, 0.5F)
                val resultModel = Minecraft.getInstance().itemRenderer.getModel(itemStack, null, null, 0)
                Minecraft.getInstance().itemRenderer.render(itemStack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): ItemStackRenderState? {
        if (stack.item !is FairyStatueBlockItem) return null
        val fairy = stack.getFairyMotif()?.createFairyItemStack() ?: return null
        val fairyState = TrackingItemStackRenderState()
        resolver.updateForTopItem(fairyState, fairy, ItemDisplayContext.GUI, null, null, 0)
        if (fairyState.isAnimated) output.setAnimated()
        output.appendModelIdentityElement(fairyState.modelIdentity)
        return fairyState
    }

    override fun submit(argument: ItemStackRenderState?, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, lightCoords: Int, overlayCoords: Int, hasFoil: Boolean, outlineColor: Int) {
        if (argument == null) return
        poseStack.stack {
            poseStack.scale(0.5F, 0.5F, 0.5F)
            argument.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }
}
