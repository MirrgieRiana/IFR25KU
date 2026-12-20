/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client.mod

import miragefairy2024.client.mod.fairyquest.addFairyQuestOverlay
import miragefairy2024.client.util.OverlayItemModel
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

enum class ItemOverlay(private val matches: (Item) -> Boolean, val addLayers: (ItemStack, OverlayItemModel.Layers) -> Unit) {
    FAIRY_STATUE({ it is FairyStatueBlockItem }, ::addFairyStatueOverlay),
    FAIRY_QUEST_CARD({ it === FairyQuestCardCard.item() }, ::addFairyQuestOverlay),
    ;

    companion object {
        fun of(item: Item) = entries.firstOrNull { it.matches(item) }
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
