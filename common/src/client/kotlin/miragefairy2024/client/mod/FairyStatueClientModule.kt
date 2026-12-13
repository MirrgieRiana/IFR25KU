package miragefairy2024.client.mod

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
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemDisplayContext
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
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

            matrices.stack {
                matrices.scale(0.5F, 0.5F, 0.5F)
                val resultModel = Minecraft.getInstance().itemRenderer.getModel(itemStack, null, null, 0)
                Minecraft.getInstance().itemRenderer.render(itemStack, ItemDisplayContext.GUI, false, matrices, vertexConsumers, light, overlay, resultModel)
            }
        }
    }
}
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //

private val FAIRY_TRANSFORMATION: Matrix4fc = Matrix4f().scaling(0.5F)

fun addFairyStatueOverlay(stack: ItemStack, layers: CuboidItemModelOverlay.Layers) {
    if (stack.item !is FairyStatueBlockItem) return
    val fairy = stack.getFairyMotif()?.createFairyItemStack() ?: return
    layers.addItem(fairy, FAIRY_TRANSFORMATION)
}
// MIGRATION2612_0 +++++ ADD END +++++ */
