package miragefairy2024.client.fabric

import miragefairy2024.client.mod.OutlineDrawState
import miragefairy2024.client.mod.extractBlockPosesOutline
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.renderer.MultiBufferSource

private val OUTLINE_DRAW_STATE: RenderStateDataKey<OutlineDrawState> = RenderStateDataKey.create()

fun registerBlockPosesOutline() {
    LevelRenderEvents.END_EXTRACTION.register { context ->
        (context.levelState() as FabricRenderState).setData(OUTLINE_DRAW_STATE, extractBlockPosesOutline(context.level()))
    }

    LevelRenderEvents.END_MAIN.register { context ->
        val drawState = (context.levelState() as FabricRenderState).getData(OUTLINE_DRAW_STATE) ?: return@register
        val bufferSource: MultiBufferSource.BufferSource = context.bufferSource()
        drawState.render(bufferSource, context.poseStack().last().pose(), context.levelState().cameraRenderState.pos)
    }
}
