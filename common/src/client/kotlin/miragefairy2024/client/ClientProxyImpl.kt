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
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.resources.model.BakedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
// MIGRATION2612_0 +++++ ADD END +++++ */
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
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
// MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
class ClientProxyImpl : ClientProxy<Screen> {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class ClientProxyImpl(private val getAdditionalBlockModel: (Identifier) -> BlockStateModelPart) : ClientProxy<Screen> {
// MIGRATION2612_0 +++++ ADD END +++++ */
    override fun registerItemTooltipCallback(block: (stack: ItemStack, context: Item.TooltipContext, lines: MutableList<Component>) -> Unit) {
        ClientTooltipEvent.ITEM.register { stack, lines, context, _ ->
            block(stack, context, lines)
        }
    }

    override fun getItemTooltip(itemStack: ItemStack): List<Component> = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack)

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun registerCutoutRenderLayer(block: () -> Block) {
        RenderTypeRegistry.register(RenderType.cutout(), block())
    }

    override fun registerTranslucentRenderLayer(block: () -> Block) {
        RenderTypeRegistry.register(RenderType.translucent(), block())
    }

    // MIGRATION2612_0 ----- DELETE END ----- //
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
        // MIGRATION2612_0 ----- DELETE START ----- //
        BlockEntityRenderers.register(blockEntityType, ::RenderingProxyBlockEntityRenderer)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        BlockEntityRenderers.register(blockEntityType) { context ->
            RenderingProxyBlockEntityRenderer<T>(context, getAdditionalBlockModel)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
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

// MIGRATION2612_0 ----- DELETE START ----- //
class RenderingProxyBlockEntityRenderer<T>(
    @Suppress("UNUSED_PARAMETER") ctx: BlockEntityRendererProvider.Context,
) : BlockEntityRenderer<T> where T : BlockEntity, T : RenderingProxyBlockEntity {
    override fun render(blockEntity: T, tickDelta: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int, overlay: Int) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private class RenderingProxyBlockEntityRenderState : BlockEntityRenderState() {
    val submissions = mutableListOf<(PoseStack, SubmitNodeCollector) -> Unit>()
}

private class RenderingProxyBlockEntityRenderer<T>(
    private val context: BlockEntityRendererProvider.Context,
    private val getAdditionalBlockModel: (Identifier) -> BlockStateModelPart,
) : BlockEntityRenderer<T, RenderingProxyBlockEntityRenderState> where T : BlockEntity, T : RenderingProxyBlockEntity {
    override fun createRenderState() = RenderingProxyBlockEntityRenderState()

    override fun extractRenderState(blockEntity: T, state: RenderingProxyBlockEntityRenderState, partialTicks: Float, cameraPosition: Vec3, breakProgress: ModelFeatureRenderer.CrumblingOverlay?) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress)
        state.submissions.clear()

        val matrices = PoseStack()
        val light = state.lightCoords
        val overlay = OverlayTexture.NO_OVERLAY
// MIGRATION2612_0 +++++ ADD END +++++ */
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

            override fun renderItemStack(itemStack: ItemStack) = renderItemStack(itemStack, ItemDisplayContext.GROUND)

            override fun renderFixedItemStack(itemStack: ItemStack) = renderItemStack(itemStack, ItemDisplayContext.FIXED)

            private fun renderItemStack(itemStack: ItemStack, displayContext: ItemDisplayContext) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                Minecraft.getInstance().itemRenderer.renderStatic(itemStack, displayContext, light, overlay, matrices, vertexConsumers, blockEntity.level, 0)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val itemStackRenderState = ItemStackRenderState()
                context.itemModelResolver().updateForTopItem(itemStackRenderState, itemStack, displayContext, blockEntity.level, null, 0)
                record { pose, collector ->
                    itemStackRenderState.submit(pose, collector, light, overlay, 0)
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }

            override fun renderCutoutBlock(identifier: Identifier, light: Int, overlay: Int) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                val vertexConsumer = vertexConsumers.getBuffer(RenderType.cutout())
                val bakedModel: BakedModel = Minecraft.getInstance().modelManager.getModel(identifier)
                Minecraft.getInstance().blockRenderer.modelRenderer.renderModel(matrices.last(), vertexConsumer, null, bakedModel, 1.0F, 1.0F, 1.0F, light, overlay)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val parts = listOf(getAdditionalBlockModel(identifier))
                record { pose, collector ->
                    collector.submitBlockModel(pose, RenderTypes.cutoutMovingBlock(), parts, intArrayOf(), light, overlay, 0)
                }
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
            /* MIGRATION2612_0 +++++ ADD START +++++ //

            private fun record(submit: (PoseStack, SubmitNodeCollector) -> Unit) {
                val transform = Matrix4f(matrices.last().pose())
                state.submissions += { pose, collector ->
                    pose.stack {
                        pose.mulPose(transform)
                        submit(pose, collector)
                    }
                }
            }
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        blockEntity.render(renderingProxy, tickDelta, light, overlay)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        blockEntity.render(renderingProxy, partialTicks, light, overlay)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    /* MIGRATION2612_0 +++++ ADD START +++++ //

    override fun submit(state: RenderingProxyBlockEntityRenderState, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, camera: CameraRenderState) {
        state.submissions.forEach {
            it(poseStack, submitNodeCollector)
        }
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
