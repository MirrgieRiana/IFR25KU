package miragefairy2024.client.neoforge

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.mod.OutlineDrawState
import miragefairy2024.client.mod.extractBlockPosesOutline
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.util.context.ContextKey
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.common.NeoForge

private val OUTLINE_DRAW_STATE = ContextKey<OutlineDrawState>(MirageFairy2024.identifier("block_poses_outline"))

fun registerBlockPosesOutline() {
    NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent::class.java) { event ->
        event.renderState.setRenderData(OUTLINE_DRAW_STATE, extractBlockPosesOutline(event.level))
    }

    NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterTranslucentParticles::class.java) { event ->
        val drawState = event.levelRenderState.getRenderData(OUTLINE_DRAW_STATE) ?: return@addListener
        val bufferSource: MultiBufferSource.BufferSource = Minecraft.getInstance().renderBuffers().bufferSource()
        drawState.render(bufferSource, event.poseStack.last().pose(), event.levelRenderState.cameraRenderState.pos)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
