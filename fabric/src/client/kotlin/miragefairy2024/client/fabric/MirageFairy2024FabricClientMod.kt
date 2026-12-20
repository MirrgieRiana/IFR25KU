package miragefairy2024.client.fabric

import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.client.ClientProxyImpl
import miragefairy2024.client.initClientModules
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.mod.OutlineDrawState
import miragefairy2024.client.mod.extractBlockPosesOutline
import miragefairy2024.client.util.registerBlockTintSources
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import net.fabricmc.api.ClientModInitializer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.renderer.MultiBufferSource
// MIGRATION2612_0 +++++ ADD END +++++ */

object MirageFairy2024FabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        with(ModContext()) {
            initClientModules()
            /* MIGRATION2612_0 +++++ ADD START +++++ //

            ModEvents.onClientInit {
                val outlineDrawStateKey: RenderStateDataKey<OutlineDrawState> = RenderStateDataKey.create()

                LevelRenderEvents.END_EXTRACTION.register { context ->
                    (context.levelState() as FabricRenderState).setData(outlineDrawStateKey, extractBlockPosesOutline(context.level()))
                }

                LevelRenderEvents.END_MAIN.register { context ->
                    val drawState = (context.levelState() as FabricRenderState).getData(outlineDrawStateKey) ?: return@register
                    val bufferSource: MultiBufferSource.BufferSource = context.bufferSource()
                    drawState.render(bufferSource, context.poseStack().last().pose(), context.levelState().cameraRenderState.pos)
                }
            }
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }

        clientProxy = ClientProxyImpl()
        ModEvents.onClientInit.fire { it() }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        registerBlockTintSources { tintSources, block ->
            BlockColorRegistry.register(tintSources, block)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
