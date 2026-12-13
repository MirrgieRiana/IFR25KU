package miragefairy2024.fixes

import com.mojang.datafixers.DSL
import com.mojang.datafixers.DataFixer
import com.mojang.serialization.Dynamic
import net.minecraft.util.datafix.fixes.References

object SavedItemStackDataFix {
    @JvmStatic
    fun <T> update(fixer: DataFixer, type: DSL.TypeReference, data: Dynamic<T>, version: Int, newVersion: Int): Dynamic<T> {
        fun <T> Dynamic<T>.updateList(key: String, transform: (Dynamic<*>) -> Dynamic<*>): Dynamic<T> = this
            .update(key) { list ->
                val elements = list.asStreamOpt().result().orElse(null) ?: return@update list
                list.createList(elements.map(transform))
            }

        fun Dynamic<*>.updateItemStack(): Dynamic<*> = this
            .let { fixer.update(References.ITEM_STACK, it, version, newVersion) }

        fun <T> Dynamic<T>.updateMachineInventory(): Dynamic<T> = this
            .updateList("Items", Dynamic<*>::updateItemStack)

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

        fun Dynamic<*>.updateAttachments(): Dynamic<*> = this
            .updateList("miragefairy2024:soul_stream") { slot -> slot.update("item", Dynamic<*>::updateItemStack) }
            .update("miragefairy2024:last_food") { lastFood -> lastFood.update("item_stack", Dynamic<*>::updateItemStack) }

        fun <T> Dynamic<T>.updateEntity(): Dynamic<T> = this
            .update("fabric:attachments", Dynamic<*>::updateAttachments)
            .updateList("Passengers") { it.updateEntity() }

        return when (type) {
            References.CHUNK -> data
                .updateList("block_entities", Dynamic<*>::updateBlockEntity)

            References.PLAYER -> data
                .updateEntity()
                .update("RootVehicle") { vehicle -> vehicle.update("Entity") { it.updateEntity() } }

            References.ENTITY_CHUNK -> data
                .updateList("Entities") { it.updateEntity() }

            else -> data
        }
    }
}
