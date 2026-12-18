package miragefairy2024

import miragefairy2024.util.Registration
import net.minecraft.core.Holder
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import org.mockito.Mockito

fun <T : AbstractContainerMenu> mockMenuRegistration(registration: Registration<MenuType<*>, MenuType<T>>) {
    @Suppress("UNCHECKED_CAST")
    val menuType = Mockito.mock(MenuType::class.java) as MenuType<T>
    registration.complete(menuType, Holder.direct(menuType))
}
