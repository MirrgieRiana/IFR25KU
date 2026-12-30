package miragefairy2024.util

import com.mojang.serialization.Codec
/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.serialization.MapCodec
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import dev.architectury.event.events.common.PlayerEvent
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.ModContext
import miragefairy2024.platformProxy
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.Entity

class EntityAttachmentType<T : Any>(
    val identifier: Identifier,
    val codec: () -> Codec<T>,
    val streamCodec: () -> StreamCodec<in RegistryFriendlyByteBuf, T>,
    val copyOnDeath: Boolean,
    val initializer: () -> T,
) {
    interface Access<T : Any> {
        fun get(entity: Entity): T?
        fun getOrCreate(entity: Entity): T
        fun set(entity: Entity, data: T?)
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val neoForgeCodec: MapCodec<T> get() = this.codec().fieldOf(this.identifier.path)

    // MIGRATION2612_0 +++++ ADD END +++++ */
    lateinit var access: Access<T>
        private set

    context(_: ModContext)
    fun register() {
        access = platformProxy!!.registerEntityAttachment(this)
        // MIGRATION2612_0 ----- DELETE START ----- //
        PlayerEvent.PLAYER_JOIN.register { player ->
            player.server.execute {
                player[this].sync()
            }
        }
        PlayerEvent.CHANGE_DIMENSION.register { player, _, _ ->
            player[this].sync()
        }
        // MIGRATION2612_0 ----- DELETE END ----- //
    }
}

operator fun <T : Any> Entity.get(type: EntityAttachmentType<T>) = AttachmentDelegate(this, type)

class AttachmentDelegate<T : Any>(val entity: Entity, val type: EntityAttachmentType<T>)

fun <T : Any> AttachmentDelegate<T>.get(): T? {
    return this.type.access.get(this.entity)
}

fun <T : Any> AttachmentDelegate<T>.getOrDefault(): T {
    return this.get() ?: this.type.initializer()
}

fun <T : Any> AttachmentDelegate<T>.getOrCreate(): T {
    return this.type.access.getOrCreate(this.entity)
}

fun <T : Any> AttachmentDelegate<T>.set(data: T?) {
    this.type.access.set(this.entity, data)
}

fun <T : Any> AttachmentDelegate<T>.modify(block: (T?) -> T?) {
    val data = this.get()
    val data2 = block(data)
    this.set(data2)
}

// TODO Attachment の値をイミュータブルにすると、更新後の値を `modify` で設定できるので、この関数は不要になるのだ～🌱
fun <T : Any> AttachmentDelegate<T>.mutate(copy: (T) -> T, block: (T) -> Unit) {
    // 新しい値をセットして Attachment の同期を発生させるのだ～🌱
    val oldData = this.get()
    val data = if (oldData != null) copy(oldData) else this.type.initializer()
    block(data)
    this.set(data)
}
// MIGRATION2612_0 ----- DELETE START ----- //

private fun <T : Any> AttachmentDelegate<T>.sync() {
    this.set(this.get())
}
// MIGRATION2612_0 ----- DELETE END ----- //
