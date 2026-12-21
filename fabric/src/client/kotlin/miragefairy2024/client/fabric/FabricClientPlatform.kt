package miragefairy2024.client.fabric

import com.mojang.blaze3d.vertex.PoseStack
import miragefairy2024.client.ClientPlatform
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.client.mixins.mixin.GameRendererAccessor
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.client.renderer.MultiBufferSource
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
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.phys.Vec3

class FabricClientPlatform : ClientPlatform {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val standaloneModels = mutableMapOf<Identifier, ExtraModelKey<BakedModel>>()

    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun registerStandaloneModels(identifiers: List<Identifier>) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        ModelLoadingPlugin.register {
            identifiers.forEach { identifier ->
                it.addModels(identifier)
            }
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        identifiers.forEach { identifier ->
            standaloneModels[identifier] = ExtraModelKey.create { identifier.toString() }
        }
        ModelLoadingPlugin.register { context ->
            standaloneModels.forEach { (identifier, key) ->
                context.addModel(key, SimpleUnbakedExtraModel.blockStateModel(identifier))
            }
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getStandaloneModel(identifier: Identifier): BakedModel {
        // MIGRATION2612_0 ----- DELETE START ----- //
        return Minecraft.getInstance().modelManager.getModel(identifier)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return checkNotNull(Minecraft.getInstance().modelManager.getModel(standaloneModels.getValue(identifier)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun <M : AbstractContainerMenu, U> registerMenuScreen(menuType: MenuType<M>, screenConstructor: MenuScreens.ScreenConstructor<M, U>) where U : Screen, U : MenuAccess<M> {
        MenuScreens.register(menuType, screenConstructor)
    }

    override fun <T : Any> registerOutlineRenderer(extract: () -> T?, draw: (T, PoseStack, Vec3, MultiBufferSource.BufferSource) -> Unit) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        WorldRenderEvents.LAST.register { context ->
            if (!context.blockOutlines()) return@register
            val state = extract() ?: return@register
            draw(state, context.matrixStack()!!, context.camera().position, Minecraft.getInstance().renderBuffers().bufferSource())
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val key = RenderStateDataKey.create<T>()
        LevelRenderEvents.END_EXTRACTION.register { context ->
            val state = if ((context.gameRenderer() as GameRendererAccessor).mirageFairy2024ShouldRenderBlockOutline()) extract() else null
            val levelState = context.levelState() as FabricRenderState
            if (state != null) levelState.setData(key, state)
        }
        LevelRenderEvents.END_MAIN.register { context ->
            val state = (context.levelState() as FabricRenderState).getData(key) ?: return@register
            draw(state, context.poseStack(), context.levelState().cameraRenderState.pos, context.bufferSource())
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
