package miragefairy2024.mod.magicplant

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import miragefairy2024.util.bitCount
import miragefairy2024.util.list
import miragefairy2024.util.toNbtList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import java.util.SortedMap

// api

class TraitStacks private constructor(val traitStackMap: SortedMap<Trait, Int>) {
    companion object {
        val CODEC: Codec<TraitStacks> = TraitStack.CODEC.listOf().xmap({ of(it) }, { it.traitStackList })

        // 保存形式の Trait と Level を維持し、不明な特性は個別に読み飛ばすのだ～🌱
        val LEGACY_NBT_CODEC: Codec<TraitStacks> = Codec.PASSTHROUGH.comapFlatMap(
            { input ->
                val list = input.convert(NbtOps.INSTANCE).value as? ListTag
                if (list != null) DataResult.success(list.toTraitStacks()) else DataResult.error { "Expected a list tag for trait stacks" }
            },
            { Dynamic(NbtOps.INSTANCE, it.toNbt()) },
        )

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, TraitStacks> = TraitStack.STREAM_CODEC.list().map({ of(it) }, { it.traitStackList })

        fun of(traitStackList: Iterable<TraitStack>): TraitStacks {
            // 同じ特性をまとめて、各レベルをビットORする
            val traitStackMap = traitStackList
                .groupBy { it.trait }
                .mapValues {
                    it.value
                        .map { traitStack -> traitStack.level }
                        .reduce { a, b -> a or b }
                }
                .toSortedMap()
            return TraitStacks(traitStackMap)
        }

        fun of(vararg traitStacks: TraitStack) = of(traitStacks.asIterable())

        fun of(traitStacks: Map<Trait, Int>) = TraitStacks(traitStacks.toSortedMap())

        val EMPTY = of()

        fun readFromNbt(parent: CompoundTag, key: String = "TraitStacks"): TraitStacks? {
            if (!parent.contains(key, Tag.TAG_LIST.toInt())) return null
            return parent.getList(key, Tag.TAG_COMPOUND.toInt()).toTraitStacks()
        }
    }

    init {
        traitStackMap.forEach { (_, level) ->
            require(level >= 1)
        }
    }

    val traitStackList by lazy { traitStackMap.map { TraitStack(it.key, it.value) } }

    override fun equals(other: Any?): Boolean {
        if (other !is TraitStacks) return false
        return this.traitStackList == other.traitStackList
    }

    override fun hashCode() = traitStackList.hashCode()
}


// util

fun ListTag.toTraitStacks(): TraitStacks {
    val traitStackList = (0..<this.size).mapNotNull {
        this.getCompound(it).toTraitStack()
    }
    return TraitStacks.of(traitStackList)
}

fun TraitStacks.toNbt() = this.traitStackMap.map { TraitStack(it.key, it.value).toNbt() }.toNbtList()

val TraitStacks.positiveBitCount
    get() = this.traitStackList.sumOf { traitStack ->
        val negativeMask = NegativeTraitBitsRegistry.get(traitStack.trait)
        val positiveBits = when (negativeMask) {
            null -> 0
            else -> traitStack.level and negativeMask.inv()
        }
        positiveBits.bitCount
    }

val TraitStacks.negativeBitCount
    get() = this.traitStackList.sumOf { traitStack ->
        val negativeMask = NegativeTraitBitsRegistry.get(traitStack.trait)
        val negativeBits = when (negativeMask) {
            null -> traitStack.level
            else -> traitStack.level and negativeMask
        }
        negativeBits.bitCount
    }

operator fun TraitStacks.plus(other: TraitStacks): TraitStacks {
    val map = this.traitStackMap.toMutableMap()
    other.traitStackMap.forEach { (trait, level) ->
        map[trait] = map.getOrDefault(trait, 0) or level
    }
    return TraitStacks.of(map)
}

operator fun TraitStacks.minus(other: TraitStacks): TraitStacks {
    val map = this.traitStackMap.toMutableMap()
    other.traitStackMap.forEach { (trait, level) ->
        val level2 = map.getOrDefault(trait, 0) and level.inv()
        if (level2 == 0) {
            map.remove(trait)
        } else {
            map[trait] = level2
        }
    }
    return TraitStacks.of(map)
}
