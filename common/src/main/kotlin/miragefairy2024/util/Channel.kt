package miragefairy2024.util

import dev.architectury.networking.NetworkManager
import dev.architectury.platform.Platform
import dev.architectury.utils.Env
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

abstract class Channel<P>(packetId: Identifier) {
    val streamCodec = object : StreamCodec<RegistryFriendlyByteBuf, Payload<P>> {
        override fun encode(`object`: RegistryFriendlyByteBuf, object2: Payload<P>) {
            writeToBuf(`object`, object2.data)
        }

        override fun decode(`object`: RegistryFriendlyByteBuf): Payload<P> {
            return Payload(this@Channel, readFromBuf(`object`))
        }
    }
    val type = CustomPacketPayload.Type<Payload<P>>(packetId)

    abstract fun writeToBuf(buf: RegistryFriendlyByteBuf, packet: P)
    abstract fun readFromBuf(buf: RegistryFriendlyByteBuf): P

    class Payload<P>(val channel: Channel<P>, val data: P) : CustomPacketPayload {
        override fun type() = channel.type
    }
}

fun <P> Channel<P>.registerServerToClientPayloadType() {
    if (Platform.getEnvironment() == Env.SERVER) NetworkManager.registerS2CPayloadType(this.type, this.streamCodec)
}

fun <P> Channel<P>.sendToClient(player: ServerPlayer, packet: P) {
    NetworkManager.sendToPlayer(player, Channel.Payload(this, packet))
}

fun <P> Channel<P>.sendToAround(level: ServerLevel, pos: Vec3, distance: Double, packet: P) {
    val players = level.players()
        .filter { it.level().dimension() == level.dimension() }
        .filter { pos.distanceToSqr(it.position()) <= distance * distance }
    NetworkManager.sendToPlayers(players, Channel.Payload(this, packet))
}

context(_: ModContext)
fun <P> Channel<P>.registerClientPacketReceiver(handler: (P) -> Unit) = ModEvents.onClientInit {
    NetworkManager.registerReceiver(NetworkManager.Side.S2C, this.type, this.streamCodec) { buf, context ->
        handler(buf.data)
    }
}

fun <P> Channel<P>.registerServerPacketReceiver(handler: (ServerPlayer, P) -> Unit) {
    NetworkManager.registerReceiver(NetworkManager.Side.C2S, this.type, this.streamCodec) { buf, context ->
        handler(context.player as ServerPlayer, buf.data)
    }
}
