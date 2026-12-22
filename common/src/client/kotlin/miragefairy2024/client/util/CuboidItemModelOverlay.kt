package miragefairy2024.client.util

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.item.ItemModel
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.ModelRenderProperties
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.ItemOwner
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3fc
import java.util.function.Consumer

abstract class CuboidItemModelOverlay<T : Any>(
    private val baseModel: ItemModel,
    private val properties: ModelRenderProperties,
    transformation: Matrix4fc,
) : ItemModel, SpecialModelRenderer<T> {
    companion object {
        private val overlays = mutableMapOf<Identifier, (ItemModel, ModelRenderProperties, Matrix4fc) -> ItemModel>()

        fun register(identifier: Identifier, factory: (ItemModel, ModelRenderProperties, Matrix4fc) -> ItemModel) {
            overlays[identifier] = factory
        }

        operator fun get(identifier: Identifier) = overlays[identifier]
    }

    // ItemTransform が原点を立方体の隅に移すので、追加描画の原点を中心へ戻すのだ～🌱
    private val transform: Matrix4f = Matrix4f(transformation).translate(0.5F, 0.5F, 0.5F)

    final override fun update(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver, displayContext: ItemDisplayContext, level: ClientLevel?, owner: ItemOwner?, seed: Int) {
        baseModel.update(output, stack, resolver, displayContext, level, owner, seed)
        val overlay = extractOverlay(output, stack, resolver) ?: return
        output.newLayer().also {
            properties.applyToLayer(it, displayContext)
            it.setLocalTransform(transform)
            it.setupSpecialModel(this, overlay)
        }
    }

    // 描画用データは、ItemModelResolver を使える update からレイヤーへ直接渡すのだ～🌱
    final override fun extractArgument(stack: ItemStack): T? = null
    final override fun getExtents(output: Consumer<Vector3fc>) = Unit

    protected abstract fun extractOverlay(output: ItemStackRenderState, stack: ItemStack, resolver: ItemModelResolver): T?
}
