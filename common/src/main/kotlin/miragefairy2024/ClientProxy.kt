package miragefairy2024

import miragefairy2024.mod.common.KeyMappingType
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.vanilla.ViewProviderMenu
import miragefairy2024.mod.recipeviewer.view.View
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.block.Block
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

var clientProxy: ClientProxy<*>? = null


interface ClientProxy<S : Any> {
    fun registerItemTooltipCallback(block: (stack: ItemStack, context: Item.TooltipContext, lines: MutableList<Component>) -> Unit)
    fun getItemTooltip(itemStack: ItemStack): List<Component>
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun registerCutoutRenderLayer(block: () -> Block)
    fun registerTranslucentRenderLayer(block: () -> Block)
    // MIGRATION2612_0 ----- DELETE END ----- //
    fun getClientPlayer(): Player?
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun getBlockColorProvider(block: Block): BlockColorProvider?
    fun registerBlockColorProvider(block: () -> Block, provider: BlockColorProvider)
    // MIGRATION2612_0 ----- DELETE END ----- //
    fun getGrassBlockColorProvider(): BlockColorProvider
    fun getFoliageBlockColorProvider(): BlockColorProvider
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun registerItemColorProvider(item: Item, provider: ItemColorProvider)
    // MIGRATION2612_0 ----- DELETE END ----- //
    fun <T> registerRenderingProxyBlockEntityRendererFactory(blockEntityType: BlockEntityType<T>) where T : BlockEntity, T : RenderingProxyBlockEntity
    fun <M, T> registerViewScreen(menuType: MenuType<M>) where M : AbstractContainerMenu, M : ViewProviderMenu<T>
    fun getCurrentScreen(): S?
    fun setCurrentScreen(screen: S?)
    fun <T> createMessageViewScreen(parent: S?, definition: MessageViewScreenDefinition<T>): S

    /**
     * 表示終了時に [miragefairy2024.mod.recipeviewer.view.ViewController.dispose] が呼ばれる保証はないのだ～🌱
     * トーストの寿命を超えて残る購読がある場合は、終了通知に依存せず購読を解除できる View を渡すのだ～🌱
     */
    fun addToast(rootView: View)

    fun ellipsizeText(text: FormattedText, maxWidth: Int, ellipsis: FormattedText): FormattedCharSequence
}

fun interface BlockColorProvider {
    operator fun invoke(blockState: BlockState, level: BlockGetter?, blockPos: BlockPos?, tintIndex: Int): Int
}

// MIGRATION2612_0 ----- DELETE START ----- //
fun interface ItemColorProvider {
    operator fun invoke(itemStack: ItemStack, tintIndex: Int): Int
}

// MIGRATION2612_0 ----- DELETE END ----- //
interface RenderingProxy {
    fun stack(block: () -> Unit)

    fun translate(x: Double, y: Double, z: Double)
    fun scale(x: Float, y: Float, z: Float)
    fun rotateX(rad: Float)
    fun rotateY(rad: Float)
    fun rotateZ(rad: Float)

    fun renderItemStack(itemStack: ItemStack)
    fun renderFixedItemStack(itemStack: ItemStack)
    fun renderCutoutBlock(identifier: Identifier, light: Int, overlay: Int)
}

interface RenderingProxyBlockEntity {
    fun render(renderingProxy: RenderingProxy, tickDelta: Float, light: Int, overlay: Int) = Unit
}

class MessageViewScreenDefinition<T>(val title: Component, val createScreenState: () -> T, val rootViewFactory: (ScreenEventSource, T) -> View) {

    /** false にすると、設定画面の背景になるのだ～🌱 */
    var transparentBackground = true

    var closeOnInventoryKey = true

    var additionalCloseKey: KeyMappingType? = null

    /** 実際には GUI 枠の中でも、クリックが消化されなければ閉じられるのだ～🌱 */
    var closeOnOutsideClick = true

}
