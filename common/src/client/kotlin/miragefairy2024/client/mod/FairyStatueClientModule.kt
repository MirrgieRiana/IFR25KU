package miragefairy2024.client.mod

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.ModContext
import miragefairy2024.client.util.CuboidItemModelOverlay
import miragefairy2024.client.util.stack
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.FairyStatueCard
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack

context(_: ModContext)
fun initFairyStatueClientModule() {
    val statueIds = FairyStatueCard.entries.map { it.identifier }.toSet()
    ModelLoadingPlugin.register { context ->
        context.modifyItemModelAfterBake().register { model, bakeContext ->
            if (bakeContext.itemId() !in statueIds) return@register model
            val source = bakeContext.sourceModel() as? CuboidItemModelWrapper.Unbaked ?: return@register model
            FairyStatueItemModel(model, source, bakeContext)
        }
    }
}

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
        }
    }
}
