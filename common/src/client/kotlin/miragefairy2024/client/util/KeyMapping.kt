package miragefairy2024.client.util

import miragefairy2024.ModContext
import miragefairy2024.mixin.client.api.inputEventsHandlers
import miragefairy2024.util.TextScope
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper as KeyMappingHelper // MIGRATION2612 ReplaceImport net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.network.chat.Component

class KeyMappingCard(
    val nameTranslationKey: String,
    private val defaultKeyCode: Int,
    private val category: Category,
    private val listener: () -> Unit,
) {
    /** @param translationKey この文字列は識別と翻訳キーの両方に使われます。 */
    enum class Category(val translationKey: String) {
        GAMEPLAY(KeyMapping.CATEGORY_GAMEPLAY),
        INVENTORY(KeyMapping.CATEGORY_INVENTORY),
    }

    lateinit var keyMapping: KeyMapping

    context(_: ModContext)
    fun init() {
        keyMapping = KeyMapping(nameTranslationKey, defaultKeyCode, category.translationKey)
        inputEventsHandlers += {
            while (keyMapping.consumeClick()) {
                listener()
            }
        }
        KeyMappingHelper.registerKeyBinding(keyMapping)
    }
}

context(_: TextScope)
operator fun KeyMappingCard.invoke(): Component = Component.keybind(this@invoke.nameTranslationKey)
