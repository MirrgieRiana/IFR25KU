package miragefairy2024.client.migration

import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.Screen

object Screens__MIGRATION2612_Static {
    @JvmStatic
    fun getButtons__MIGRATION2612_ReplaceMethod(screen: Screen): MutableList<AbstractWidget> = /* MIGRATION2612 ReplaceMethod Screens.getWidgets(screen) */ Screens.getButtons(screen)
}
