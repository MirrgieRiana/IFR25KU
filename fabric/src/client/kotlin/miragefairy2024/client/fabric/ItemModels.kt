package miragefairy2024.client.fabric

fun registerItemModels() {
    ModelLoadingPlugin.register { context ->
        context.modifyItemModelBeforeBake().register { model, bakeContext ->
            if (!hasItemColorProvider(bakeContext.itemId()) || model !is CuboidItemModelWrapper.Unbaked) return@register model
            val baker: ModelBaker = bakeContext.bakingContext().blockModelBaker()
            val resolved: ResolvedModel = baker.getModel(model.model())
            val quads: QuadCollection = resolved.bakeTopGeometry(resolved.topTextureSlots, baker, BlockModelRotation.IDENTITY)
            val tints = getItemTints(quads, model.tints())
            if (tints === model.tints()) model else CuboidItemModelWrapper.Unbaked(model.model(), model.transformation(), tints)
        }
        context.modifyItemModelAfterBake().register { model, bakeContext ->
            val overlay = CuboidItemModelOverlay[bakeContext.itemId()] ?: return@register model
            val source = bakeContext.sourceModel() as? CuboidItemModelWrapper.Unbaked ?: return@register model
            val baker: ModelBaker = bakeContext.bakingContext().blockModelBaker()
            val resolved: ResolvedModel = baker.getModel(source.model())
            val properties: ModelRenderProperties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.topTextureSlots)
            overlay(model, properties, Transformation.compose(bakeContext.transformation(), source.transformation()))
        }
    }
}
