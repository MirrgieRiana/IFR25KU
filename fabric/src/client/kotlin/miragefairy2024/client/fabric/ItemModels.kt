package miragefairy2024.client.fabric
/* MIGRATION2612_0 +++++ ADD START +++++ //

import miragefairy2024.client.util.getItemTints
import miragefairy2024.client.util.itemColorProviders
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvedModel
import net.minecraft.client.resources.model.geometry.QuadCollection
import net.minecraft.core.registries.BuiltInRegistries

fun registerItemModels() {
    ModelLoadingPlugin.register { context ->
        context.modifyItemModelBeforeBake().register { model, bakeContext ->
            val item = BuiltInRegistries.ITEM.getOptional(bakeContext.itemId()).orElse(null) ?: return@register model
            if (item !in itemColorProviders || model !is CuboidItemModelWrapper.Unbaked) return@register model
            val baker: ModelBaker = bakeContext.bakingContext().blockModelBaker()
            val resolvedModel: ResolvedModel = baker.getModel(model.model())
            val quads: QuadCollection = resolvedModel.bakeTopGeometry(resolvedModel.topTextureSlots, baker, BlockModelRotation.IDENTITY)
            val tints = getItemTints(quads, model.tints())
            if (tints === model.tints()) model else CuboidItemModelWrapper.Unbaked(model.model(), model.transformation(), tints)
        }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
