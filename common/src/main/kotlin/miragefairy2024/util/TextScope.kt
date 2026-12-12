package miragefairy2024.util

import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import java.io.File

inline fun text(block: TextScope.() -> Component) = block(TextScope)


object TextScope

context(_: TextScope)
fun empty(): Component = Component.empty()

context(_: TextScope)
operator fun String.invoke(): Component = Component.nullToEmpty(this)

context(_: TextScope)
fun translate(key: String): Component = Component.translatable(key)

context(_: TextScope)
fun translate(key: String, vararg args: Any): Component = Component.translatable(key, *args)

context(_: TextScope)
fun translateWithFallback(key: String, fallback: String): Component = Component.translatableWithFallback(key, fallback)

context(_: TextScope)
operator fun Component.plus(text: Component): Component = Component.empty().append(this).append(text)

context(_: TextScope)
operator fun File.invoke() = Component.literal(name).withStyle {
    // MIGRATION2612_0 ----- DELETE START ----- //
    it.withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, text { absoluteFile.canonicalPath() }))
    it.withClickEvent(ClickEvent(ClickEvent.Action.OPEN_FILE, absoluteFile.canonicalPath))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    it.withHoverEvent(HoverEvent.ShowText(text { this@invoke.absoluteFile.canonicalPath() }))
    it.withClickEvent(ClickEvent.OpenFile(this.absoluteFile.canonicalPath))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}.underline
