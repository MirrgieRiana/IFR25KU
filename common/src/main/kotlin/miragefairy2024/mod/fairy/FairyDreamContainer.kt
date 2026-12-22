package miragefairy2024.mod.fairy

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.common.CommandEvents
import miragefairy2024.mod.common.deadPlayerCommandExceptionType
import miragefairy2024.util.executesThrowable
import miragefairy2024.util.failure
import miragefairy2024.util.get
import miragefairy2024.util.getOrCreate
import miragefairy2024.util.invoke
import miragefairy2024.util.isNotIn
import miragefairy2024.util.list
import miragefairy2024.util.mutate
import miragefairy2024.util.obtain
import miragefairy2024.util.opposite
import miragefairy2024.util.register
import miragefairy2024.util.registerServerDebugItem
import miragefairy2024.util.sendToClient
import miragefairy2024.util.string
import miragefairy2024.util.success
import miragefairy2024.util.sync
import miragefairy2024.util.text
import miragefairy2024.util.toTextureSource
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.commands.Commands
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.commands.arguments.ResourceLocationArgument as IdentifierArgument
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.commands.arguments.IdentifierArgument
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Items

lateinit var FAIRY_DREAM_CONTAINER_ATTACHMENT_TYPE: AttachmentType<FairyDreamContainer>
    private set

val Entity.fairyDreamContainer get() = this[FAIRY_DREAM_CONTAINER_ATTACHMENT_TYPE]

context(_: ModContext)
fun initFairyDreamContainer() {
    FAIRY_DREAM_CONTAINER_ATTACHMENT_TYPE = AttachmentRegistry.create(MirageFairy2024.identifier("fairy_dream")) {
        it.persistent(FairyDreamContainer.CODEC)
        it.initializer(::FairyDreamContainer)
        it.syncWith(FairyDreamContainer.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
        it.copyOnDeath()
    }

    registerServerDebugItem("debug_clear_fairy_dream", Items.STRING.toTextureSource(), 0xFF0000DD.toInt()) { level, player, _, _ ->
        player.fairyDreamContainer.set(FairyDreamContainer())
        // MIGRATION2612_0 ----- DELETE START ----- //
        player.displayClientMessage(text { "Cleared fairy dream"() }, true)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        player.sendOverlayMessage(text { "Cleared fairy dream"() })
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    registerServerDebugItem("debug_gain_fairy_dream", Items.STRING.toTextureSource(), 0xFF0000BB.toInt()) { level, player, hand, _ ->
        val fairyItemStack = player.getItemInHand(hand.opposite)
        if (fairyItemStack isNotIn FairyCard.item()) return@registerServerDebugItem
        val motif = fairyItemStack.getFairyMotif() ?: return@registerServerDebugItem

        if (!player.isShiftKeyDown) {
            player.fairyDreamContainer.mutate(FairyDreamContainer::copy) {
                it[motif] = true
            }
            GainFairyDreamChannel.sendToClient(player, motif)
        } else {
            player.fairyDreamContainer.mutate(FairyDreamContainer::copy) {
                it[motif] = false
            }
        }
    }

    CommandEvents.onRegisterSubCommand { builder ->
        builder
            .then(
                Commands.literal("dream")
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    .requires { it.hasPermission(2) }
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    .then(
                        Commands.literal("give")
                            .then(
                                Commands.literal("all")
                                    .executesThrowable { context ->
                                        val player = context.source.playerOrException
                                        if (!player.isAlive) throw deadPlayerCommandExceptionType.create(player.displayName)
                                        val count = player.gainFairyDream(motifRegistry.toSet())
                                        context.source.sendSuccess({ text { GIVE_ALL_SUCCESS_TRANSLATION("$count") } }, true)
                                        success()
                                    },
                            )
                            .then(
                                Commands.argument("motif", IdentifierArgument.id())
                                    .suggests { _, builder ->
                                        motifRegistry.keySet().forEach {
                                            builder.suggest(it.string)
                                        }
                                        builder.buildFuture()
                                    }
                                    .executesThrowable { context ->
                                        val player = context.source.playerOrException
                                        if (!player.isAlive) throw deadPlayerCommandExceptionType.create(player.displayName)
                                        val id = context.getArgument("motif", Identifier::class.java)
                                        // MIGRATION2612_0 ----- DELETE START ----- //
                                        val motif = motifRegistry.get(id) ?: failure(text { UNKNOWN_MOTIF_TRANSLATION(id.string) })
                                        // MIGRATION2612_0 ----- DELETE END ----- //
                                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                                        val motif = motifRegistry.getValue(id) ?: failure(text { UNKNOWN_MOTIF_TRANSLATION(id.string) })
                                        // MIGRATION2612_0 +++++ ADD END +++++ */
                                        val count = player.gainFairyDream(setOf(motif))
                                        if (count == 1) {
                                            context.source.sendSuccess({ text { GIVE_ONE_SUCCESS_TRANSLATION(motif.displayName) } }, true)
                                        } else {
                                            failure(text { ALREADY_HAVE_DREAM_TRANSLATION(motif.displayName) })
                                        }
                                        success()
                                    },
                            ),
                    )
                    .then(
                        Commands.literal("remove")
                            .then(
                                Commands.literal("all")
                                    .executesThrowable { context ->
                                        val player = context.source.playerOrException
                                        if (!player.isAlive) throw deadPlayerCommandExceptionType.create(player.displayName)
                                        val count = player.fairyDreamContainer.getOrCreate().entries.size
                                        player.fairyDreamContainer.set(FairyDreamContainer())
                                        context.source.sendSuccess({ text { REMOVE_ALL_SUCCESS_TRANSLATION("$count") } }, true)
                                        success()
                                    },
                            )
                            .then(
                                Commands.argument("motif", IdentifierArgument.id())
                                    .suggests { _, builder ->
                                        motifRegistry.keySet().forEach {
                                            builder.suggest(it.string)
                                        }
                                        builder.buildFuture()
                                    }
                                    .executesThrowable { context ->
                                        val player = context.source.playerOrException
                                        if (!player.isAlive) throw deadPlayerCommandExceptionType.create(player.displayName)
                                        val id = context.getArgument("motif", Identifier::class.java)
                                        // MIGRATION2612_0 ----- DELETE START ----- //
                                        val motif = motifRegistry.get(id) ?: failure(text { UNKNOWN_MOTIF_TRANSLATION(id.string) })
                                        // MIGRATION2612_0 ----- DELETE END ----- //
                                        /* MIGRATION2612_0 +++++ ADD START +++++ //
                                        val motif = motifRegistry.getValue(id) ?: failure(text { UNKNOWN_MOTIF_TRANSLATION(id.string) })
                                        // MIGRATION2612_0 +++++ ADD END +++++ */
                                        val have = player.fairyDreamContainer.getOrCreate()[motif]
                                        if (have) {
                                            player.fairyDreamContainer.mutate(FairyDreamContainer::copy) {
                                                it[motif] = false
                                            }
                                            context.source.sendSuccess({ text { REMOVE_ONE_SUCCESS_TRANSLATION(motif.displayName) } }, true)
                                        } else {
                                            failure(text { DO_NOT_HAVE_DREAM_TRANSLATION(motif.displayName) })
                                        }
                                        success()
                                    },
                            ),
                    ),
            )
    }

}

class FairyDreamContainer {
    companion object {
        val ENTRY_CODEC: Codec<Pair<Identifier, Boolean>> = RecordCodecBuilder.create { instance ->
            instance.group(
                Identifier.CODEC.fieldOf("motif").forGetter { it.first },
                Codec.LONG.xmap({ it > 0 }, { if (it) 1 else 0 }).fieldOf("gained").forGetter { it.second },
            ).apply(instance, ::Pair)
        }
        val ENTRY_STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Pair<Identifier, Boolean>> = StreamCodec.composite(
            Identifier.STREAM_CODEC,
            { it.first },
            ByteBufCodecs.VAR_LONG.map({ it > 0 }, { if (it) 1 else 0 }),
            { it.second },
            ::Pair,
        )

        fun fromEntries(entries: List<Pair<Identifier, Boolean>>): FairyDreamContainer {
            val fairyDreamContainer = FairyDreamContainer()
            entries.forEach { (key, value) ->
                val motif = key.toFairyMotif() ?: return@forEach
                fairyDreamContainer[motif] = value
            }
            return fairyDreamContainer
        }

        fun toEntries(fairyDreamContainer: FairyDreamContainer): List<Pair<Identifier, Boolean>> {
            val entries = mutableListOf<Pair<Identifier, Boolean>>()
            fairyDreamContainer.entries.forEach { motif ->
                entries += Pair(motif.getIdentifier()!!, true)
            }
            return entries
        }

        val CODEC: Codec<FairyDreamContainer> = ENTRY_CODEC.listOf().xmap(::fromEntries, ::toEntries)
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FairyDreamContainer> = ENTRY_STREAM_CODEC.list().map(::fromEntries, ::toEntries)
    }

    private val map = mutableSetOf<Motif>()

    operator fun get(motif: Motif) = motif in map

    val entries: Set<Motif> get() = map

    operator fun set(motif: Motif, value: Boolean) {
        if (value) {
            map += motif
        } else {
            map.remove(motif)
        }
    }

    fun copy(): FairyDreamContainer {
        val copy = FairyDreamContainer()
        copy.map.addAll(map)
        return copy
    }

}

fun ServerPlayer.gainFairyDream(motifs: Set<Motif>): Int {
    val fairyDreamContainer = this.fairyDreamContainer.getOrCreate()
    val actualAdditionalMotifs = motifs - fairyDreamContainer.entries
    if (actualAdditionalMotifs.isEmpty()) return 0
    val updatedFairyDreamContainer = fairyDreamContainer.copy()
    actualAdditionalMotifs.forEach { motif ->
        updatedFairyDreamContainer[motif] = true
    }
    // 報酬の出現中に別の夢を獲得しても上書きしないよう、先に獲得状態を確定するのだ～🌱
    this.fairyDreamContainer.set(updatedFairyDreamContainer)

    actualAdditionalMotifs.forEach { motif ->
        if (motif.rare <= 9) {
            this.obtain(motif.createFairyItemStack())
            // MIGRATION2612_0 ----- DELETE START ----- //
            this.displayClientMessage(text { GAIN_FAIRY_TRANSLATION(motif.displayName) }, true)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            this.sendOverlayMessage(text { GAIN_FAIRY_TRANSLATION(motif.displayName) })
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        GainFairyDreamChannel.sendToClient(this, motif)
    }
    return actualAdditionalMotifs.size
}
