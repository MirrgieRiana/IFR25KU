package miragefairy2024.client.mod.fairyquest

/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.vertex.PoseStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import com.mojang.math.Axis
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.util.stack
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.isNotIn
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.Minecraft
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.resources.model.ModelResourceLocation
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.core.Direction
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.Mth
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.RandomSource
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemDisplayContext
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.Items
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NetherPortalBlock
// MIGRATION2612_0 +++++ ADD END +++++ */

context(_: ModContext)
fun initFairyQuestClientModule() {
    // MIGRATION2612_0 ----- DELETE START ----- //
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack isNotIn FairyQuestCardCard.item()) return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    ModelLoadingPlugin.register { context ->
        context.modifyItemModelAfterBake().register { model, bakeContext ->
            if (bakeContext.itemId() != FairyQuestCardCard.identifier) return@register model
            val source = bakeContext.sourceModel() as? CuboidItemModelWrapper.Unbaked ?: return@register model
            FairyQuestItemModel(model, source, bakeContext)
        }
    }
}
    // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
            // TODO モデルに
            matrices.stack {
                matrices.translate(0F, 1F / 16F, 0F)
                matrices.scale(0.5F, 0.5F, 0.01F)
                val resultModel = Minecraft.getInstance().modelManager.getModel(ModelResourceLocation(ResourceLocation("minecraft", "nether_portal"), "axis=x"))
                Minecraft.getInstance().itemRenderer.render(Items.DIRT.createItemStack(), ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
private class FairyQuestOverlay(val portal: List<BlockStateModelPart>, val icon: ItemStackRenderState?)
            // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
            val recipe = stack.getFairyQuestRecipe()
            if (recipe != null) {
                matrices.stack {
                    matrices.translate(0F, 1F / 16F, 0.02F)
                    matrices.scale(0.45F, 0.45F, 0.01F)
                    val resultModel = Minecraft.getInstance().itemRenderer.getModel(recipe.icon(), null, null, 0)
                    Minecraft.getInstance().itemRenderer.render(recipe.icon(), ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
                }
                matrices.stack {
                    matrices.translate(0F, 1F / 16F, -0.02F)
                    matrices.scale(0.45F, 0.45F, 0.01F)
                    matrices.mulPose(Axis.YP.rotation(Mth.TWO_PI * 0.5F))
                    val resultModel = Minecraft.getInstance().itemRenderer.getModel(recipe.icon(), null, null, 0)
                    Minecraft.getInstance().itemRenderer.render(recipe.icon(), ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
                }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
private class FairyQuestItemModel(model: ItemModel, source: CuboidItemModelWrapper.Unbaked, context: ModelModifier.AfterBakeItem.Context) :
    CuboidItemModelOverlay<FairyQuestOverlay>(model, source, context) {

    private val portalBlockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X)

    override fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): FairyQuestOverlay? {
        if (stack isNotIn FairyQuestCardCard.item()) return null
        val portalModel = Minecraft.getInstance().modelManager.blockStateModelSet.get(portalBlockState)
        val portalParts = buildList { portalModel.collectParts(RandomSource.create(0), this) }
        val icon = stack.getFairyQuestRecipe()?.icon()?.let { iconStack ->
            TrackingItemStackRenderState().also { state ->
                resolver.updateForTopItem(state, iconStack, ItemDisplayContext.GUI, null, null, 0)
                output.appendModelIdentityElement(state.modelIdentity)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }
        output.setAnimated() // ポータルのテクスチャはアニメーションするのだ～🌱
        return FairyQuestOverlay(portalParts, icon)
    }
        // MIGRATION2612_0 +++++ ADD END +++++ */

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun submit(argument: FairyQuestOverlay?, matrices: PoseStack, collector: SubmitNodeCollector, light: Int, overlay: Int, hasFoil: Boolean, outlineColor: Int) {
        if (argument == null) return
        matrices.stack {
            matrices.translate(0F, 1F / 16F, 0F)
            matrices.scale(0.5F, 0.5F, 0.01F)
            matrices.translate(-0.5F, -0.5F, -0.5F)
            collector.submitBlockModel(matrices, RenderTypes.cutoutMovingBlock(), argument.portal, intArrayOf(), light, overlay, outlineColor)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        }
/* MIGRATION2612_0 +++++ ADD START +++++ //

        val icon = argument.icon ?: return
        matrices.stack {
            matrices.translate(0F, 1F / 16F, 0.02F)
            matrices.scale(0.45F, 0.45F, 0.01F)
            icon.submit(matrices, collector, light, overlay, outlineColor)
        }
        matrices.stack {
            matrices.translate(0F, 1F / 16F, -0.02F)
            matrices.scale(0.45F, 0.45F, 0.01F)
            matrices.mulPose(Axis.YP.rotation(Mth.TWO_PI * 0.5F))
            icon.submit(matrices, collector, light, overlay, outlineColor)
        }
// MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
