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
        // MIGRATION2612_0 ----- DELETE START ----- //
        KeyMappingHelper.registerKeyBinding(keyMapping)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        KeyMappingHelper.registerKeyMapping(keyMapping)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}

context(_: TextScope)
operator fun KeyMappingCard.invoke(): Component = Component.keybind(this@invoke.nameTranslationKey)
