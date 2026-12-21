package miragefairy2024.client.neoforge

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.MirageFairy2024
import miragefairy2024.client.ClientPlatform
import miragefairy2024.client.mixins.mixin.GameRendererAccessor
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.client.renderer.MultiBufferSource
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.resources.model.ModelResourceLocation
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ModelEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.context.ContextKey
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.client.resources.model.BakedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.renderer.block.dispatch.BlockStateModel as BakedModel
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.neoforge.common.NeoForge

class NeoForgeClientPlatform(private val modEventBus: IEventBus) : ClientPlatform {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val standaloneModels = mutableMapOf<Identifier, StandaloneModelKey<BakedModel>>()

    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun registerStandaloneModels(identifiers: List<Identifier>) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        modEventBus.addListener(ModelEvent.RegisterAdditional::class.java) { event ->
            identifiers.forEach { identifier ->
                event.register(ModelResourceLocation.standalone(identifier))
            }
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        identifiers.forEach { identifier ->
            standaloneModels[identifier] = StandaloneModelKey { identifier.toString() }
        }
        modEventBus.addListener(ModelEvent.RegisterStandalone::class.java) { event ->
            standaloneModels.forEach { (identifier, key) ->
                event.register(key, SimpleUnbakedStandaloneModel.blockStateModel(identifier))
            }
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getStandaloneModel(identifier: Identifier): BakedModel {
        // MIGRATION2612_0 ----- DELETE START ----- //
        return Minecraft.getInstance().modelManager.getModel(ModelResourceLocation.standalone(identifier))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return checkNotNull(Minecraft.getInstance().modelManager.getStandaloneModel(standaloneModels.getValue(identifier)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun <M : AbstractContainerMenu, U> registerMenuScreen(menuType: MenuType<M>, screenConstructor: MenuScreens.ScreenConstructor<M, U>) where U : Screen, U : MenuAccess<M> {
        modEventBus.addListener(RegisterMenuScreensEvent::class.java) { event ->
            event.register(menuType, screenConstructor)
        }
    }

    override fun <T : Any> registerOutlineRenderer(extract: () -> T?, draw: (T, PoseStack, Vec3, MultiBufferSource.BufferSource) -> Unit) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent::class.java) { event ->
            if (event.stage != RenderLevelStageEvent.Stage.AFTER_LEVEL) return@addListener
            val minecraft: Minecraft = Minecraft.getInstance()
            if (!(minecraft.gameRenderer as GameRendererAccessor).mirageFairy2024ShouldRenderBlockOutline()) return@addListener
            val state = extract() ?: return@addListener
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val key = ContextKey<T>(MirageFairy2024.identifier("block_outlines"))
        NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent::class.java) { event ->
            val minecraft: Minecraft = Minecraft.getInstance()
            val state = if ((minecraft.gameRenderer as GameRendererAccessor).mirageFairy2024ShouldRenderBlockOutline()) extract() else null
            event.renderState.setRenderData(key, state)
        }
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterLevel::class.java) { event ->
            val state = event.levelRenderState.getRenderData(key) ?: return@addListener
        // MIGRATION2612_0 +++++ ADD END +++++ */
            val poseStack = event.poseStack ?: PoseStack().also {
                it.mulPose(event.modelViewMatrix)
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            draw(state, poseStack, event.camera.position, minecraft.renderBuffers().bufferSource())
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            draw(state, poseStack, event.levelRenderState.cameraRenderState.pos, Minecraft.getInstance().renderBuffers().bufferSource())
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }
}
