package miragefairy2024.client.util

import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

fun WidgetSprites(identifier: Identifier): WidgetSprites = WidgetSprites(identifier, identifier)

/**
 * フォーカスされた子をたどり、末端の要素を返すのだ～🌱
 * @param predicate 各コンテナで評価し、`false` なら探索を中断して `null` を返すのだ～🌱
 */
fun GuiEventListener.getActualFocused(predicate: (ContainerEventHandler) -> Boolean): GuiEventListener? {
    var listener = this
    while (listener is ContainerEventHandler) {
        if (!predicate(listener)) return null
        listener = listener.focused ?: break
    }
    return listener
}
