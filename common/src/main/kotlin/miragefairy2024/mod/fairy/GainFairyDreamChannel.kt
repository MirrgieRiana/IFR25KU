package miragefairy2024.mod.fairy

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.clientProxy
import miragefairy2024.util.Channel
import miragefairy2024.util.registerClientPacketReceiver
import miragefairy2024.util.registerServerToClientPayloadType
import miragefairy2024.util.string
import miragefairy2024.util.toIdentifier
import net.minecraft.network.RegistryFriendlyByteBuf

context(_: ModContext)
fun initGainFairyDreamChannel() {
    GainFairyDreamChannel.registerServerToClientPayloadType()
    GainFairyDreamChannel.registerClientPacketReceiver { motif ->
        clientProxy!!.addToast(FairyDreamToastScreenContent(motif.createFairyItemStack()).view)
    }
}

object GainFairyDreamChannel : Channel<Motif>(MirageFairy2024.identifier("gain_fairy_dream")) {
    override fun writeToBuf(buf: RegistryFriendlyByteBuf, packet: Motif) {
        buf.writeUtf(packet.getIdentifier()!!.string)
    }

    override fun readFromBuf(buf: RegistryFriendlyByteBuf): Motif {
        val motifId = buf.readUtf()
        // MIGRATION2612_0 ----- DELETE START ----- //
        return motifRegistry.get(motifId.toIdentifier())!!
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return motifRegistry.getValue(motifId.toIdentifier())!!
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
