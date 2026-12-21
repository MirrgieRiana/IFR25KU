package miragefairy2024.client

import com.mojang.blaze3d.vertex.PoseStack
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

lateinit var clientPlatform: ClientPlatform

interface ClientPlatform {
    fun registerStandaloneModels(identifiers: List<Identifier>)
    fun getStandaloneModel(identifier: Identifier): BakedModel

    fun <M : AbstractContainerMenu, U> registerMenuScreen(menuType: MenuType<M>, screenConstructor: MenuScreens.ScreenConstructor<M, U>) where U : Screen, U : MenuAccess<M>

    fun <T : Any> registerOutlineRenderer(extract: () -> T?, draw: (T, PoseStack, Vec3, MultiBufferSource.BufferSource) -> Unit)
}
