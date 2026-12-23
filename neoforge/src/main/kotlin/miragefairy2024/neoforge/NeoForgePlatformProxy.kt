package miragefairy2024.neoforge

import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.util.EntityAttachmentType
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.RegisterEvent

class NeoForgePlatformProxy(private val modEventBus: IEventBus) : PlatformProxy {
    override fun <T : Any> registerEntityAttachment(type: EntityAttachmentType<T>): EntityAttachmentType.Access<T> {
        val builder: AttachmentType.Builder<T> = AttachmentType.builder(type.initializer)
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.serialize(type.codec())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.serialize(type.neoForgeCodec)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (type.copyOnDeath) builder.copyOnDeath()
        val attachmentType: AttachmentType<T> = builder.sync({ holder, player -> holder === player }, type.streamCodec()).build()
        modEventBus.addListener(RegisterEvent::class.java) {
            it.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, type.identifier) { attachmentType }
        }
        return object : EntityAttachmentType.Access<T> {
            override fun get(entity: Entity) = entity.getExistingDataOrNull(attachmentType)
            override fun getOrCreate(entity: Entity): T = entity.getData(attachmentType)
            override fun set(entity: Entity, data: T?) {
                if (data != null) {
                    entity.setData(attachmentType, data)
                } else {
                    entity.removeData(attachmentType)
                }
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
