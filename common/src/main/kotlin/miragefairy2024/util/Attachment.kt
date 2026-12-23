package miragefairy2024.util

import com.mojang.serialization.Codec
import miragefairy2024.ModContext
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents as ServerEntityLevelChangeEvents
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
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
    private val codec: () -> Codec<T>,
    private val streamCodec: () -> StreamCodec<in RegistryFriendlyByteBuf, T>,
    private val copyOnDeath: Boolean,
    val initializer: () -> T,
) {
    private val attachmentType: AttachmentType<T> by lazy {
        AttachmentRegistry.create(identifier) {
            it.persistent(codec())
            it.initializer(initializer)
            it.syncWith(streamCodec(), AttachmentSyncPredicate.targetOnly())
            if (copyOnDeath) it.copyOnDeath()
        }
    }

    fun get(entity: Entity) = entity.getAttached(attachmentType)
    fun getOrCreate(entity: Entity): T = entity.getAttachedOrCreate(attachmentType)
    fun set(entity: Entity, data: T?) {
        if (data != null) {
            entity.setAttached(attachmentType, data)
        } else {
            entity.removeAttached(attachmentType)
        }
    }

    context(_: ModContext)
    fun register() {
        attachmentType
        ServerPlayConnectionEvents.JOIN.register { handler, _, server ->
            server.execute {
                handler.player[this].sync()
            }
        }
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register { player, _, _ ->
            player[this].sync()
        }
    }
}

operator fun <T : Any> Entity.get(type: EntityAttachmentType<T>) = AttachmentDelegate(this, type)

class AttachmentDelegate<T : Any>(val entity: Entity, val type: EntityAttachmentType<T>)

fun <T : Any> AttachmentDelegate<T>.get(): T? {
    return this.type.get(this.entity)
}

fun <T : Any> AttachmentDelegate<T>.getOrDefault(): T {
    return this.get() ?: this.type.initializer()
}

fun <T : Any> AttachmentDelegate<T>.getOrCreate(): T {
    return this.type.getOrCreate(this.entity)
}

fun <T : Any> AttachmentDelegate<T>.set(data: T?) {
    this.type.set(this.entity, data)
}

fun <T : Any> AttachmentDelegate<T>.modify(block: (T?) -> T?) {
    val data = this.get()
    val data2 = block(data)
    this.set(data2)
}

fun <T : Any> AttachmentDelegate<T>.mutate(block: (T) -> Unit) {
    val data = this.get() ?: this.type.initializer()
    block(data)
    this.set(data)
}

fun <T : Any> AttachmentDelegate<T>.sync() {
    this.set(this.get())
}
