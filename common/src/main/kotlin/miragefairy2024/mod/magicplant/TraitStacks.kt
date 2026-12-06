package miragefairy2024.mod.magicplant

import com.mojang.serialization.Codec
import miragefairy2024.util.bitCount
import miragefairy2024.util.list
import miragefairy2024.util.toNbtList
import mirrg.kotlin.slf4j.hydrogen.getLogger
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import java.util.SortedMap

private val traitStacksLogger = getLogger(TraitStacks::class.java)

// api

class TraitStacks private constructor(val traitStackMap: SortedMap<Trait, Int>) {
    companion object {
        val CODEC: Codec<TraitStacks> = TraitStack.CODEC.listOf().xmap({ of(it) }, { it.traitStackList })

        // 保存形式の Trait と Level を維持し、不明な特性は個別に読み飛ばすのだ～🌱
        val LEGACY_NBT_CODEC: Codec<TraitStacks> = TraitStack.LEGACY_NBT_CODEC.listOf().promotePartial { message ->
            traitStacksLogger.warn("Tried to load invalid magic plant traits: {}", message)
        }.xmap({ of(it) }, { it.traitStackList })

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
