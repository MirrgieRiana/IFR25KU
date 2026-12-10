package miragefairy2024.client.mod

/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.vertex.PoseStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.util.stack
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.fairy.FairyStatueBlockItem
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.fairy.FairyStatueCard
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemDisplayContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */

context(_: ModContext)
fun initFairyStatueClientModule() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack.item !is FairyStatueBlockItem) return@RenderItemHandler
        val motif = stack.getFairyMotif()
        val itemStack = motif?.createFairyItemStack() ?: return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val statueIds = FairyStatueCard.entries.map { it.identifier }.toSet()
    ModelLoadingPlugin.register { context ->
        context.modifyItemModelAfterBake().register { model, bakeContext ->
            if (bakeContext.itemId() !in statueIds) return@register model
            val source = bakeContext.sourceModel() as? CuboidItemModelWrapper.Unbaked ?: return@register model
            FairyStatueItemModel(model, source, bakeContext)
        }
    }
}
    // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
            matrices.stack {
                matrices.scale(0.5F, 0.5F, 0.5F)
                val resultModel = Minecraft.getInstance().itemRenderer.getModel(itemStack, null, null, 0)
                Minecraft.getInstance().itemRenderer.render(itemStack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
private class FairyStatueItemModel(model: ItemModel, source: CuboidItemModelWrapper.Unbaked, context: ModelModifier.AfterBakeItem.Context) :
    CuboidItemModelOverlay<ItemStackRenderState>(model, source, context) {

    override fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): ItemStackRenderState? {
        if (stack.item !is FairyStatueBlockItem) return null
        val fairy = stack.getFairyMotif()?.createFairyItemStack() ?: return null
        val fairyState = TrackingItemStackRenderState()
        resolver.updateForTopItem(fairyState, fairy, ItemDisplayContext.GUI, null, null, 0)
        if (fairyState.isAnimated) output.setAnimated()
        output.appendModelIdentityElement(fairyState.modelIdentity)
        return fairyState
    }

    override fun submit(argument: ItemStackRenderState?, matrices: PoseStack, collector: SubmitNodeCollector, light: Int, overlay: Int, hasFoil: Boolean, outlineColor: Int) {
        if (argument == null) return
        matrices.stack {
            matrices.scale(0.5F, 0.5F, 0.5F)
            argument.submit(matrices, collector, light, overlay, outlineColor)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }
}
