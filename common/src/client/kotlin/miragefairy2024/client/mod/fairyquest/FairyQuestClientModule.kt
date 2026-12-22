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
    RenderItemHandler.listeners += RenderItemHandler { stack, renderMode, leftHanded, matrices, vertexConsumers, light, overlay, model ->
        if (stack isNotIn FairyQuestCardCard.item()) return@RenderItemHandler
        matrices.stack {
            model.transforms.getTransform(renderMode).apply(leftHanded, matrices)

            // TODO モデルに
            matrices.stack {
                matrices.translate(0F, 1F / 16F, 0F)
                matrices.scale(0.5F, 0.5F, 0.01F)
                val resultModel = Minecraft.getInstance().modelManager.getModel(ModelResourceLocation(identifierOf("minecraft", "nether_portal"), "axis=x"))
                Minecraft.getInstance().itemRenderer.render(Items.DIRT.createItemStack(), ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }

            val icon = stack.getFairyQuestRecipe()?.icon() ?: return@RenderItemHandler
            val layers = OverlayRenderState(matrices, vertexConsumers, light, overlay)
            layers.addItem(icon, FRONT_ICON_TRANSFORMATION, BACK_ICON_TRANSFORMATION)
        }
    }
}
