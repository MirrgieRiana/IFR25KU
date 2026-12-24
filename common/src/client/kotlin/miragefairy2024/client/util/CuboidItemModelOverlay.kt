/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.util

import com.mojang.math.Transformation
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.mod.addFairyStatueOverlay
import miragefairy2024.client.mod.fairyquest.addFairyQuestOverlay
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.client.resources.model.ResolvedModel
import net.minecraft.resources.Identifier
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import org.joml.Matrix4fc
import java.util.Optional

class CuboidItemModelOverlay private constructor(
    private val baseModel: ItemModel,
    private val properties: ModelRenderProperties,
    private val transformation: Matrix4fc,
    private val overlay: Overlay,
) : ItemModel {
    override fun update(output: ItemStackRenderState, item: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        baseModel.update(output, item, resolver, displayContext, level, owner, seed)
        val layers = OverlayRenderState(output, resolver)
        overlay.addLayers(item, layers)
        layers.setupLayer(this) {
            properties.applyToLayer(it, displayContext)
            it.setLocalTransform(transformation)
        }
    }

    enum class Overlay(private val id: String, val addLayers: (ItemStack, OverlayRenderState) -> Unit) : StringRepresentable {
        FAIRY_STATUE("fairy_statue", ::addFairyStatueOverlay),
        FAIRY_QUEST_CARD("fairy_quest_card", ::addFairyQuestOverlay),
        ;

        override fun getSerializedName() = id
    }

    private class Unbaked(val source: CuboidItemModelWrapper.Unbaked, val overlay: Overlay) : ItemModel.Unbaked {
        override fun type() = CODEC
        override fun resolveDependencies(resolver: ResolvableModel.Resolver) = source.resolveDependencies(resolver)

        override fun bake(context: ItemModel.BakingContext, transformation: Matrix4fc): ItemModel {
            val baker: ModelBaker = context.blockModelBaker()
            val resolved: ResolvedModel = baker.getModel(source.model())
            val properties: ModelRenderProperties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
            // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
            val overlayTransformation: Matrix4fc = Matrix4f(Transformation.compose(transformation, source.transformation())).translate(0.5F, 0.5F, 0.5F)
            return CuboidItemModelOverlay(source.bake(context, transformation), properties, overlayTransformation, overlay)
        }
    }

    companion object {
        val IDENTIFIER = MirageFairy2024.identifier("cuboid_item_model_overlay")
        val CODEC: MapCodec<out ItemModel.Unbaked> = RecordCodecBuilder.mapCodec<Unbaked> { instance ->
            instance.group(
                CuboidItemModelWrapper.Unbaked.MAP_CODEC.forGetter { it.source },
                StringRepresentable.fromEnum { Overlay.entries.toTypedArray() }.fieldOf("overlay").forGetter { it.overlay },
            ).apply(instance, ::Unbaked)
        }

        fun createModel(modelIdentifier: Identifier, overlay: Overlay): ItemModel.Unbaked = Unbaked(CuboidItemModelWrapper.Unbaked(modelIdentifier, Optional.empty(), emptyList()), overlay)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
