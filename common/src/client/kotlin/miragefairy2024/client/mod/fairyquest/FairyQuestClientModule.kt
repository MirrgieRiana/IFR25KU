package miragefairy2024.client.mod.fairyquest

import com.mojang.math.Axis
import miragefairy2024.ModContext
import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.client.util.stack
import miragefairy2024.mixin.client.api.RenderItemHandler
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
import miragefairy2024.util.isNotIn
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NetherPortalBlock
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f

private val PORTAL_BLOCK_STATE: BlockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X)
private val PORTAL_TRANSFORMATION: Matrix4f = Matrix4f().translation(0F, 1F / 16F, 0F).scale(0.5F, 0.5F, 0.01F).translate(-0.5F, -0.5F, -0.5F)
private val FRONT_ICON_TRANSFORMATION: Matrix4f = Matrix4f().translation(0F, 1F / 16F, 0.02F).scale(0.45F, 0.45F, 0.01F)
private val BACK_ICON_TRANSFORMATION: Matrix4f = Matrix4f().translation(0F, 1F / 16F, -0.02F).scale(0.45F, 0.45F, 0.01F).rotate(Axis.YP.rotation(Mth.TWO_PI * 0.5F))

context(_: ModContext)
fun initFairyQuestClientModule() {
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack isNotIn FairyQuestCardCard.item()) return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)
            val layers = OverlayRenderState(matrices, vertexConsumers, light, overlay)
            layers.addBlock(PORTAL_BLOCK_STATE, PORTAL_TRANSFORMATION)
            val icon = stack.getFairyQuestRecipe()?.icon() ?: return@RenderItemHandler
            layers.addItem(icon, FRONT_ICON_TRANSFORMATION, BACK_ICON_TRANSFORMATION)
        }
    }
}
