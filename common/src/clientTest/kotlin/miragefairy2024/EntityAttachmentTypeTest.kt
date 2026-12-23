package miragefairy2024

import miragefairy2024.mod.LAST_FOOD_ATTACHMENT_TYPE
import miragefairy2024.mod.TELESCOPE_MISSION_ATTACHMENT_TYPE
import miragefairy2024.mod.fairy.COLLECTION_ENABLED_ATTACHMENT_TYPE
import miragefairy2024.mod.fairy.COLLECTION_ENABLED_TRANSLATION
import miragefairy2024.mod.fairy.FAIRY_DREAM_CONTAINER_ATTACHMENT_TYPE
import miragefairy2024.mod.fairy.FAIRY_HISTORY_CONTAINER_ATTACHMENT_TYPE
import miragefairy2024.mod.fairy.SOUL_STREAM_ATTACHMENT_TYPE
import miragefairy2024.mod.passiveskill.PASSIVE_SKILL_RESULT_ATTACHMENT_TYPE
import net.minecraft.SharedConstants
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class EntityAttachmentTypeTest {
    @Test
    fun `プロキシの設定前に収集効果の翻訳とプレイヤーの添付データの定義を参照できるのだ`() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        Assertions.assertNull(platformProxy)
        Assertions.assertNotNull(COLLECTION_ENABLED_TRANSLATION)
        Assertions.assertEquals("collection_enabled", COLLECTION_ENABLED_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("fairy_dream", FAIRY_DREAM_CONTAINER_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("fairy_history_container", FAIRY_HISTORY_CONTAINER_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("last_food", LAST_FOOD_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("passive_skill_result", PASSIVE_SKILL_RESULT_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("soul_stream", SOUL_STREAM_ATTACHMENT_TYPE.identifier.path)
        Assertions.assertEquals("telescope_mission", TELESCOPE_MISSION_ATTACHMENT_TYPE.identifier.path)
    }
}
