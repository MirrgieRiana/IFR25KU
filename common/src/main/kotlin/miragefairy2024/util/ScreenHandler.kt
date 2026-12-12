package miragefairy2024.util

import dev.architectury.registry.menu.MenuRegistry
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack

fun AbstractContainerMenu.quickMove(slotIndex: Int, destinationIndices: Iterable<Int>): ItemStack {
    if (slotIndex < 0 || slotIndex >= slots.size) return EMPTY_ITEM_STACK
    if (!slots[slotIndex].hasItem()) return EMPTY_ITEM_STACK // そこに何も無い場合は何もしない

    val newItemStack = slots[slotIndex].item
    val originalItemStack = newItemStack.copy()

    if (!inventoryAccessor.insertItem(newItemStack, destinationIndices)) return EMPTY_ITEM_STACK
    slots[slotIndex].onQuickCraft(newItemStack, originalItemStack)

    // 終了処理
    if (newItemStack.isEmpty) {
        slots[slotIndex].set(EMPTY_ITEM_STACK)
    } else {
        slots[slotIndex].setChanged()
    }

    return originalItemStack
}


interface MenuOpeningDataProvider<T> : MenuProvider {
    fun getScreenOpeningData(player: ServerPlayer): T
}

fun <M : AbstractContainerMenu, T> extendedMenuType(factory: (Int, Inventory, T) -> M, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>): MenuType<M> {
    return MenuRegistry.ofExtended { containerId, inventory, buf ->
        val data = streamCodec.decode(RegistryFriendlyByteBuf(buf, inventory.player.registryAccess()))
        factory(containerId, inventory, data)
    }
}

fun <T> Player.openExtendedMenu(streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, provider: MenuOpeningDataProvider<T>) {
    if (this !is ServerPlayer) return
    MenuRegistry.openExtendedMenu(this, provider) { buf ->
        streamCodec.encode(RegistryFriendlyByteBuf(buf, this.registryAccess()), provider.getScreenOpeningData(this))
    }
}
