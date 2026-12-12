package miragefairy2024.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import dev.architectury.registry.client.rendering.RenderTypeRegistry
import miragefairy2024.BlockColorProvider
import miragefairy2024.ClientProxy
import miragefairy2024.ItemColorProvider
import miragefairy2024.MessageViewScreenDefinition
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.ModEvents
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.RenderingProxy
import miragefairy2024.RenderingProxyBlockEntity
import miragefairy2024.client.mod.recipeviewer.vanilla.MessageViewScreen
import miragefairy2024.client.mod.recipeviewer.vanilla.ViewContainerScreen
import miragefairy2024.client.util.ViewToast
import miragefairy2024.client.util.ellipsize
import miragefairy2024.client.util.stack
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.vanilla.ViewProviderMenu
import miragefairy2024.mod.recipeviewer.view.View
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry
import net.minecraft.client.Minecraft
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.color.block.BlockTintSource
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.BiomeColors
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.block.BlockAndTintGetter
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.resources.model.ModelResourceLocation
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.BlockPos
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.BlockAndTintGetter
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.FoliageColor
import net.minecraft.world.level.GrassColor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.state.BlockState
// MIGRATION2612_0 +++++ ADD END +++++ */

/* MIGRATION2612_0 +++++ ADD START +++++ //
fun registerBlockTintSources(register: (List<BlockTintSource>, Block) -> Unit) {
    ModEvents.onRegisterBlockColorProvider.fire {
        val (block, provider) = it()
        val tintSource: BlockTintSource = object : BlockTintSource {
            override fun color(state: BlockState) = ARGB.opaque(provider(state, null, null, 0))
            override fun colorInWorld(state: BlockState, level: BlockAndTintGetter, pos: BlockPos) = ARGB.opaque(provider(state, level, pos, 0))
        }
        register(listOf(tintSource), block)
    }
}

// MIGRATION2612_0 +++++ ADD END +++++ */
class ClientProxyImpl : ClientProxy<Screen> {
    override fun registerItemTooltipCallback(block: (stack: ItemStack, context: Item.TooltipContext, lines: MutableList<Component>) -> Unit) {
        ItemTooltipCallback.EVENT.register { stack, context, _, lines ->
            block(stack, context, lines)
        }
    }

    override fun getItemTooltip(itemStack: ItemStack): List<Component> = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack)

    override fun registerCutoutRenderLayer(block: () -> Block) {
        RenderTypeRegistry.register(RenderType.cutout(), block())
    }

    override fun registerTranslucentRenderLayer(block: () -> Block) {
        RenderTypeRegistry.register(RenderType.translucent(), block())
    }

    override fun getClientPlayer(): Player? = Minecraft.getInstance().player

    override fun getBlockColorProvider(block: Block): BlockColorProvider {
        return BlockColorProvider { blockState, level, blockPos, tintIndex ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            Minecraft.getInstance().blockColors.getColor(blockState, level as BlockAndTintGetter?, blockPos, tintIndex)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val source = Minecraft.getInstance().blockColors.getTintSource(blockState, tintIndex) ?: return@BlockColorProvider -1
            if (level == null || blockPos == null) source.color(blockState) else source.colorInWorld(blockState, level as BlockAndTintGetter, blockPos)
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun registerBlockColorProvider(block: () -> Block, provider: BlockColorProvider) {
        ColorProviderRegistry.BLOCK.register({ blockState, world, blockPos, tintIndex ->
            provider(blockState, world, blockPos, tintIndex)
        }, block())
    }

    // MIGRATION2612_0 ----- DELETE END ----- //
    override fun getGrassBlockColorProvider() = BlockColorProvider { _, level, blockPos, _ ->
        if (level == null || blockPos == null) GrassColor.getDefaultColor() else BiomeColors.getAverageGrassColor(level as BlockAndTintGetter, blockPos)
    }

    override fun getFoliageBlockColorProvider() = BlockColorProvider { _, level, blockPos, _ ->
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (level == null || blockPos == null) FoliageColor.getDefaultColor() else BiomeColors.getAverageFoliageColor(level as BlockAndTintGetter, blockPos)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (level == null || blockPos == null) FoliageColor.FOLIAGE_DEFAULT else BiomeColors.getAverageFoliageColor(level as BlockAndTintGetter, blockPos)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getItemColorProvider(item: Item): ItemColorProvider? {
        val provider = ColorProviderRegistry.ITEM.get(item) ?: return null
        return ItemColorProvider { itemStack, tintIndex ->
            provider.getColor(itemStack, tintIndex)
        }
    }

    override fun registerItemColorProvider(item: Item, provider: ItemColorProvider) {
        ColorProviderRegistry.ITEM.register({ itemStack, tintIndex ->
            provider(itemStack, tintIndex)
        }, item)
    }

    override fun <T> registerRenderingProxyBlockEntityRendererFactory(blockEntityType: BlockEntityType<T>) where T : BlockEntity, T : RenderingProxyBlockEntity {
        BlockEntityRenderers.register(blockEntityType, ::RenderingProxyBlockEntityRenderer)
    }

    override fun <M, T> registerViewScreen(menuType: MenuType<M>) where M : AbstractContainerMenu, M : ViewProviderMenu<T> {
        MenuScreens.register(menuType) { menu, playerInventory, title ->
            object : ViewContainerScreen<M>(menu, playerInventory, title) {
                private val state = menu.createScreenState()

                override fun createRootView(screenEventSource: ScreenEventSource) = menu.createRootView(title, playerInventoryTitle, screenEventSource, state)
            }
        }
    }

    override fun getCurrentScreen() = Minecraft.getInstance().screen

    override fun setCurrentScreen(screen: Screen?) {
        Minecraft.getInstance().setScreen(screen)
    }

    override fun <T> createMessageViewScreen(parent: Screen?, definition: MessageViewScreenDefinition<T>): Screen {
        return MessageViewScreen(parent, definition)
    }

    override fun addToast(rootView: View) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        Minecraft.getInstance().toasts.addToast(ViewToast(rootView))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Minecraft.getInstance().toastManager.addToast(ViewToast(rootView))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun ellipsizeText(text: FormattedText, maxWidth: Int, ellipsis: FormattedText): FormattedCharSequence = Minecraft.getInstance().font.ellipsize(text, maxWidth, ellipsis)
}

class RenderingProxyBlockEntityRenderer<T>(
    @Suppress("UNUSED_PARAMETER") ctx: BlockEntityRendererProvider.Context,
) : BlockEntityRenderer<T> where T : BlockEntity, T : RenderingProxyBlockEntity {
    override fun render(blockEntity: T, tickDelta: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int, overlay: Int) {
        val renderingProxy = object : RenderingProxy {
            override fun stack(block: () -> Unit) {
                matrices.stack {
                    block()
                }
            }

            override fun translate(x: Double, y: Double, z: Double) = matrices.translate(x, y, z)
            override fun scale(x: Float, y: Float, z: Float) = matrices.scale(x, y, z)
            override fun rotateX(rad: Float) = matrices.mulPose(Axis.XP.rotation(rad))
            override fun rotateY(rad: Float) = matrices.mulPose(Axis.YP.rotation(rad))
            override fun rotateZ(rad: Float) = matrices.mulPose(Axis.ZP.rotation(rad))

            override fun renderItemStack(itemStack: ItemStack) {
                Minecraft.getInstance().itemRenderer.renderStatic(itemStack, ItemDisplayContext.GROUND, light, overlay, matrices, vertexConsumers, blockEntity.level, 0)
            }

            override fun renderFixedItemStack(itemStack: ItemStack) {
                Minecraft.getInstance().itemRenderer.renderStatic(itemStack, ItemDisplayContext.FIXED, light, overlay, matrices, vertexConsumers, blockEntity.level, 0)
            }

            override fun renderCutoutBlock(identifier: Identifier, variant: String?, red: Float, green: Float, blue: Float, light: Int, overlay: Int) {
                val vertexConsumer = vertexConsumers.getBuffer(RenderType.cutout())
                val bakedModel = if (variant != null) {
                    Minecraft.getInstance().modelManager.getModel(ModelResourceLocation(identifier, variant))
                } else {
                    Minecraft.getInstance().modelManager.getModel(identifier)
                }
                Minecraft.getInstance().blockRenderer.modelRenderer.renderModel(matrices.last(), vertexConsumer, null, bakedModel, red, green, blue, light, overlay)
            }
        }
        blockEntity.render(renderingProxy, tickDelta, light, overlay)
    }
}
