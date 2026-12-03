package miragefairy2024.client.mod.fairy

import com.mojang.blaze3d.platform.InputConstants
import miragefairy2024.ModContext
import miragefairy2024.client.util.KeyMappingCard
import miragefairy2024.client.util.sendToServer
import miragefairy2024.mod.fairy.SetCollectionEnabledChannel
import miragefairy2024.mod.fairy.TOGGLE_COLLECTION_ENABLED_KEY_TRANSLATION
import miragefairy2024.mod.fairy.collectionEnabled
import miragefairy2024.util.getOrDefault
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft

val toggleCollectionEnabledKeyMappingCard = KeyMappingCard(
    TOGGLE_COLLECTION_ENABLED_KEY_TRANSLATION.keyGetter(),
    InputConstants.UNKNOWN.value,
    // MIGRATION2612_0 ----- DELETE START ----- //
    KeyMapping.CATEGORY_GAMEPLAY,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    KeyMapping.Category.GAMEPLAY,
    // MIGRATION2612_0 +++++ ADD END +++++ */
) {
    val player = Minecraft.getInstance().player ?: return@KeyMappingCard
    SetCollectionEnabledChannel.sendToServer(!player.collectionEnabled.getOrDefault())
}

context(_: ModContext)
fun initCollectionEnabledClientModule() {
    toggleCollectionEnabledKeyMappingCard.init()
}
