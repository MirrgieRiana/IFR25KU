package miragefairy2024.client.fabric

fun registerBlockRenderLayers() {
    ModelLoadingPlugin.register { context ->
        context.modifyBlockModelAfterBake().register { model, bakeContext ->
            val layer = getBlockRenderLayer(bakeContext.state().block)
            if (layer == null) model else BlockRenderLayerModel(model, layer)
        }
    }
}

private class BlockRenderLayerModel(model: BlockStateModel, private val layer: ChunkSectionLayer) : WrapperBlockStateModel(model) {
    private data class GeometryKey(val layer: ChunkSectionLayer, val delegateKey: Any)

    override fun createGeometryKey(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource): Any? {
        val delegateKey = super.createGeometryKey(level, pos, state, random) ?: return null
        return GeometryKey(layer, delegateKey)
    }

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

    override fun hasMaterialFlag(flag: Int) = materialFlags() and flag != 0

    override fun materialFlags(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource) = applyLayer(super.materialFlags(level, pos, state, random))

    override fun hasMaterialFlag(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource, flag: Int) = materialFlags(level, pos, state, random) and flag != 0

    private fun applyLayer(flags: Int) = if (layer == ChunkSectionLayer.TRANSLUCENT) flags or BakedQuad.FLAG_TRANSLUCENT else flags and BakedQuad.FLAG_TRANSLUCENT.inv()
}
