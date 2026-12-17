package miragefairy2024.client.util

import dev.architectury.registry.client.keymappings.KeyMappingRegistry
import miragefairy2024.ModContext
import miragefairy2024.mixin.client.api.inputEventsHandlers
import miragefairy2024.util.TextScope
import net.minecraft.client.KeyMapping
import net.minecraft.network.chat.Component

// MIGRATION2612_0 ----- DELETE START ----- //
/** @param category この文字列は識別と翻訳キーの両方に使われます。 */
// MIGRATION2612_0 ----- DELETE END ----- //
class KeyMappingCard(
    val nameTranslationKey: String,
    private val defaultKeyCode: Int,
    // MIGRATION2612_0 ----- DELETE START ----- //
    private val category: String,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val category: KeyMapping.Category,
    // MIGRATION2612_0 +++++ ADD END +++++ */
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
        KeyMappingRegistry.register(keyMapping)
    }
}

context(_: TextScope)
operator fun KeyMappingCard.invoke(): Component = Component.keybind(this@invoke.nameTranslationKey)
