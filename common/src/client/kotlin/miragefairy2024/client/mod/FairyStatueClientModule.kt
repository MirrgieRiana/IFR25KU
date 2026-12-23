package miragefairy2024.client.mod

import miragefairy2024.ModContext
import miragefairy2024.client.util.registerItemOverlay
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
import org.joml.Matrix4f

private val FAIRY_TRANSFORMATION: Matrix4f = Matrix4f().scaling(0.5F)

context(_: ModContext)
fun initFairyStatueClientModule() {
    registerItemOverlay({ it is FairyStatueBlockItem }) { itemStack, layers ->
        val fairyItemStack = itemStack.getFairyMotif()?.createFairyItemStack() ?: return@registerItemOverlay
        layers.addItem(fairyItemStack, FAIRY_TRANSFORMATION)
    }
}
