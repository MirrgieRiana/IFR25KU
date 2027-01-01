package miragefairy2024.client.mod.fairyquest

import com.mojang.math.Axis
import miragefairy2024.ModContext
import miragefairy2024.client.util.registerItemOverlay
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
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
    registerItemOverlay({ it === FairyQuestCardCard.item() }) { itemStack, layers ->
        layers.addBlock(PORTAL_BLOCK_STATE, PORTAL_TRANSFORMATION)
        val icon = itemStack.getFairyQuestRecipe()?.icon() ?: return@registerItemOverlay
        layers.addItem(icon, FRONT_ICON_TRANSFORMATION, BACK_ICON_TRANSFORMATION)
    }
}
