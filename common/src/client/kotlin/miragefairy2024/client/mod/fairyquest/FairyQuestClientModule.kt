package miragefairy2024.client.mod.fairyquest

import com.mojang.math.Axis
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.CuboidItemModelOverlay
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.client.util.stack
import miragefairy2024.mixin.client.api.RenderItemHandler
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.createItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.isNotIn
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.model.ModelResourceLocation
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Direction
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.Mth
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemDisplayContext
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.Items
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NetherPortalBlock
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f
import org.joml.Matrix4fc
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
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
                val resultModel = Minecraft.getInstance().modelManager.getModel(ModelResourceLocation(ResourceLocation("minecraft", "nether_portal"), "axis=x"))
                Minecraft.getInstance().itemRenderer.render(Items.DIRT.createItemStack(), ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }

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
            }

        }
    }
}
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //

private val PORTAL_BLOCK_STATE: BlockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X)
private val PORTAL_TRANSFORMATION: Matrix4fc = Matrix4f().translation(0F, 1F / 16F, 0F).scale(0.5F, 0.5F, 0.01F).translate(-0.5F, -0.5F, -0.5F)
private val FRONT_ICON_TRANSFORMATION: Matrix4fc = Matrix4f().translation(0F, 1F / 16F, 0.02F).scale(0.45F, 0.45F, 0.01F)
private val BACK_ICON_TRANSFORMATION: Matrix4fc = Matrix4f().translation(0F, 1F / 16F, -0.02F).scale(0.45F, 0.45F, 0.01F).rotate(Axis.YP.rotation(Mth.TWO_PI * 0.5F))

fun addFairyQuestOverlay(stack: ItemStack, layers: CuboidItemModelOverlay.Layers) {
    if (stack isNotIn FairyQuestCardCard.item()) return
    layers.addBlock(PORTAL_BLOCK_STATE, PORTAL_TRANSFORMATION, true)
    val icon = stack.getFairyQuestRecipe()?.icon() ?: return
    layers.addItem(icon, FRONT_ICON_TRANSFORMATION, BACK_ICON_TRANSFORMATION)
}
// MIGRATION2612_0 +++++ ADD END +++++ */
