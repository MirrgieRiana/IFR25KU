package miragefairy2024.fabric

import com.mojang.serialization.Codec
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback
import miragefairy2024.util.EntityAttachmentType
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.ComposterBlock
import java.util.function.Supplier

class FabricPlatformProxy : PlatformProxy {
    override fun <T : Any> createEntityAttachment(identifier: Identifier, codec: Codec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, copyOnDeath: Boolean, initializer: () -> T): EntityAttachmentType<T> {
        val attachmentType: AttachmentType<T> = AttachmentRegistry.create(identifier) {
            it.persistent(codec)
            it.initializer(Supplier(initializer))
            it.syncWith(streamCodec, AttachmentSyncPredicate.targetOnly())
            if (copyOnDeath) it.copyOnDeath()
        }
        return object : EntityAttachmentType<T> {
            override val identifier = identifier
            override fun createDefault() = initializer()
            override fun get(entity: Entity) = entity.getAttached(attachmentType)
            override fun getOrCreate(entity: Entity): T = entity.getAttachedOrCreate(attachmentType)
            override fun set(entity: Entity, data: T?) {
                if (data != null) entity.setAttached(attachmentType, data) else entity.removeAttached(attachmentType)
            }
        }
    }

    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        ItemEnchantmentsCallback.EVENT.register { itemStack, mutableItemEnchantments ->
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ItemEnchantmentsCallback.EVENT.register { itemInstance, mutableItemEnchantments ->
        // MIGRATION2612_0 +++++ ADD END +++++ */
            val server = currentServer ?: return@register
            // MIGRATION2612_0 ----- DELETE START ----- //
            handler.modifyItemEnchantments(itemStack, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            handler.modifyItemEnchantments(itemInstance, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        ComposterBlock.COMPOSTABLES.put(item, chance)
    }
}
