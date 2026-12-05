package miragefairy2024.util

import com.mojang.datafixers.DSL
import com.mojang.datafixers.DataFixer
import com.mojang.datafixers.schemas.Schema
import com.mojang.serialization.Dynamic
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.util.datafix.DataFixTypes
import net.minecraft.util.datafix.fixes.References
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

class SaveDataMigrationTest {
    private val fixer = object : DataFixer {
        override fun <T> update(type: DSL.TypeReference, input: Dynamic<T>, fromVersion: Int, toVersion: Int): Dynamic<T> {
            assertEquals(References.ITEM_STACK, type)
            assertEquals(3955, fromVersion)
            assertEquals(4772, toVersion)
            return input.set("updated_item", input.createBoolean(true))
        }

        override fun getSchema(key: Int): Schema = error("Unexpected schema lookup")
    }

    @Test
    fun playerAttachmentsAreMigratedBeforeDeserialization() {
        val legacy = attachments()
        val player = CompoundTag().also {
            it.put("fabric:attachments", legacy)
            it.put("neoforge:attachments", legacy)
        }
        val before = player.copy()
        val upgraded = migrate(DataFixTypes.PLAYER, player)
        val fabric = assertIs<CompoundTag>(upgraded["fabric:attachments"])
        val neoForge = assertIs<CompoundTag>(upgraded["neoforge:attachments"])
        val lastFood = assertIs<CompoundTag>(fabric["miragefairy2024:last_food"])
        val slot = assertIs<CompoundTag>(assertIs<ListTag>(fabric["miragefairy2024:soul_stream"])[0])

        assertEquals(updatedStack(), lastFood["item_stack"])
        assertEquals(updatedStack(), slot["item"])
        assertEquals(7, NbtOps.INSTANCE.getNumberValue(assertIs<Tag>(slot["slot"])).getOrThrow().toInt())
        assertEquals(lastFood, assertIs<CompoundTag>(neoForge["miragefairy2024:last_food"])["last_food"])
        assertEquals(fabric["miragefairy2024:soul_stream"], assertIs<CompoundTag>(neoForge["miragefairy2024:soul_stream"])["soul_stream"])
        listOf("collection_enabled", "fairy_dream", "fairy_history_container", "passive_skill_result", "telescope_mission").forEach { name ->
            val key = "miragefairy2024:$name"
            assertEquals(legacy[key], assertIs<CompoundTag>(neoForge[key])[name])
        }
        assertEquals(legacy["other_mod:attachment"], neoForge["other_mod:attachment"])
        assertEquals(before, player)
    }

    @Test
    fun machineAndPlacedItemStacksAreMigratedInChunks() {
        val stackWithSlot = itemStack().also { it.putByte("Slot", 5) }
        val machine = CompoundTag().also {
            it.putString("id", "miragefairy2024:athanor")
            it.put("WaitingInventory", CompoundTag().also { queue -> queue.put("Items", listOfTags(stackWithSlot)) })
        }
        val placed = CompoundTag().also {
            it.putString("id", "miragefairy2024:placed_item")
            it.put("ItemStack", itemStack())
        }
        val other = placed.copy().also { it.putString("id", "other_mod:placed_item") }
        val chunk = CompoundTag().also { it.put("block_entities", listOfTags(machine, placed, other)) }
        val blocks = assertIs<ListTag>(migrate(DataFixTypes.CHUNK, chunk)["block_entities"])
        val waiting = assertIs<CompoundTag>(assertIs<CompoundTag>(blocks[0])["WaitingInventory"])
        val actual = assertIs<CompoundTag>(assertIs<ListTag>(waiting["Items"])[0])

        assertEquals(updatedStack().also { it.putByte("Slot", 5) }, actual)
        assertEquals(updatedStack(), assertIs<CompoundTag>(blocks[1])["ItemStack"])
        assertEquals(other, blocks[2])
    }

    @Test
    fun conversionRunsOnlyForTheUpgradeAndItsSaveTypes() {
        val input = Dynamic<Tag>(NbtOps.INSTANCE, CompoundTag())
        assertSame(input, SaveDataMigration.update(DataFixTypes.PLAYER, fixer, input, 3954, 3955))
        assertSame(input, SaveDataMigration.update(DataFixTypes.PLAYER, fixer, input, 4772, 4772))
        assertSame(input, SaveDataMigration.update(DataFixTypes.OPTIONS, fixer, input, 3955, 4772))
    }

    private fun migrate(type: DataFixTypes, input: CompoundTag) =
        assertIs<CompoundTag>(SaveDataMigration.update(type, fixer, Dynamic<Tag>(NbtOps.INSTANCE, input), 3955, 4772).value)

    private fun attachments() = CompoundTag().also {
        it.putBoolean("miragefairy2024:collection_enabled", true)
        it.put("miragefairy2024:fairy_dream", ListTag())
        it.put("miragefairy2024:fairy_history_container", ListTag())
        it.put("miragefairy2024:passive_skill_result", CompoundTag())
        it.put("miragefairy2024:telescope_mission", CompoundTag())
        it.putString("other_mod:attachment", "unchanged")
        it.put("miragefairy2024:last_food", CompoundTag().also { food -> food.put("item_stack", itemStack()) })
        it.put("miragefairy2024:soul_stream", listOfTags(CompoundTag().also { slot ->
            slot.putInt("slot", 7)
            slot.put("item", itemStack())
        }))
    }

    private fun itemStack() = CompoundTag().also { it.putString("id", "minecraft:apple") }
    private fun updatedStack() = itemStack().also { it.putBoolean("updated_item", true) }
    private fun listOfTags(vararg tags: Tag) = ListTag().also { it.addAll(tags.asList()) }
}
