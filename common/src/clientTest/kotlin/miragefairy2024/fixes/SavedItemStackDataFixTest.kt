/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.fixes

import com.mojang.serialization.Dynamic
import com.mojang.serialization.OptionalDynamic
import miragefairy2024.bootstrapMinecraftTestRegistries
import miragefairy2024.mod.fairy.COLLECTION_ENABLED_ATTACHMENT_TYPE
import miragefairy2024.mod.fairy.SOUL_STREAM_ATTACHMENT_TYPE
import miragefairy2024.util.read
import net.minecraft.SharedConstants
import net.minecraft.core.HolderLookup
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.nbt.TagParser
import net.minecraft.util.datafix.DataFixers
import net.minecraft.util.datafix.fixes.References
import net.minecraft.world.item.Items
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SavedItemStackDataFixTest {
    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        bootstrapMinecraftTestRegistries()
    }

    @Test
    fun `構造物内の機械と設置アイテムのエンチャントを移行するのだ`() {
        val stack = """{id:"minecraft:diamond_pickaxe",count:1,components:{"minecraft:enchantments":{levels:{"minecraft:efficiency":3}}}}"""
        val inventory = """{Items:[$stack]}"""
        val source: CompoundTag = TagParser.parseCompoundFully(
            """{blocks:[
                {nbt:{id:"miragefairy2024:athanor",Items:[$stack],CraftingInventory:$inventory,WaitingInventory:$inventory}},
                {nbt:{id:"miragefairy2024:placed_item",ItemStack:$stack}},
                {nbt:{id:"other:machine",Items:[$stack]}},
                {state:1}
            ]}""",
        )
        val input = Dynamic<Tag>(NbtOps.INSTANCE, source)
        val result = SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.STRUCTURE, input, 3955, SharedConstants.getCurrentVersion().dataVersion().version())
        val blocks: List<Dynamic<Tag>> = result.get("blocks").asStream().toList()
        val machine: OptionalDynamic<Tag> = blocks[0].get("nbt")
        val placedItem: OptionalDynamic<Tag> = blocks[1].get("nbt")
        listOf(
            machine.get("Items").asStream().findFirst().orElseThrow(),
            machine.get("CraftingInventory").get("Items").asStream().findFirst().orElseThrow(),
            machine.get("WaitingInventory").get("Items").asStream().findFirst().orElseThrow(),
            placedItem.get("ItemStack").result().orElseThrow(),
        ).forEach { item ->
            Assertions.assertEquals(3, item.get("components").get("minecraft:enchantments").get("minecraft:efficiency").asInt(-1))
        }
        Assertions.assertEquals(TagParser.parseCompoundFully("""{nbt:{id:"other:machine",Items:[$stack]}}"""), blocks[2].value)
        Assertions.assertEquals(TagParser.parseCompoundFully("{state:1}"), blocks[3].value)
    }

    @Test
    fun `NeoForge の旧プレイヤーデータから収集効果の無効設定とソウルストリームの中身を復元するのだ`() {
        val source: CompoundTag = TagParser.parseCompoundFully(
            """{"neoforge:attachments":{
                "miragefairy2024:collection_enabled":0b,
                "miragefairy2024:soul_stream":[{slot:267,item:{id:"minecraft:diamond",count:3}}]
            }}""",
        )
        val input = Dynamic<Tag>(NbtOps.INSTANCE, source)
        val result = SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.PLAYER, input, 3955, SharedConstants.getCurrentVersion().dataVersion().version())
        val attachments = result.get("neoforge:attachments").result().orElseThrow().value as CompoundTag
        val registries: HolderLookup.Provider = VanillaRegistries.createLookup()
        val collectionEnabled = attachments.getCompoundOrEmpty(COLLECTION_ENABLED_ATTACHMENT_TYPE.identifier.toString()).read(COLLECTION_ENABLED_ATTACHMENT_TYPE.neoForgeCodec, registries)
        val soulStream = attachments.getCompoundOrEmpty(SOUL_STREAM_ATTACHMENT_TYPE.identifier.toString()).read(SOUL_STREAM_ATTACHMENT_TYPE.neoForgeCodec, registries)

        Assertions.assertFalse(collectionEnabled)
        Assertions.assertSame(Items.DIAMOND, soulStream.getItem(267).item)
        Assertions.assertEquals(3, soulStream.getItem(267).count)
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
