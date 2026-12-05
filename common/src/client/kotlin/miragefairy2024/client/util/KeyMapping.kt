package miragefairy2024.client.util

import miragefairy2024.ModContext
import miragefairy2024.mixin.client.api.inputEventsHandlers
import miragefairy2024.util.TextScope
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.network.chat.Component

class KeyMappingCard(
    val nameTranslationKey: String,
    private val defaultKeyCode: Int,
    private val category: KeyMapping.Category,
    private val listener: () -> Unit,
) {
    lateinit var keyMapping: KeyMapping

    context(_: ModContext)
    fun init() {
        keyMapping = KeyMapping(nameTranslationKey, defaultKeyCode, category)
        inputEventsHandlers += {
            while (keyMapping.consumeClick()) {
                listener()
            }
        }
        KeyMappingHelper.registerKeyMapping(keyMapping)
    }
}

context(_: TextScope)
operator fun KeyMappingCard.invoke(): Component = Component.keybind(this@invoke.nameTranslationKey)
