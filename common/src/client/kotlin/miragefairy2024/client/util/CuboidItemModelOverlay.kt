/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.util

import com.mojang.math.Transformation
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import org.joml.Vector3fc
import java.util.function.Consumer

abstract class CuboidItemModelOverlay<T : Any>(
    private val baseModel: ItemModel,
    source: CuboidItemModelWrapper.Unbaked,
    context: ModelModifier.AfterBakeItem.Context,
) : ItemModel, SpecialModelRenderer<T> {
    private val properties: ModelRenderProperties = context.bakingContext().blockModelBaker().let { baker ->
        val resolved = baker.getModel(source.model())
        ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
    }

    // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
    private val transform = Matrix4f(Transformation.compose(context.transformation(), source.transformation())).translate(0.5F, 0.5F, 0.5F)

    final override fun update(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        baseModel.update(output, stack, resolver, displayContext, level, owner, seed)
        val overlay = extractOverlay(output, stack, resolver) ?: return
        output.newLayer().apply {
            properties.applyToLayer(this, displayContext)
            setLocalTransform(transform)
            setupSpecialModel(this@CuboidItemModelOverlay, overlay)
        }
    }

    // 描画用データは、ItemModelResolver を使える update からレイヤーへ直接渡すのだ～🌱
    final override fun extractArgument(stack: ItemStack): T? = null
    final override fun getExtents(output: Consumer<Vector3fc>) = Unit

    protected abstract fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): T?
}
// MIGRATION2612_0 +++++ ADD END +++++ */
