package miragefairy2024.mod.magicplant

import com.mojang.serialization.Codec
import miragefairy2024.util.bitCount
import miragefairy2024.util.list
import miragefairy2024.util.toNbtList
/* MIGRATION2612_0 +++++ ADD START +++++ //
import mirrg.kotlin.java.hydrogen.orNull
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.nbt.Tag
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import java.util.SortedMap

// api

class TraitStacks private constructor(val traitStackMap: SortedMap<Trait, Int>) {
    companion object {
        val CODEC: Codec<TraitStacks> = TraitStack.CODEC.listOf().xmap({ of(it) }, { it.traitStackList })

        val LEGACY_NBT_CODEC: Codec<TraitStacks> = TraitStack.LEGACY_NBT_CODEC.listOf().xmap({ of(it) }, { it.traitStackList })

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
            // MIGRATION2612_0 ----- DELETE START ----- //
            if (!parent.contains(key, Tag.TAG_LIST.toInt())) return null
            return parent.getList(key, Tag.TAG_COMPOUND.toInt()).toTraitStacks()
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return parent.getList(key).orNull?.toTraitStacks()
            // MIGRATION2612_0 +++++ ADD END +++++ */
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
        // MIGRATION2612_0 ----- DELETE START ----- //
        this.getCompound(it).toTraitStack()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        this.getCompound(it).orNull?.toTraitStack()
        // MIGRATION2612_0 +++++ ADD END +++++ */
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
