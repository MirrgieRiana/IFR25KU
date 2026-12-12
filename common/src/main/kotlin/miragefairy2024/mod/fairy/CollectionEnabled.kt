package miragefairy2024.mod.fairy

import com.mojang.serialization.Codec
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.mod.sendAttachmentChangedEvent
import miragefairy2024.platformProxy
import miragefairy2024.util.Channel
import miragefairy2024.util.EntityAttachmentType
import miragefairy2024.util.Translation
import miragefairy2024.util.enJa
import miragefairy2024.util.get
import miragefairy2024.util.invoke
import miragefairy2024.util.register
import miragefairy2024.util.registerServerPacketReceiver
import miragefairy2024.util.set
import miragefairy2024.util.text
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.world.entity.Entity

val COLLECTION_ENABLED_TRANSLATION = Translation({ "${MirageFairy2024.identifier("collection_enabled").toLanguageKey()}" }, "Collection Enabled", "収集効果が有効")
val COLLECTION_DISABLED_TRANSLATION = Translation({ "${MirageFairy2024.identifier("collection_disabled").toLanguageKey()}" }, "Collection Disabled", "収集効果が無効")

val COLLECTION_ENABLED_ATTACHMENT_TYPE: EntityAttachmentType<Boolean> = platformProxy!!.createEntityAttachment(MirageFairy2024.identifier("collection_enabled"), Codec.BOOL, ByteBufCodecs.BOOL, true,  { true })

val Entity.collectionEnabled get() = this[COLLECTION_ENABLED_ATTACHMENT_TYPE]

object SetCollectionEnabledChannel : Channel<Boolean>(MirageFairy2024.identifier("set_collection_enabled")) {
    override fun writeToBuf(buf: RegistryFriendlyByteBuf, packet: Boolean) = ByteBufCodecs.BOOL.encode(buf, packet)
    override fun readFromBuf(buf: RegistryFriendlyByteBuf): Boolean = ByteBufCodecs.BOOL.decode(buf)
}

val TOGGLE_COLLECTION_ENABLED_KEY_TRANSLATION = Translation({ "key.${MirageFairy2024.MOD_ID}.toggle_collection_enabled" }, "Toggle Collection", "収集のオンオフ")

context(_: ModContext)
fun initCollectionEnabled() {

    COLLECTION_ENABLED_TRANSLATION.enJa()
    COLLECTION_DISABLED_TRANSLATION.enJa()

    COLLECTION_ENABLED_ATTACHMENT_TYPE.register()

    ModEvents.onInitialize {
        SetCollectionEnabledChannel.registerServerPacketReceiver { player, value ->
            player.collectionEnabled.set(value)
            player.sendAttachmentChangedEvent(COLLECTION_ENABLED_ATTACHMENT_TYPE)
            // MIGRATION2612_0 ----- DELETE START ----- //
            player.displayClientMessage(text { if (value) COLLECTION_ENABLED_TRANSLATION() else COLLECTION_DISABLED_TRANSLATION() }, true)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            player.sendOverlayMessage(text { if (value) COLLECTION_ENABLED_TRANSLATION() else COLLECTION_DISABLED_TRANSLATION() })
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    TOGGLE_COLLECTION_ENABLED_KEY_TRANSLATION.enJa()

}
