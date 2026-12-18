package miragefairy2024.client.neoforge

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.getBlockRenderLayer
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent
import net.neoforged.neoforge.client.model.DelegateBlockStateModel

fun registerBlockRenderLayers(modEventBus: IEventBus) {
    modEventBus.addListener(ModelEvent.ModifyBakingResult::class.java) { event ->
        event.bakingResult.blockStateModels().replaceAll { blockState, model ->
            val layer = getBlockRenderLayer(blockState.block)
            if (layer == null) model else BlockRenderLayerModel(model, layer)
        }
    }
}

private class BlockRenderLayerModel(model: BlockStateModel, private val layer: ChunkSectionLayer) : DelegateBlockStateModel(model) {
    private data class GeometryKey(val layer: ChunkSectionLayer, val delegateKey: Any)

    override fun createGeometryKey(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource): Any? {
        val delegateKey = delegate.createGeometryKey(level, pos, state, random) ?: return null
        return GeometryKey(layer, delegateKey)
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun collectParts(random: RandomSource, parts: MutableList<BlockStateModelPart>) {
        val firstPartIndex = parts.size
        super.collectParts(random, parts)
        parts.subList(firstPartIndex, parts.size).replaceAll { part -> BlockRenderLayerModelPart(part, layer) }
    }

    override fun collectParts(level: BlockAndTintGetter, pos: BlockPos, state: BlockState, random: RandomSource, parts: MutableList<BlockStateModelPart>) {
        val firstPartIndex = parts.size
        super.collectParts(level, pos, state, random, parts)
        parts.subList(firstPartIndex, parts.size).replaceAll { part -> BlockRenderLayerModelPart(part, layer) }
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun materialFlags() = applyLayer(super.materialFlags(), layer)

    override fun materialFlags(level: BlockAndTintGetter, pos: BlockPos, state: BlockState) = applyLayer(super.materialFlags(level, pos, state), layer)
}

private class BlockRenderLayerModelPart(private val part: BlockStateModelPart, private val layer: ChunkSectionLayer) : BlockStateModelPart by part {
    override fun getQuads(direction: Direction?): List<BakedQuad> {
        val quads: List<BakedQuad> = part.getQuads(direction)
        if (quads.all { it.materialInfo().layer() == layer }) return quads
        return quads.map { quad ->
            val material: BakedQuad.MaterialInfo = quad.materialInfo()
            if (material.layer() == layer) {
                quad
            } else {
                BakedQuad(
                    quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                    quad.direction(),
                    BakedQuad.MaterialInfo(material.sprite(), layer, material.itemRenderType(), material.tintIndex(), material.shade(), material.lightEmission(), material.ambientOcclusion()),
                    quad.bakedNormals(),
                    quad.bakedColors(),
                )
            }
        }
    }

    override fun materialFlags() = applyLayer(part.materialFlags(), layer)
}

private fun applyLayer(flags: Int, layer: ChunkSectionLayer) = if (layer == ChunkSectionLayer.TRANSLUCENT) flags or BakedQuad.FLAG_TRANSLUCENT else flags and BakedQuad.FLAG_TRANSLUCENT.inv()
// MIGRATION2612_0 +++++ ADD END +++++ */
