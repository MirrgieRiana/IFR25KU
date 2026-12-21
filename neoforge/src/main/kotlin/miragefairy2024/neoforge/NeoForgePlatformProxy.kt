package miragefairy2024.neoforge

import com.mojang.serialization.Codec
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.util.EntityAttachmentType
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
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.RegisterEvent
import java.util.function.Supplier

class NeoForgePlatformProxy(private val modEventBus: IEventBus) : PlatformProxy {
    override fun <T : Any> createEntityAttachment(identifier: Identifier, codec: Codec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, copyOnDeath: Boolean, initializer: () -> T): EntityAttachmentType<T> {
        val builder: AttachmentType.Builder<T> = AttachmentType.builder(Supplier(initializer))
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.serialize(codec)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.serialize(codec.fieldOf(identifier.path))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (copyOnDeath) builder.copyOnDeath()
        val attachmentType: AttachmentType<T> = builder.sync({ holder, player -> holder === player }, streamCodec).build()
        modEventBus.addListener(RegisterEvent::class.java) {
            it.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, identifier) { attachmentType }
        }
        return object : EntityAttachmentType<T> {
            override val identifier = identifier
            override fun createDefault() = initializer()
            override fun get(entity: Entity): T? = entity.getExistingDataOrNull(attachmentType)
            override fun getOrCreate(entity: Entity): T = entity.getData(attachmentType)
            override fun set(entity: Entity, data: T?) {
                if (data != null) entity.setData(attachmentType, data) else entity.removeData(attachmentType)
            }
        }
    }

    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        NeoForge.EVENT_BUS.addListener(GetEnchantmentLevelEvent::class.java) { e ->
            handler.modifyItemEnchantments(e.stack, e.enchantments, e.lookup)
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        // nop
    }
}
