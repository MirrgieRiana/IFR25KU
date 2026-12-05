package miragefairy2024.util

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
// MIGRATION2612_0 ----- DELETE END ----- //

operator fun <T : Any> AttachmentTarget.get(type: AttachmentType<T>) = AttachmentDelegate(this, type)

class AttachmentDelegate<T : Any>(val value: AttachmentTarget, val type: AttachmentType<T>)

fun <T : Any> AttachmentDelegate<T>.get(): T? {
    return this.value.getAttached(this.type)
}

fun <T : Any> AttachmentDelegate<T>.getOrDefault(): T {
    return this.value.getAttached(this.type) ?: this.type.initializer()!!.get()
}

fun <T : Any> AttachmentDelegate<T>.getOrCreate(): T {
    return this.value.getAttachedOrCreate(this.type)
}

fun <T : Any> AttachmentDelegate<T>.set(data: T?) {
    if (data != null) {
        this.value.setAttached(this.type, data) // ドキュメントに反して data == null で呼び出すと爆死する
    } else {
        this.value.removeAttached(this.type)
    }
}

fun <T : Any> AttachmentDelegate<T>.modify(block: (T?) -> T?) {
    val data = this.get()
    val data2 = block(data)
    this.set(data2)
}

fun <T : Any> AttachmentDelegate<T>.mutate(copy: (T) -> T, block: (T) -> Unit) {
    // 新しい値をセットして Attachment の同期を発生させるのだ～🌱
    val oldData = this.get()
    val data = if (oldData != null) copy(oldData) else this.type.initializer()!!.get()
    block(data)
    this.set(data)
}

// MIGRATION2612_0 ----- DELETE START ----- //
private fun <T : Any> AttachmentDelegate<T>.sync() {
    this.set(this.get())
}

fun AttachmentType<*>.registerLegacyAttachmentSync() {
    if (this.isSynced) {
        ServerPlayConnectionEvents.JOIN.register { handler, _, server ->
            server.execute {
                AttachmentDelegate(handler.player, this).sync()
            }
        }
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register { player, _, _ ->
            AttachmentDelegate(player, this).sync()
        }
    }
}
// MIGRATION2612_0 ----- DELETE END ----- //
