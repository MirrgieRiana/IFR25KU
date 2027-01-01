package miragefairy2024.client

import miragefairy2024.client.mod.addFairyStatueOverlay
import miragefairy2024.client.mod.fairyquest.addFairyQuestOverlay
import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

enum class ItemOverlay(
    val matches: (Item) -> Boolean,
    val addLayers: (ItemStack, OverlayRenderState) -> Unit,
) {
    FAIRY_QUEST_CARD({ it === FairyQuestCardCard.item() }, ::addFairyQuestOverlay),
    FAIRY_STATUE({ it is FairyStatueBlockItem }, ::addFairyStatueOverlay),
}
