package miragefairy2024.util

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import com.mojang.serialization.DynamicOps
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.slf4j.hydrogen.getLogger
import net.minecraft.SharedConstants
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.util.datafix.DataFixers
import net.minecraft.util.datafix.fixes.References
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import kotlin.jvm.optionals.getOrNull

private val itemStackLogger = getLogger(ItemStack::class.java)

fun Item.createItemStack(count: Int = 1) = ItemStack(this, count atMost this.defaultMaxStackSize)

val EMPTY_ITEM_STACK: ItemStack get() = ItemStack.EMPTY
val ItemStack?.orEmpty get() = this ?: EMPTY_ITEM_STACK
val ItemStack.isNotEmpty get() = !this.isEmpty
val ItemStack.notEmptyOrNull get() = if (this.isNotEmpty) this else null

val SAVED_ITEM_STACK_CODEC = ItemStack.CODEC.withDataVersion()
val OPTIONAL_SAVED_ITEM_STACK_CODEC = ItemStack.OPTIONAL_CODEC.withDataVersion()

// DataVersion のない IFR の保存データは 1.21.1 の形式として読み込むのだ～🌱
private const val LEGACY_ITEM_STACK_DATA_VERSION = 3955

// MIGRATION2612_0 ----- DELETE START ----- //
private val currentItemStackDataVersion get() = SharedConstants.getCurrentVersion().dataVersion.version
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private val currentItemStackDataVersion get() = SharedConstants.getCurrentVersion().dataVersion().version()
// MIGRATION2612_0 +++++ ADD END +++++ */

private fun Codec<ItemStack>.withDataVersion(): Codec<ItemStack> {
    val codec = this
    return object : Codec<ItemStack> {
        override fun <T> encode(input: ItemStack, ops: DynamicOps<T>, prefix: T): DataResult<T> {
            val result = codec.encode(input, ops, prefix)
            if (input.isEmpty) return result
            return result.flatMap { encoded -> ops.mergeToMap(encoded, ops.createString("DataVersion"), ops.createInt(currentItemStackDataVersion)) }
        }

        override fun <T> decode(ops: DynamicOps<T>, input: T): DataResult<Pair<ItemStack, T>> {
            val versionTag = ops.get(input, "DataVersion").result()
            val fromVersion = versionTag.flatMap { Codec.INT.parse(ops, it).result() }.orElse(LEGACY_ITEM_STACK_DATA_VERSION)
            val toVersion = currentItemStackDataVersion
            val itemTag = if (versionTag.isEmpty) input else ops.remove(input, "DataVersion")
            val fixedItemTag = if (fromVersion < toVersion && ops.get(itemTag, "id").result().isPresent) {
                DataFixers.getDataFixer().update(References.ITEM_STACK, Dynamic(ops, itemTag), fromVersion, toVersion).value
            } else {
                itemTag
            }
            return codec.decode(ops, fixedItemTag)
        }
    }
}

fun ItemStack.toNbt(registries: HolderLookup.Provider) = this.toNbt(registries, ItemStack.CODEC)

fun ItemStack.toNbt(registries: HolderLookup.Provider, codec: Codec<ItemStack>): Tag {
    return codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow()
}

fun Tag.toItemStack(registries: HolderLookup.Provider) = this.toItemStack(registries, ItemStack.CODEC)

fun Tag.toItemStack(registries: HolderLookup.Provider, codec: Codec<ItemStack>): ItemStack? {
    return codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), this).resultOrPartial { message ->
        itemStackLogger.error("Tried to load invalid item: '{}'", message)
    }.getOrNull()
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
