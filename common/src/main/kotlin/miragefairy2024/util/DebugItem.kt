package miragefairy2024.util

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.ItemTint
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import mirrg.kotlin.helium.toUpperCamelCase
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import java.io.File
import java.io.IOException

fun interface TextureSource {
    fun getTextureIdentifier(): Identifier
}

fun Item.toTextureSource() = TextureSource { "item/" * this.getIdentifier() }
fun Block.toTextureSource() = TextureSource { "block/" * this.getIdentifier() }
fun Identifier.toTextureSource() = TextureSource { this }

context(_: ModContext)
fun registerDebugItem(path: String, icon: TextureSource = Items.BOOK.toTextureSource(), color: Int = 0xFF888888.toInt(), action: (Level, Player, InteractionHand, ItemStack) -> Unit) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val item = Registration(BuiltInRegistries.ITEM, MirageFairy2024.identifier(path)) {
        object : Item(Properties()) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val identifier = MirageFairy2024.identifier(path)
    val item = Registration(BuiltInRegistries.ITEM, identifier) {
        object : Item(itemPropertiesOf(identifier)) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
            override fun getName(stack: ItemStack) = text { path.toUpperCamelCase(afterDelimiter = " ")() }
            // MIGRATION2612_0 ----- DELETE START ----- //
            override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult {
            // MIGRATION2612_0 +++++ ADD END +++++ */
                action(level, user, hand, user.getItemInHand(hand))
                // MIGRATION2612_0 ----- DELETE START ----- //
                return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), level.isClientSide())
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                return if (level.isClientSide()) InteractionResult.SUCCESS else InteractionResult.CONSUME
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }
    }
    item.register()
    item.registerItemGroup(mirageFairy2024ItemGroupCard)
    // MIGRATION2612_0 ----- DELETE START ----- //
    item.registerGeneratedModelGeneration { icon.getTextureIdentifier() }
    item.registerColorProvider { _, _ -> color }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    item.registerGeneratedModelGeneration(ItemTint.Constant(color)) { icon.getTextureIdentifier() }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun registerClientDebugItem(path: String, icon: TextureSource = Items.BOOK.toTextureSource(), color: Int = 0xFF888888.toInt(), action: (Level, Player, InteractionHand, ItemStack) -> Unit) {
    registerDebugItem(path, icon, color) { level, player, hand, itemStack ->
        if (level.isServer) return@registerDebugItem
        action(level, player, hand, itemStack)
    }
}

context(_: ModContext)
fun registerServerDebugItem(path: String, icon: TextureSource = Items.BOOK.toTextureSource(), color: Int = 0xFF888888.toInt(), action: (ServerLevel, ServerPlayer, InteractionHand, ItemStack) -> Unit) {
    registerDebugItem(path, icon, color) { level, player, hand, itemStack ->
        if (level.isClientSide()) return@registerDebugItem
        action(level as ServerLevel, player as ServerPlayer, hand, itemStack)
    }
}

fun writeAction(player: Player, fileName: String, text: String) {
    val file = File("debug").resolve(fileName)
    // MIGRATION2612_0 ----- DELETE START ----- //
    player.displayClientMessage(text { "Saved to "() + file() }, false)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    player.sendSystemMessage(text { "Saved to "() + file() })
    // MIGRATION2612_0 +++++ ADD END +++++ */
    when {
        file.parentFile.isDirectory -> Unit
        file.parentFile.exists() -> throw IOException("Failed to create directory: $file")
        !file.parentFile.mkdirs() -> throw IOException("Failed to create directory: $file")
    }
    file.writeText(text)
}
