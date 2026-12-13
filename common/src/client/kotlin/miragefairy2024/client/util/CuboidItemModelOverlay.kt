/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.util

import com.mojang.math.Transformation
import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.mod.FairyStatueItemModel
import miragefairy2024.client.mod.fairyquest.FairyQuestItemModel
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.model.BlockDisplayContext
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.client.resources.model.ResolvedModel
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.Optional
import java.util.function.Consumer

abstract class CuboidItemModelOverlay<T : Any>(
    private val baseModel: ItemModel,
    private val properties: ModelRenderProperties,
    private val transformation: Matrix4fc,
) : ItemModel, SpecialModelRenderer<T> {
    final override fun update(output: ItemStackRenderState, item: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        baseModel.update(output, item, resolver, displayContext, level, owner, seed)
        val overlay = extractOverlay(output, item, resolver) ?: return
        output.newLayer().apply {
            properties.applyToLayer(this, displayContext)
            setLocalTransform(transformation)
            setupSpecialModel(this@CuboidItemModelOverlay, overlay)
        }
    }

    // 描画用データは、ItemModelResolver を使える update からレイヤーへ直接渡すのだ～🌱
    final override fun extractArgument(stack: ItemStack): T? = null
    final override fun getExtents(output: Consumer<Vector3fc>) = Unit

    protected abstract fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): T?

    protected fun extractItemOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): ItemStackRenderState {
        val itemRenderState = TrackingItemStackRenderState()
        resolver.updateForTopItem(itemRenderState, stack, ItemDisplayContext.GUI, null, null, 0)
        if (itemRenderState.isAnimated) output.setAnimated()
        output.appendModelIdentityElement(itemRenderState.modelIdentity)
        return itemRenderState
    }

    protected fun extractBlockOverlay(output: ItemStackRenderState, blockState: BlockState): BlockModelRenderState {
        val blockModelRenderState = BlockModelRenderState()
        Minecraft.getInstance().blockModelResolver.update(blockModelRenderState, blockState, BLOCK_DISPLAY_CONTEXT)
        output.appendModelIdentityElement(blockState)
        return blockModelRenderState
    }

    companion object {
        private val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()
    }

    enum class Type(path: String, private val wrap: (ItemModel, ModelRenderProperties, Matrix4fc) -> ItemModel) {
        FAIRY_STATUE("fairy_statue_overlay", ::FairyStatueItemModel),
        FAIRY_QUEST_CARD("fairy_quest_card_overlay", ::FairyQuestItemModel),
        ;

        val identifier = MirageFairy2024.identifier(path)
        val codec: MapCodec<out ItemModel.Unbaked> = CuboidItemModelWrapper.Unbaked.MAP_CODEC.xmap({ Unbaked(it, this) }, { it.source })

        fun createModel(modelIdentifier: Identifier): ItemModel.Unbaked = Unbaked(CuboidItemModelWrapper.Unbaked(modelIdentifier, Optional.empty(), emptyList()), this)

        private class Unbaked(val source: CuboidItemModelWrapper.Unbaked, private val type: Type) : ItemModel.Unbaked {
            override fun type() = type.codec
            override fun resolveDependencies(resolver: ResolvableModel.Resolver) = source.resolveDependencies(resolver)

            override fun bake(context: ItemModel.BakingContext, transformation: Matrix4fc): ItemModel {
                val baker: ModelBaker = context.blockModelBaker()
                val resolved: ResolvedModel = baker.getModel(source.model())
                val properties: ModelRenderProperties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
                // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
                val overlayTransformation = Matrix4f(Transformation.compose(transformation, source.transformation())).translate(0.5F, 0.5F, 0.5F)
                return type.wrap(source.bake(context, transformation), properties, overlayTransformation)
            }
        }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
