package miragefairy2024.fixes

import com.mojang.datafixers.DSL
import com.mojang.datafixers.DataFixer
import com.mojang.serialization.Dynamic
import net.minecraft.util.datafix.fixes.References

object SavedItemStackDataFix {
    @JvmStatic
    fun <T> update(fixer: DataFixer, type: DSL.TypeReference, data: Dynamic<T>, version: Int, newVersion: Int): Dynamic<T> {
        fun fixItemStack(stack: Dynamic<*>): Dynamic<*> {
            if (stack.get("id").result().isEmpty) return stack
            return fixer.update(References.ITEM_STACK, stack, version, newVersion)
        }

        fun <T> fixMachineInventory(inventory: Dynamic<T>): Dynamic<T> = inventory.updateList("Items", ::fixItemStack)

        fun fixBlockEntity(blockEntity: Dynamic<*>): Dynamic<*> {
            val id = blockEntity.get("id").asString("")
            if (!id.startsWith("miragefairy2024:")) return blockEntity
            if (id == "miragefairy2024:placed_item") return blockEntity.update("ItemStack", ::fixItemStack)

            return fixMachineInventory(blockEntity)
                .update("CraftingInventory") { fixMachineInventory(it) }
                .update("WaitingInventory") { fixMachineInventory(it) }
        }

        fun <T> fixEntity(entity: Dynamic<T>): Dynamic<T> {
            return entity.update("fabric:attachments") { attachments ->
                attachments
                    .updateList("miragefairy2024:soul_stream") { slot -> slot.update("item", ::fixItemStack) }
                    .update("miragefairy2024:last_food") { lastFood -> lastFood.update("item_stack", ::fixItemStack) }
            }.updateList("Passengers") { fixEntity(it) }
        }

        return when (type) {
            References.CHUNK -> data.updateList("block_entities", ::fixBlockEntity)
            References.PLAYER -> fixEntity(data).update("RootVehicle") { vehicle -> vehicle.update("Entity") { fixEntity(it) } }
            References.ENTITY_CHUNK -> data.updateList("Entities") { fixEntity(it) }
            else -> data
        }
    }

    private fun <T> Dynamic<T>.updateList(key: String, transform: (Dynamic<*>) -> Dynamic<*>): Dynamic<T> {
        return this.update(key) { list ->
            val elements = list.asStreamOpt().result().orElse(null) ?: return@update list
            list.createList(elements.map(transform))
        }
    }
}
