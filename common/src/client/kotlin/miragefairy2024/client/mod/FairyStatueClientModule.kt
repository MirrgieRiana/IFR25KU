package miragefairy2024.client.mod

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.ModContext
import miragefairy2024.client.util.CuboidItemModelOverlay
import miragefairy2024.client.util.stack
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.FairyStatueCard
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4fc

context(_: ModContext)
fun initFairyStatueClientModule() {
    FairyStatueCard.entries.forEach { card ->
        CuboidItemModelOverlay.register(card.identifier, ::FairyStatueItemModel)
    }
}

private class FairyStatueItemModel(model: ItemModel, properties: ModelRenderProperties, transformation: Matrix4fc) :
    CuboidItemModelOverlay<ItemStackRenderState>(model, properties, transformation) {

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
