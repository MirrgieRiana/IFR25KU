package miragefairy2024.client.mod

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.ColorTargetState
import com.mojang.blaze3d.pipeline.RenderPipeline
import miragefairy2024.MirageFairy2024
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModContext
import miragefairy2024.client.clientPlatform
import miragefairy2024.client.mod.fairy.soulStreamKeyMappingCard
import miragefairy2024.client.mod.fairy.toggleCollectionEnabledKeyMappingCard
import miragefairy2024.mod.common.CommonRenderingEvents
import miragefairy2024.mod.common.KeyMappingType
import miragefairy2024.mod.common.RenderBlockPosesOutlineContext
import miragefairy2024.util.isValid
import mirrg.kotlin.helium.max
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.renderer.LightTexture

import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.util.ARGB
import java.util.Optional
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.BlockPos
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.LightCoordsUtil
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import java.util.OptionalDouble
// MIGRATION2612_0 ----- DELETE END ----- //
import kotlin.math.roundToInt
import kotlin.math.sin

private val LINES_NO_DEPTH by lazy {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val pipeline: RenderPipeline = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
        .withLocation(MirageFairy2024.identifier("pipeline/lines_no_depth"))
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(Optional.empty())
        .withCull(false)
        .build()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    RenderType.create(
        "miragefairy2024:lines_no_depth",
    // MIGRATION2612_0 ----- DELETE START ----- //
        DefaultVertexFormat.POSITION_COLOR_NORMAL,
        VertexFormat.Mode.LINES,
        1536,
        RenderType.CompositeState.builder()
            .setShaderState(RenderType.RENDERTYPE_LINES_SHADER)
            .setLineState(RenderStateShard.LineStateShard(OptionalDouble.empty()))
            .setLayeringState(RenderType.VIEW_OFFSET_Z_LAYERING)
            .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
            .setOutputState(RenderType.MAIN_TARGET)
            .setDepthTestState(RenderType.NO_DEPTH_TEST)
            .setWriteMaskState(RenderType.COLOR_WRITE)
            .setCullState(RenderType.NO_CULL)
            .createCompositeState(false),
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
        RenderSetup.builder(pipeline)
            .bufferSize(1536)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup(),
    // MIGRATION2612_0 +++++ ADD END +++++ */
    )
}

private class Outline(val blockPoses: Set<BlockPos>, val red: Int, val green: Int, val blue: Int, val alpha: Int)

context(_: ModContext)
fun initCommonClientModule() {
    clientPlatform.registerOutlineRenderer(extract = extract@{
        val minecraft: Minecraft = Minecraft.getInstance()
        val level = minecraft.level ?: return@extract null
        val player = minecraft.player ?: return@extract null
        if (!player.isValid) return@extract null

        val context: RenderBlockPosesOutlineContext = object : RenderBlockPosesOutlineContext {
            override val level get() = level
            override val player get() = player
            override val hitResult get() = minecraft.hitResult
        }
        CommonRenderingEvents.onRenderBlockPosesOutline.getAllImmediately().mapNotNull { listener ->
            val blockPosesOutline = listener.getBlockPoses(context) ?: return@mapNotNull null
            if (blockPosesOutline.blockPoses.isEmpty()) return@mapNotNull null

            // MIGRATION2612_0 ----- DELETE START ----- //
            val packedLight = LevelRenderer.getLightColor(level, blockPosesOutline.baseBlockPos)
            val skyLightLevel = LightTexture.sky(packedLight)
            val blockLightLevel = LightTexture.block(packedLight)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val packedLight = LevelRenderer.getLightCoords(level, blockPosesOutline.baseBlockPos)
            val skyLightLevel = LightCoordsUtil.sky(packedLight)
            val blockLightLevel = LightCoordsUtil.block(packedLight)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            val skyFactor = 0.15 + 0.85 * (skyLightLevel.toDouble() / 15.0)
            val blockFactor = 0.15 + 0.85 * (blockLightLevel.toDouble() / 15.0)
            val lightFactor = skyFactor max blockFactor
            val red = (((blockPosesOutline.rgb shr 16) and 0xFF) * lightFactor).roundToInt().coerceIn(0, 255)
            val green = (((blockPosesOutline.rgb shr 8) and 0xFF) * lightFactor).roundToInt().coerceIn(0, 255)
            val blue = ((blockPosesOutline.rgb and 0xFF) * lightFactor).roundToInt().coerceIn(0, 255)
            val theta = (System.nanoTime() % 2_000_000_000L).toDouble() / 1_000_000_000.0 * 2.0 * Math.PI
            val alpha = (255.0 * (0.5 + 0.25 * sin(theta))).roundToInt()
            Outline(blockPosesOutline.blockPoses.toSet(), red, green, blue, alpha)
        }
    }, draw = draw@{ outlines, poseStack, cameraPosition, bufferSource ->
        if (outlines.isEmpty()) return@draw
        val vertexConsumer = bufferSource.getBuffer(LINES_NO_DEPTH)
        val pose = poseStack.last().pose()
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val lineWidth = Minecraft.getInstance().window.appropriateLineWidth
        // MIGRATION2612_0 +++++ ADD END +++++ */
        outlines.forEach { outline ->
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            val color = ARGB.color(outline.alpha, outline.red, outline.green, outline.blue)
            // MIGRATION2612_0 +++++ ADD END +++++ */
            collectEdges(outline.blockPoses) { x0, y0, z0, x1, y1, z1 ->
                // ワールド座標のままFloatにすると、原点から遠い場所では刻みが粗くなって線が震えてしまうから、Doubleでカメラからの相対位置にしてからFloatにするのだ～🌱
                val relativeX0 = (x0 - cameraPosition.x).toFloat()
                val relativeY0 = (y0 - cameraPosition.y).toFloat()
                val relativeZ0 = (z0 - cameraPosition.z).toFloat()
                val relativeX1 = (x1 - cameraPosition.x).toFloat()
                val relativeY1 = (y1 - cameraPosition.y).toFloat()
                val relativeZ1 = (z1 - cameraPosition.z).toFloat()
                vertexConsumer
                    .addVertex(pose, relativeX0, relativeY0, relativeZ0)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    .setColor(outline.red, outline.green, outline.blue, outline.alpha)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    .setColor(color)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    .setNormal(relativeX1 - relativeX0, relativeY1 - relativeY0, relativeZ1 - relativeZ0)
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    .setLineWidth(lineWidth)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                vertexConsumer
                    .addVertex(pose, relativeX1, relativeY1, relativeZ1)
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    .setColor(outline.red, outline.green, outline.blue, outline.alpha)
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    .setColor(color)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    .setNormal(relativeX1 - relativeX0, relativeY1 - relativeY0, relativeZ1 - relativeZ0)
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    .setLineWidth(lineWidth)
                    // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
        bufferSource.endBatch(LINES_NO_DEPTH)
    })
}

fun getKeyMapping(keyMappingType: KeyMappingType): KeyMapping {
    return when (keyMappingType) {
        KeyMappingType.PLACE_ITEM -> placeItemKeyMappingCard.keyMapping
        KeyMappingType.OPEN_TOOLTIP_VIEWER -> tooltipViewerKeyMappingCard.keyMapping
        KeyMappingType.OPEN_SOUL_STREAM -> soulStreamKeyMappingCard.keyMapping
        KeyMappingType.TOGGLE_COLLECTION_ENABLED -> toggleCollectionEnabledKeyMappingCard.keyMapping
    }
}

/**
 * @param addEdge 必ず長さが1
 */
private fun collectEdges(existingBlockPosSet: Set<BlockPos>, addEdge: (Int, Int, Int, Int, Int, Int) -> Unit) {

    // 採掘範囲と、辺を共有する負の位置のブロック座標も含めたリスト
    // 辺のチェックを正の方向の3辺しかしないため、残り9辺をこれでカバーする
    val checkingBlockPosSet = mutableSetOf<BlockPos>()
    existingBlockPosSet.forEach { blockPos ->
        checkingBlockPosSet.add(blockPos)
        checkingBlockPosSet.add(blockPos.offset(0, 0, -1)) // 2辺を共有する
        checkingBlockPosSet.add(blockPos.offset(0, -1, 0)) // 2辺を共有する
        checkingBlockPosSet.add(blockPos.offset(0, -1, -1)) // 1辺を共有する
        checkingBlockPosSet.add(blockPos.offset(-1, 0, 0)) // 2辺を共有する
        checkingBlockPosSet.add(blockPos.offset(-1, 0, -1)) // 1辺を共有する
        checkingBlockPosSet.add(blockPos.offset(-1, -1, 0)) // 1辺を共有する
    }

    // すべてのチェック対象ブロック座標について、12辺のうち正の方向の3辺をチェック
    checkingBlockPosSet.forEach { blockPos ->
        run {
            val e1 = blockPos.offset(0, 0, 0) in existingBlockPosSet
            val e2 = blockPos.offset(0, 0, 1) in existingBlockPosSet
            val e3 = blockPos.offset(0, 1, 0) in existingBlockPosSet
            val e4 = blockPos.offset(0, 1, 1) in existingBlockPosSet
            if (!(e1 == e2 && e3 == e4 || e1 == e3 && e2 == e4)) { // 平坦な辺を除外
                addEdge(
                    blockPos.x + 0, blockPos.y + 1, blockPos.z + 1,
                    blockPos.x + 1, blockPos.y + 1, blockPos.z + 1,
                )
            }
        }
        run {
            val e1 = blockPos.offset(0, 0, 0) in existingBlockPosSet
            val e2 = blockPos.offset(0, 0, 1) in existingBlockPosSet
            val e3 = blockPos.offset(1, 0, 0) in existingBlockPosSet
            val e4 = blockPos.offset(1, 0, 1) in existingBlockPosSet
            if (!(e1 == e2 && e3 == e4 || e1 == e3 && e2 == e4)) { // 平坦な辺を除外
                addEdge(
                    blockPos.x + 1, blockPos.y + 0, blockPos.z + 1,
                    blockPos.x + 1, blockPos.y + 1, blockPos.z + 1,
                )
            }
        }
        run {
            val e1 = blockPos.offset(0, 0, 0) in existingBlockPosSet
            val e2 = blockPos.offset(0, 1, 0) in existingBlockPosSet
            val e3 = blockPos.offset(1, 0, 0) in existingBlockPosSet
            val e4 = blockPos.offset(1, 1, 0) in existingBlockPosSet
            if (!(e1 == e2 && e3 == e4 || e1 == e3 && e2 == e4)) { // 平坦な辺を除外
                addEdge(
                    blockPos.x + 1, blockPos.y + 1, blockPos.z + 0,
                    blockPos.x + 1, blockPos.y + 1, blockPos.z + 1,
                )
            }
        }
    }

}
