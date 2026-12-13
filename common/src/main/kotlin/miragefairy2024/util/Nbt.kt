package miragefairy2024.util

import com.mojang.serialization.MapCodec
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag

fun Collection<Tag>.toNbtList(): ListTag {
    val nbtList = ListTag()
    nbtList.addAll(this)
    return nbtList
}

fun Iterable<Pair<String, Tag>>.toCompoundTag(): CompoundTag {
    val CompoundTag = CompoundTag()
    this.forEach {
        CompoundTag.put(it.first, it.second)
    }
    return CompoundTag
}

fun NbtList(vararg elements: Tag) = elements.toList().toNbtList()
fun CompoundTag(vararg entries: Pair<String, Tag>) = entries.toList().toCompoundTag()

fun String.toNbtString(): StringTag = StringTag.valueOf(this)

fun <T> CompoundTag.read(codec: MapCodec<T>, registries: HolderLookup.Provider): T {
    return codec.codec().parse(registries.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow()
}

fun <T> CompoundTag.store(codec: MapCodec<T>, value: T, registries: HolderLookup.Provider) {
    val encoded = codec.codec().encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value).getOrThrow() as CompoundTag
    // MIGRATION2612_0 ----- DELETE START ----- //
    encoded.allKeys.forEach { key ->
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    encoded.keySet().forEach { key ->
    // MIGRATION2612_0 +++++ ADD END +++++ */
        this.put(key, encoded.get(key)!!)
    }
}
