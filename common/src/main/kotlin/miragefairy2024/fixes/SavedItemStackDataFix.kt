package miragefairy2024.fixes

import com.mojang.datafixers.DSL
import com.mojang.datafixers.DataFixer
import com.mojang.serialization.Dynamic
import net.minecraft.util.datafix.fixes.References

object SavedItemStackDataFix {
    @JvmStatic
    fun <T> update(fixer: DataFixer, type: DSL.TypeReference, data: Dynamic<T>, version: Int, newVersion: Int): Dynamic<T> {
        fun <T> Dynamic<T>.updateList(transform: (Dynamic<*>) -> Dynamic<*>): Dynamic<T> {
            val elements = this.asStreamOpt().result().orElse(null) ?: return this
            return this.createList(elements.map(transform))
        }

        fun <T> Dynamic<T>.updateList(key: String, transform: (Dynamic<*>) -> Dynamic<*>): Dynamic<T> = this.update(key) { it.updateList(transform) }

        fun Dynamic<*>.updateItemStack(): Dynamic<*> = this
            .let { fixer.update(References.ITEM_STACK, it, version, newVersion) }

        fun <T> Dynamic<T>.updateMachineInventory(): Dynamic<T> = this
            .updateList("Items") { it.updateItemStack() }

        fun Dynamic<*>.updateBlockEntity(): Dynamic<*> {
            val id = this.get("id").asString("")
            if (!id.startsWith("miragefairy2024:")) return this
            return when (id) {
                "miragefairy2024:placed_item" -> this
                    .update("ItemStack") { it.updateItemStack() }

                else -> this
                    .let { it.updateMachineInventory() }
                    .update("CraftingInventory") { it.updateMachineInventory() }
                    .update("WaitingInventory") { it.updateMachineInventory() }
            }
        }

        fun Dynamic<*>.updateSoulStream(): Dynamic<*> = this
            .updateList { slot -> slot.update("item") { it.updateItemStack() } }

        fun Dynamic<*>.updateLastFood(): Dynamic<*> = this
            .update("item_stack") { it.updateItemStack() }

        fun Dynamic<*>.updateAttachments(): Dynamic<*> = this
            .update("miragefairy2024:soul_stream") { it.updateSoulStream() }
            .update("miragefairy2024:last_food") { it.updateLastFood() }

        /* MIGRATION2612_0 +++++ ADD START +++++ //
        fun Dynamic<*>.updateNeoForgeAttachments(): Dynamic<*> {
            // Forgified Fabric API は 26.1.2 でアタッチメントの値を ID のパスと同じ名前のフィールドに入れるのだ～🌱
            fun Dynamic<*>.updateAttachment(path: String, transform: (Dynamic<*>) -> Dynamic<*>): Dynamic<*> {
                return this.update("miragefairy2024:$path") { attachment ->
                    if (attachment.get(path).result().isPresent) {
                        attachment.update(path) { transform(it) }
                    } else {
                        attachment.emptyMap().set(path, transform(attachment))
                    }
                }
            }

            return this
                .updateAttachment("collection_enabled") { it }
                .updateAttachment("fairy_dream") { it }
                .updateAttachment("fairy_history_container") { it }
                .updateAttachment("last_food") { it.updateLastFood() }
                .updateAttachment("passive_skill_result") { it }
                .updateAttachment("soul_stream") { it.updateSoulStream() }
                .updateAttachment("telescope_mission") { it }
        }

        // MIGRATION2612_0 +++++ ADD END +++++ */
        fun <T> Dynamic<T>.updateEntity(): Dynamic<T> = this
            .update("fabric:attachments") { it.updateAttachments() }
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            .update("neoforge:attachments") { it.updateNeoForgeAttachments() }
            // MIGRATION2612_0 +++++ ADD END +++++ */
            .updateList("Passengers") { it.updateEntity() }

        return when (type) {
            References.CHUNK -> data
                .updateList("block_entities") { it.updateBlockEntity() }

            /* MIGRATION2612_0 +++++ ADD START +++++ //
            References.STRUCTURE -> data
                .updateList("blocks") { block -> block.update("nbt") { it.updateBlockEntity() } }
                .updateList("entities") { entity -> entity.update("nbt") { it.updateEntity() } }

            // MIGRATION2612_0 +++++ ADD END +++++ */
            References.PLAYER -> data
                .updateEntity()
                .update("RootVehicle") { vehicle -> vehicle.update("Entity") { it.updateEntity() } }

            References.ENTITY_CHUNK -> data
                .updateList("Entities") { it.updateEntity() }

            else -> data
        }
    }
}
