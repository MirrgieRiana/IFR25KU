package miragefairy2024.client.mod

// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.ModContext
import miragefairy2024.client.util.registerItemOverlay
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.util.OverlayRenderState
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairy.createFairyItemStack
import miragefairy2024.mod.fairy.getFairyMotif
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.joml.Matrix4f

private val FAIRY_TRANSFORMATION: Matrix4f = Matrix4f().scaling(0.5F)

// MIGRATION2612_0 ----- DELETE START ----- //
context(_: ModContext)
fun initFairyStatueClientModule() {
    registerItemOverlay({ it is FairyStatueBlockItem }) { itemStack, layers ->
        val fairyItemStack = itemStack.getFairyMotif()?.createFairyItemStack() ?: return@registerItemOverlay
        layers.addItem(fairyItemStack, FAIRY_TRANSFORMATION)
    }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun addFairyStatueOverlay(itemStack: ItemStack, layers: OverlayRenderState) {
    if (itemStack.item !is FairyStatueBlockItem) return
    val fairyItemStack = itemStack.getFairyMotif()?.createFairyItemStack() ?: return
    layers.addItem(fairyItemStack, FAIRY_TRANSFORMATION)
// MIGRATION2612_0 +++++ ADD END +++++ */
}
