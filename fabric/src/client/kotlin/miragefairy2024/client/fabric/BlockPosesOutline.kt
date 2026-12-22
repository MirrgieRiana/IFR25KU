package miragefairy2024.client.fabric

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
