package miragefairy2024.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import com.mojang.serialization.Codec
import miragefairy2024.BlockColorProvider
import miragefairy2024.ClientProxy
import miragefairy2024.ItemColorProvider
import miragefairy2024.MirageFairy2024
import miragefairy2024.MessageViewScreenDefinition
import miragefairy2024.RenderingProxy
import miragefairy2024.RenderingProxyBlockEntity
import miragefairy2024.client.mod.recipeviewer.vanilla.MessageViewScreen
import miragefairy2024.client.mod.recipeviewer.vanilla.ViewContainerScreen
import miragefairy2024.client.util.ViewToast
import miragefairy2024.client.util.ellipsize
import miragefairy2024.client.util.stack
import miragefairy2024.clientProxy
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.vanilla.ViewProviderMenu
import miragefairy2024.mod.recipeviewer.view.View
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.color.block.BlockTintSource
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.color.item.ItemTintSources
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.BiomeColors
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.Variant
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.FoliageColor
import net.minecraft.world.level.GrassColor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import java.util.function.Predicate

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
        ItemTooltipCallback.EVENT.register { stack, context, _, lines ->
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
            val source = Minecraft.getInstance().blockColors.getTintSource(blockState, tintIndex) ?: return@BlockColorProvider -1
            if (level == null || blockPos == null) source.color(blockState) else source.colorInWorld(blockState, level as BlockAndTintGetter, blockPos)
        }
    }

    override fun registerBlockColorProvider(block: () -> Block, provider: BlockColorProvider) {
        BlockColorRegistry.register(listOf(object : BlockTintSource {
            override fun color(blockState: BlockState) = ARGB.opaque(provider(blockState, null, null, 0))
            override fun colorInWorld(blockState: BlockState, world: BlockAndTintGetter, blockPos: BlockPos) = ARGB.opaque(provider(blockState, world, blockPos, 0))
        }), block())
    }

    override fun getGrassBlockColorProvider() = BlockColorProvider { _, level, blockPos, _ ->
        if (level == null || blockPos == null) GrassColor.getDefaultColor() else BiomeColors.getAverageGrassColor(level as BlockAndTintGetter, blockPos)
    }

    override fun getFoliageBlockColorProvider() = BlockColorProvider { _, level, blockPos, _ ->
        if (level == null || blockPos == null) FoliageColor.FOLIAGE_DEFAULT else BiomeColors.getAverageFoliageColor(level as BlockAndTintGetter, blockPos)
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
        Minecraft.getInstance().toastManager.addToast(ViewToast(rootView))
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
