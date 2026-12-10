package miragefairy2024.util

import com.mojang.serialization.Codec
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.slf4j.hydrogen.getLogger
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import kotlin.jvm.optionals.getOrNull

private val itemStackLogger = getLogger(ItemStack::class.java)

fun logInvalidItemStack(message: String) {
    itemStackLogger.error("Tried to load invalid item: '{}'", message)
}

fun Item.createItemStack(count: Int = 1) = ItemStack(this, count atMost this.defaultMaxStackSize)

val EMPTY_ITEM_STACK: ItemStack get() = ItemStack.EMPTY
val ItemStack?.orEmpty get() = this ?: EMPTY_ITEM_STACK
val ItemStack.isNotEmpty get() = !this.isEmpty
val ItemStack.notEmptyOrNull get() = if (this.isNotEmpty) this else null

fun ItemStack.toNbt(registries: HolderLookup.Provider) = this.toNbt(registries, ItemStack.CODEC)

fun ItemStack.toNbt(registries: HolderLookup.Provider, codec: Codec<ItemStack>): Tag {
    return codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow()
}

fun Tag.toItemStack(registries: HolderLookup.Provider) = this.toItemStack(registries, ItemStack.CODEC)

fun Tag.toItemStack(registries: HolderLookup.Provider, codec: Codec<ItemStack>): ItemStack? {
    return codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), this).resultOrPartial(::logInvalidItemStack).getOrNull()
}

infix fun ItemStack.hasSameItem(other: ItemStack) = this.item == other.item
infix fun ItemStack.hasSameItemAndComponents(other: ItemStack) = this hasSameItem other && this.components == other.components
infix fun ItemStack.hasSameItemAndComponentsAndCount(other: ItemStack) = this hasSameItemAndComponents other && this.count == other.count

fun ItemStack.repair(amount: Int) {
    if (amount <= 0) return
    if (!this.isDamageableItem) return
    val actualAmount = amount atMost this.damageValue
    if (actualAmount <= 0) return
    this.damageValue -= actualAmount
}

infix fun ItemStack.isIn(item: Item) = this.`is`(item)
infix fun ItemStack.isNotIn(item: Item) = !(this isIn item)
infix fun ItemStack.isIn(tag: TagKey<Item>) = this.`is`(tag)
infix fun ItemStack.isNotIn(tag: TagKey<Item>) = !(this isIn tag)

val ItemStack.durability get() = this.maxDamage - this.damageValue

fun <T : Any> ItemStack.with(type: DataComponentType<T>, value: T): ItemStack = this.copy().also { it.set(type, value) }
fun ItemStack.withCustomName(customName: Component): ItemStack = this.with(DataComponents.CUSTOM_NAME, customName)
fun ItemStack.withCustomName(customName: String): ItemStack = this.with(DataComponents.CUSTOM_NAME, text { customName() })
