package miragefairy2024.client

import miragefairy2024.client.mod.addFairyStatueOverlay
import miragefairy2024.client.mod.fairyquest.addFairyQuestOverlay
import miragefairy2024.client.util.OverlayRenderState
import miragefairy2024.mod.fairy.FairyStatueBlockItem
import miragefairy2024.mod.fairyquest.FairyQuestCardCard
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.StringRepresentable
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

enum class ItemOverlay(
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val id: String,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val matches: (Item) -> Boolean,
    val addLayers: (ItemStack, OverlayRenderState) -> Unit,
// MIGRATION2612_0 ----- DELETE START ----- //
) {
    FAIRY_QUEST_CARD({ it === FairyQuestCardCard.item() }, ::addFairyQuestOverlay),
    FAIRY_STATUE({ it is FairyStatueBlockItem }, ::addFairyStatueOverlay),
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
) : StringRepresentable {
    FAIRY_QUEST_CARD("fairy_quest_card", { it === FairyQuestCardCard.item() }, ::addFairyQuestOverlay),
    FAIRY_STATUE("fairy_statue", { it is FairyStatueBlockItem }, ::addFairyStatueOverlay),
    ;

    override fun getSerializedName() = id
// MIGRATION2612_0 +++++ ADD END +++++ */
}
