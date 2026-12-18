package miragefairy2024.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import dev.architectury.event.events.client.ClientTooltipEvent
import dev.architectury.registry.client.rendering.ColorHandlerRegistry
import dev.architectury.registry.client.rendering.RenderTypeRegistry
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
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

class ClientProxyImpl : ClientProxy<Screen> {
    private val blockRenderLayers = mutableMapOf<Block, ChunkSectionLayer>()
    private val itemColorProviders = mutableMapOf<Identifier, ItemColorProvider>()
    private val cutoutModels = mutableMapOf<Identifier, ExtraModelKey<BlockStateModelPart>>()

    init {
        ItemTintSources.ID_MAPPER.put(MirageFairy2024.identifier("registered_item_tint"), RegisteredItemTint.MAP_CODEC)
        ModelLoadingPlugin.register { context ->
            context.modifyBlockModelAfterBake().register { model, bakeContext ->
                val block = bakeContext.state().block
                val layer = blockRenderLayers[block]
                // 葉はバニラの葉の描画設定に従うのだ～🌱
                if (layer == null || block is LeavesBlock) model else BlockRenderLayerModel(model, layer)
            }
            context.modifyItemModelBeforeBake().register { model, bakeContext ->
                if (bakeContext.itemId() !in itemColorProviders || model !is CuboidItemModelWrapper.Unbaked) return@register model

                val baker = bakeContext.bakingContext().blockModelBaker()
                val resolved = baker.getModel(model.model())
                val quads = resolved.bakeTopGeometry(resolved.topTextureSlots, baker, BlockModelRotation.IDENTITY)
                val tintCount = (quads.getAll().maxOfOrNull { it.materialInfo().tintIndex() } ?: -1) + 1
                val existingTints = model.tints()
                if (tintCount <= existingTints.size) return@register model

                val tints = existingTints + (existingTints.size until tintCount).map(::RegisteredItemTint)
                CuboidItemModelWrapper.Unbaked(model.model(), model.transformation(), tints)
            }
            cutoutModels.forEach { (identifier, key) ->
                val variant = Variant(identifier)
                context.addModel(key, object : UnbakedExtraModel<BlockStateModelPart> {
                    override fun resolveDependencies(resolver: ResolvableModel.Resolver) = variant.resolveDependencies(resolver)
                    override fun bake(baker: ModelBaker) = variant.bake(baker)
                })
            }
        }
    }

    override fun registerItemTooltipCallback(block: (stack: ItemStack, context: Item.TooltipContext, lines: MutableList<Component>) -> Unit) {
        ClientTooltipEvent.ITEM.register { stack, lines, context, _ ->
            block(stack, context, lines)
        }
    }

    override fun getItemTooltip(itemStack: ItemStack): List<Component> = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack)

    override fun registerCutoutRenderLayer(block: () -> Block) {
        blockRenderLayers[block()] = ChunkSectionLayer.CUTOUT
    }

    override fun registerTranslucentRenderLayer(block: () -> Block) {
        blockRenderLayers[block()] = ChunkSectionLayer.TRANSLUCENT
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

    override fun getItemColorProvider(item: Item) = itemColorProviders[BuiltInRegistries.ITEM.getKey(item)]

    override fun registerItemColorProvider(item: Item, provider: ItemColorProvider) {
        itemColorProviders[BuiltInRegistries.ITEM.getKey(item)] = provider
    }

    override fun registerCutoutModel(identifier: Identifier) {
        cutoutModels.computeIfAbsent(identifier) { ExtraModelKey.create { identifier.toString() } }
    }

    override fun <T> registerRenderingProxyBlockEntityRendererFactory(blockEntityType: BlockEntityType<T>) where T : BlockEntity, T : RenderingProxyBlockEntity {
        BlockEntityRenderers.register(blockEntityType) { context ->
            RenderingProxyBlockEntityRenderer<T>(context) { identifier ->
                checkNotNull(Minecraft.getInstance().modelManager.getModel(cutoutModels.getValue(identifier))) { identifier }
            }
        }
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

private class RegisteredItemTint(private val index: Int) : ItemTintSource {
    companion object {
        val MAP_CODEC = Codec.INT.fieldOf("index").xmap(::RegisteredItemTint, RegisteredItemTint::index)
    }

    override fun calculate(stack: ItemStack, level: ClientLevel?, entity: LivingEntity?) =
        clientProxy?.getItemColorProvider(stack.item)?.invoke(stack, index) ?: -1

    override fun type() = MAP_CODEC
}

private class BlockRenderLayerModel(model: BlockStateModel, private val layer: ChunkSectionLayer) : WrapperBlockStateModel(model) {
    override fun emitQuads(emitter: QuadEmitter, level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource, cullTest: Predicate<Direction?>) {
        emitter.pushTransform { quad ->
            quad.chunkLayer(layer)
            true
        }
        try {
            super.emitQuads(emitter, level, pos, state, random, cullTest)
        } finally {
            emitter.popTransform()
        }
    }

    override fun materialFlags() = applyLayer(super.materialFlags())

    override fun materialFlags(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource) =
        applyLayer(super.materialFlags(level, pos, state, random))

    override fun hasMaterialFlag(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource, flag: Int) =
        materialFlags(level, pos, state, random) and flag != 0

    private fun applyLayer(flags: Int): Int =
        if (layer == ChunkSectionLayer.TRANSLUCENT) flags or BakedQuad.FLAG_TRANSLUCENT else flags and BakedQuad.FLAG_TRANSLUCENT.inv()
}

private class RenderingProxyBlockEntityRenderState : BlockEntityRenderState() {
    val submissions = mutableListOf<(PoseStack, SubmitNodeCollector) -> Unit>()
}

private class RenderingProxyBlockEntityRenderer<T>(
    private val context: BlockEntityRendererProvider.Context,
    private val cutoutModel: (Identifier) -> BlockStateModelPart,
) : BlockEntityRenderer<T, RenderingProxyBlockEntityRenderState> where T : BlockEntity, T : RenderingProxyBlockEntity {
    override fun createRenderState() = RenderingProxyBlockEntityRenderState()

    override fun extractRenderState(blockEntity: T, state: RenderingProxyBlockEntityRenderState, tickDelta: Float, cameraPosition: Vec3, crumblingOverlay: ModelFeatureRenderer.CrumblingOverlay?) {
        super.extractRenderState(blockEntity, state, tickDelta, cameraPosition, crumblingOverlay)
        state.submissions.clear()

        val matrices = PoseStack()
        val light = state.lightCoords
        val overlay = OverlayTexture.NO_OVERLAY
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
                val item = ItemStackRenderState()
                context.itemModelResolver().updateForTopItem(item, itemStack, displayContext, blockEntity.level, null, 0)
                record { pose, collector -> item.submit(pose, collector, light, overlay, 0) }
            }

            override fun renderCutoutBlock(identifier: Identifier, light: Int, overlay: Int) {
                val parts = listOf(cutoutModel(identifier))
                record { pose, collector -> collector.submitBlockModel(pose, RenderTypes.cutoutMovingBlock(), parts, intArrayOf(), light, overlay, 0) }
            }

            private fun record(submit: (PoseStack, SubmitNodeCollector) -> Unit) {
                val transform = Matrix4f(matrices.last().pose())
                state.submissions += { pose, collector ->
                    pose.stack {
                        pose.mulPose(transform)
                        submit(pose, collector)
                    }
                }
            }
        }
        blockEntity.render(renderingProxy, tickDelta, light, overlay)
    }

    override fun submit(state: RenderingProxyBlockEntityRenderState, matrices: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
        state.submissions.forEach { it(matrices, collector) }
    }
}
