package miragefairy2024.client.migration

import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.Screen

object Screens__MIGRATION2612_883_Static {
    fun getButtons__MIGRATION2612_883_ReplaceMethod(screen: Screen): MutableList<AbstractWidget> = /* MIGRATION2612_883_ReplaceMethod Screens.getWidgets(screen) */ Screens.getButtons(screen)
}
