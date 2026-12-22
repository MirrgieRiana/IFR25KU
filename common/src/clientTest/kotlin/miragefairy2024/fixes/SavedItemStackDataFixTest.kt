package miragefairy2024.fixes

import com.mojang.serialization.Dynamic
import com.mojang.serialization.OptionalDynamic
import miragefairy2024.bootstrapMinecraftTestRegistries
import miragefairy2024.mod.fairy.SoulStream
import net.minecraft.SharedConstants
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.nbt.TagParser
import net.minecraft.resources.RegistryOps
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
    fun `両ローダーの旧プレイヤーからソウルストリームを復元し再変換でも二重に包まないのだ`() {
        val ops: RegistryOps<Tag> = RegistryOps.create(NbtOps.INSTANCE, VanillaRegistries.createLookup())
        val version = SharedConstants.getCurrentVersion().dataVersion().version()
        val slots = """[{slot:257,item:{id:"minecraft:diamond",count:3}}]"""
        val source: CompoundTag = TagParser.parseCompoundFully(
            """{"fabric:attachments":{"miragefairy2024:soul_stream":$slots},"neoforge:attachments":{"miragefairy2024:soul_stream":$slots}}""",
        )
        val player = SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.PLAYER, Dynamic<Tag>(NbtOps.INSTANCE, source), 3955, version)
        val next = SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.PLAYER, player, version, version + 1)
        listOf(player, next).forEach { data ->
            listOf(
                data.get("fabric:attachments").get("miragefairy2024:soul_stream"),
                data.get("neoforge:attachments").get("miragefairy2024:soul_stream").get("soul_stream"),
            ).forEach { attachment ->
                val soulStream: SoulStream = SoulStream.CODEC.parse(ops, attachment.result().orElseThrow().value).getOrThrow()
                Assertions.assertEquals(Items.DIAMOND, soulStream.getItem(257).item)
                Assertions.assertEquals(3, soulStream.getItem(257).count)
            }
        }
    }

    @Test
    fun `乗車中の車両と乗客とエンティティチャンクと構造物のエンティティに保存した最後の食事を変換するのだ`() {
        val version = SharedConstants.getCurrentVersion().dataVersion().version()
        val stack = """{id:"minecraft:apple",count:1,components:{"minecraft:enchantments":{levels:{"minecraft:efficiency":3}}}}"""
        val attachments = """"fabric:attachments":{"miragefairy2024:last_food":{item_stack:$stack}}"""
        val entity = """{$attachments}"""
        val vehicle = """{Passengers:[$entity],$attachments}"""
        val player = Dynamic<Tag>(NbtOps.INSTANCE, TagParser.parseCompoundFully("""{RootVehicle:{Entity:$vehicle}}"""))
        val chunk = Dynamic<Tag>(NbtOps.INSTANCE, TagParser.parseCompoundFully("""{Entities:[$entity]}"""))
        val structure = Dynamic<Tag>(NbtOps.INSTANCE, TagParser.parseCompoundFully("""{entities:[{nbt:$entity}]}"""))
        val rootVehicle: Dynamic<Tag> = SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.PLAYER, player, 3955, version).get("RootVehicle").get("Entity").result().orElseThrow()
        listOf(
            rootVehicle,
            rootVehicle.get("Passengers").asStream().findFirst().orElseThrow(),
            SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.ENTITY_CHUNK, chunk, 3955, version).get("Entities").asStream().findFirst().orElseThrow(),
            SavedItemStackDataFix.update(DataFixers.getDataFixer(), References.STRUCTURE, structure, 3955, version).get("entities").asStream().findFirst().orElseThrow().get("nbt").result().orElseThrow(),
        ).forEach { data ->
            val item: OptionalDynamic<Tag> = data.get("fabric:attachments").get("miragefairy2024:last_food").get("item_stack")
            Assertions.assertEquals(3, item.get("components").get("minecraft:enchantments").get("minecraft:efficiency").asInt(-1))
        }
    }
}
