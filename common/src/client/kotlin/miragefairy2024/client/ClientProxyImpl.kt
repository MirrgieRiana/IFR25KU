package miragefairy2024.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import dev.architectury.event.events.client.ClientTooltipEvent
import dev.architectury.registry.client.rendering.ColorHandlerRegistry
// MIGRATION2612_0 ----- DELETE START ----- //
import dev.architectury.registry.client.rendering.RenderTypeRegistry
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.BlockColorProvider
import miragefairy2024.ClientProxy
import miragefairy2024.ItemColorProvider
import miragefairy2024.MessageViewScreenDefinition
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
import net.minecraft.client.Minecraft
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
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.resources.model.ModelResourceLocation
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
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.BlockAndTintGetter
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.FoliageColor
import net.minecraft.world.level.GrassColor
import net.minecraft.world.level.block.Block
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.block.LeavesBlock
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

/* MIGRATION2612_0 +++++ ADD START +++++ //
private val blockRenderLayers = mutableMapOf<Block, ChunkSectionLayer>()

fun getBlockRenderLayer(block: Block): ChunkSectionLayer? {
    // 葉はバニラの葉の描画設定に従うのだ～🌱
    if (block is LeavesBlock) return null
    return blockRenderLayers[block]
}

// MIGRATION2612_0 +++++ ADD END +++++ */
class ClientProxyImpl : ClientProxy<Screen> {
    override fun registerItemTooltipCallback(block: (stack: ItemStack, context: Item.TooltipContext, lines: MutableList<Component>) -> Unit) {
        ClientTooltipEvent.ITEM.register { stack, lines, context, _ ->
            block(stack, context, lines)
        }
    }

    override fun getItemTooltip(itemStack: ItemStack): List<Component> = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack)

    override fun registerCutoutRenderLayer(block: () -> Block) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        RenderTypeRegistry.register(RenderType.cutout(), block())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        blockRenderLayers[block()] = ChunkSectionLayer.CUTOUT
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun registerTranslucentRenderLayer(block: () -> Block) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        RenderTypeRegistry.register(RenderType.translucent(), block())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        blockRenderLayers[block()] = ChunkSectionLayer.TRANSLUCENT
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getClientPlayer(): Player? = Minecraft.getInstance().player

    override fun getBlockColorProvider(block: Block): BlockColorProvider {
        return BlockColorProvider { blockState, level, blockPos, tintIndex ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            Minecraft.getInstance().blockColors.getColor(blockState, level as BlockAndTintGetter?, blockPos, tintIndex)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val source = Minecraft.getInstance().blockColors.getTintSource(blockState, tintIndex) ?: return@BlockColorProvider -1
            if (level == null || blockPos == null) {
                source.color(blockState)
            } else {
                source.colorInWorld(blockState, level as BlockAndTintGetter, blockPos)
            }
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun registerBlockColorProvider(block: () -> Block, provider: BlockColorProvider) {
        ColorHandlerRegistry.registerBlockColors({ blockState, world, blockPos, tintIndex ->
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

    override fun registerItemColorProvider(item: Item, provider: ItemColorProvider) {
        ColorHandlerRegistry.registerItemColors({ itemStack, tintIndex ->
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

            override fun renderCutoutBlock(identifier: Identifier, variant: String?, light: Int, overlay: Int) {
                val vertexConsumer = vertexConsumers.getBuffer(RenderType.cutout())
                val bakedModel = if (variant != null) {
                    Minecraft.getInstance().modelManager.getModel(ModelResourceLocation(identifier, variant))
                } else {
                    Minecraft.getInstance().modelManager.getModel(identifier)
                }
                Minecraft.getInstance().blockRenderer.modelRenderer.renderModel(matrices.last(), vertexConsumer, null, bakedModel, 1.0F, 1.0F, 1.0F, light, overlay)
            }
        }
        blockEntity.render(renderingProxy, tickDelta, light, overlay)
    }
}
