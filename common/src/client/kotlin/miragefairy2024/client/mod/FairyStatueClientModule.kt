package miragefairy2024.client.mod

import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f

private val FAIRY_TRANSFORMATION: Matrix4f = Matrix4f().scaling(0.5F)

fun addFairyStatueOverlay(itemStack: ItemStack, layers: OverlayRenderState) {
    val fairyItemStack = itemStack.getFairyMotif()?.createFairyItemStack() ?: return
    layers.addItem(fairyItemStack, FAIRY_TRANSFORMATION)
}
