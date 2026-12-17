package miragefairy2024.util

import miragefairy2024.BlockColorProvider
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.BlockRenderLayer
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ItemColorProvider
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.RenderingProxy
import miragefairy2024.RenderingProxyBlockEntity
import miragefairy2024.clientProxy
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.platformProxy
// MIGRATION2612_0 +++++ ADD END +++++ */
import mirrg.kotlin.helium.castOrThrow
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

context(_: ModContext)
fun (() -> Block).registerCutoutRenderLayer() = ModEvents.onClientInit {
    // MIGRATION2612_0 ----- DELETE START ----- //
    clientProxy!!.registerCutoutRenderLayer(this)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    platformProxy!!.registerBlockRenderLayer(this(), BlockRenderLayer.CUTOUT)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun (() -> Block).registerTranslucentRenderLayer() = ModEvents.onClientInit {
    // MIGRATION2612_0 ----- DELETE START ----- //
    clientProxy!!.registerTranslucentRenderLayer(this)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    platformProxy!!.registerBlockRenderLayer(this(), BlockRenderLayer.TRANSLUCENT)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
// MIGRATION2612_0 ----- DELETE START ----- //
fun (() -> Block).registerColorProvider(provider: BlockColorProvider) = ModEvents.onClientInit {
    clientProxy!!.registerBlockColorProvider(this, provider)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun (() -> Block).registerColorProvider(provider: BlockColorProvider) = ModEvents.onRegisterBlockColorProvider {
    Pair(this(), provider)
// MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun (() -> Block).registerGrassColorProvider() = this.registerColorProvider { blockState, level, blockPos, tintIndex ->
    clientProxy!!.getGrassBlockColorProvider().invoke(blockState, level, blockPos, tintIndex)
}

context(_: ModContext)
fun (() -> Block).registerFoliageColorProvider() = this.registerColorProvider { blockState, level, blockPos, tintIndex ->
    clientProxy!!.getFoliageBlockColorProvider().invoke(blockState, level, blockPos, tintIndex)
}

context(_: ModContext)
fun (() -> Item).registerColorProvider(provider: ItemColorProvider) = ModEvents.onClientInit {
    clientProxy!!.registerItemColorProvider(this(), provider)
}

context(_: ModContext)
fun (() -> BlockItem).registerRedirectColorProvider() = this.registerColorProvider { itemStack, tintIndex ->
    val block = itemStack.item.castOrThrow<BlockItem>().block
    clientProxy!!.getBlockColorProvider(block)!!.invoke(block.defaultBlockState(), null, null, tintIndex)
}


fun RenderingProxy.renderItemStack(itemStack: ItemStack, dotX: Double, dotY: Double, dotZ: Double, scale: Float = 1.0F, rotate: Float = 0.0F) {
    this.stack {
        this.translate(dotX / 16.0, dotY / 16.0, dotZ / 16.0)
        this.scale(scale, scale, scale)
        this.rotateY(rotate)
        this.renderItemStack(itemStack)
    }
}

context(_: ModContext)
fun <T> (() -> BlockEntityType<T>).registerRenderingProxyBlockEntityRendererFactory() where T : BlockEntity, T : RenderingProxyBlockEntity = ModEvents.onClientInit {
    clientProxy!!.registerRenderingProxyBlockEntityRendererFactory(this())
}
