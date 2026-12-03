package miragefairy2024.client.util

import miragefairy2024.ModContext
import miragefairy2024.mixin.client.api.inputEventsHandlers
import miragefairy2024.util.TextScope
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper as KeyMappingHelper
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.KeyMapping
import net.minecraft.network.chat.Component

/** @param category この文字列は識別と翻訳キーの両方に使われます。 */
class KeyMappingCard(
    val nameTranslationKey: String,
    private val defaultKeyCode: Int,
    private val category: String,
    private val listener: () -> Unit,
) {
    lateinit var keyMapping: KeyMapping

    context(_: ModContext)
    fun init() {
        keyMapping = KeyMapping__MIGRATION2612_920_ReplaceConstructor(nameTranslationKey, defaultKeyCode, category)
        inputEventsHandlers += {
            while (keyMapping.consumeClick()) {
                listener()
            }
        }
        KeyMappingHelper.registerKeyBinding(keyMapping)
    }
}

private fun KeyMapping__MIGRATION2612_920_ReplaceConstructor(
    nameTranslationKey: String,
    defaultKeyCode: Int,
    category: String,
): KeyMapping {
    /* MIGRATION2612_920_ReplaceConstructor
    val mappedCategory = when (category) {
        "key.categories.gameplay" -> KeyMapping.Category.GAMEPLAY
        "key.categories.inventory" -> KeyMapping.Category.INVENTORY
        else -> error("Unknown key mapping category: $category")
    }
    return KeyMapping(nameTranslationKey, defaultKeyCode, mappedCategory)
    */
    return KeyMapping(nameTranslationKey, defaultKeyCode, category)
}

context(_: TextScope)
operator fun KeyMappingCard.invoke(): Component = Component.keybind(this@invoke.nameTranslationKey)
