package miragefairy2024.client.mod.fairyquest

import com.mojang.math.Axis
import miragefairy2024.ModContext
import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.client.util.stack
import miragefairy2024.mixin.client.api.RenderItemHandler
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
import miragefairy2024.util.identifierOf
import miragefairy2024.util.createItemStack
import miragefairy2024.util.isNotIn
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.Items
import org.joml.Matrix4f

private val FRONT_ICON_TRANSFORMATION: Matrix4f = Matrix4f().translation(0F, 1F / 16F, 0.02F).scale(0.45F, 0.45F, 0.01F)
private val BACK_ICON_TRANSFORMATION: Matrix4f = Matrix4f().translation(0F, 1F / 16F, -0.02F).scale(0.45F, 0.45F, 0.01F).rotate(Axis.YP.rotation(Mth.TWO_PI * 0.5F))

context(_: ModContext)
fun initFairyQuestClientModule() {
    CuboidItemModelOverlay.register(FairyQuestCardCard.identifier, ::FairyQuestItemModel)
}

private class FairyQuestOverlay(val portal: List<BlockStateModelPart>, val icon: ItemStackRenderState?)

private class FairyQuestItemModel(model: ItemModel, properties: ModelRenderProperties, transformation: Matrix4fc) :
    CuboidItemModelOverlay<FairyQuestOverlay>(model, properties, transformation) {

    private val portalBlockState: BlockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X)

    override fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): FairyQuestOverlay? {
        if (stack isNotIn FairyQuestCardCard.item()) return null
        val portalModel: BlockStateModel = Minecraft.getInstance().modelManager.blockStateModelSet.get(portalBlockState)
        val portalParts = buildList { portalModel.collectParts(RandomSource.create(0), this) }
        val iconStack = stack.getFairyQuestRecipe()?.icon()
        val icon = if (iconStack != null) {
            TrackingItemStackRenderState().also { state ->
                resolver.updateForTopItem(state, iconStack, ItemDisplayContext.GUI, null, null, 0)
                output.appendModelIdentityElement(state.modelIdentity)
            }
        } else {
            null
        }
        output.setAnimated() // ポータルのテクスチャはアニメーションするのだ～🌱
        return FairyQuestOverlay(portalParts, icon)
    }

    override fun submit(argument: FairyQuestOverlay?, matrices: PoseStack, collector: SubmitNodeCollector, light: Int, overlay: Int, hasFoil: Boolean, outlineColor: Int) {
        if (argument == null) return
        matrices.stack {
            matrices.translate(0F, 1F / 16F, 0F)
            matrices.scale(0.5F, 0.5F, 0.01F)
            matrices.translate(-0.5F, -0.5F, -0.5F)
            collector.submitBlockModel(matrices, RenderTypes.cutoutMovingBlock(), argument.portal, intArrayOf(), light, overlay, outlineColor)
        }

        val icon = argument.icon ?: return
        val layers = OverlayRenderState(matrices, collector, light, overlay, outlineColor)
        layers.addItem(icon, FRONT_ICON_TRANSFORMATION, BACK_ICON_TRANSFORMATION)
    }
}
