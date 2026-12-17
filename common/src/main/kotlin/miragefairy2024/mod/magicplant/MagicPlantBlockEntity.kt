package miragefairy2024.mod.magicplant

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.util.Chance
import miragefairy2024.util.compressWeight
import miragefairy2024.util.filled
import miragefairy2024.util.store
import miragefairy2024.util.weightedRandom
import mirrg.kotlin.helium.Single
import mirrg.kotlin.java.hydrogen.toOptional
// MIGRATION2612_0 ----- DELETE START ----- //
import mirrg.kotlin.slf4j.hydrogen.getLogger
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.nbt.NbtOps
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.server.level.ServerLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import java.util.Optional
import kotlin.jvm.optionals.getOrNull
import kotlin.math.pow
import kotlin.math.sqrt

// MIGRATION2612_0 ----- DELETE START ----- //
private val magicPlantBlockEntityLogger = getLogger(MagicPlantBlockEntity::class.java)

// MIGRATION2612_0 ----- DELETE END ----- //
class MagicPlantBlockEntity(private val card: MagicPlantCard<*>, pos: BlockPos, state: BlockState) : BlockEntity(card.blockEntityType(), pos, state) {

    private var traitStacks: TraitStacks? = null

    fun getTraitStacks() = traitStacks

    fun setTraitStacks(traitStacks: TraitStacks?) {
        this.traitStacks = traitStacks
        markUpdated()
    }


    private var isRare = false

    fun isRare() = isRare

    fun setRare(isRare: Boolean) {
        this.isRare = isRare
        markUpdated()
    }


    private var isNatural = false

    fun isNatural() = isNatural

    fun setNatural(isNatural: Boolean) {
        this.isNatural = isNatural
        markUpdated()
    }


    private fun markUpdated() {
        setChanged()
        level?.sendBlockUpdated(blockPos, blockState, blockState, 3)
    }


    fun getRandomTraitChances() = card.randomTraitChances


    override fun setLevel(level: Level) {
        super.setLevel(level)
        if (traitStacks == null) {
            val (bits, rare) = applyMutation(card.defaultTraitBits, card.randomTraitChances, level.random)
            setTraitStacks(TraitStacks.of(bits))
            setRare(rare)
            setNatural(true)
        }
    }

    private class Data {
        var traitStacks: Optional<TraitStacks> = Optional.empty()
        var isRare = false
        var isNatural = false

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    TraitStacks.LEGACY_NBT_CODEC.optionalFieldOf("TraitStacks").forGetter { it.traitStacks },
                    Codec.BOOL.optionalFieldOf("Rare", false).orElse(false).forGetter { it.isRare },
                    Codec.BOOL.optionalFieldOf("Natural", false).orElse(false).forGetter { it.isNatural },
                ).apply(instance) { traitStacks, isRare, isNatural ->
                    val data = Data()
                    data.traitStacks = traitStacks
                    data.isRare = isRare
                    data.isNatural = isNatural
                    data
                }
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    public override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    public override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val data = Data()
        data.traitStacks = traitStacks.toOptional()
        data.isRare = isRare
        data.isNatural = isNatural
        // MIGRATION2612_0 ----- DELETE START ----- //
        nbt.store(Data.CODEC, data, registries)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        output.store(Data.CODEC, data)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = Data.CODEC.codec().parse(registries.createSerializationContext(NbtOps.INSTANCE), nbt).resultOrPartial { message ->
            magicPlantBlockEntityLogger.warn("Tried to load invalid magic plant traits: {}", message)
        }.orElseThrow()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        val data: Data = input.read(Data.CODEC).orElseThrow()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        traitStacks = data.traitStacks.getOrNull()
        isRare = data.isRare
        isNatural = data.isNatural
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag {
        val nbt = super.getUpdateTag(registries)
        val data = Data()
        data.traitStacks = traitStacks.toOptional()
        data.isRare = isRare
        data.isNatural = isNatural
        nbt.store(Data.CODEC, data, registries)
        return nbt
    }

    override fun getUpdatePacket(): Packet<ClientGamePacketListener>? = ClientboundBlockEntityDataPacket.create(this)

    /* MIGRATION2612_0 +++++ ADD START +++++ //

    override fun preRemoveSideEffects(pos: BlockPos, state: BlockState) {
        super.preRemoveSideEffects(pos, state)
        val level = level as? ServerLevel ?: return
        val block = state.block as? MagicPlantBlock ?: return
        block.dropExperienceOnRemoval(level, pos, state, this)
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
}

fun BlockGetter.getMagicPlantBlockEntity(blockPos: BlockPos) = this.getBlockEntity(blockPos) as? MagicPlantBlockEntity

private val MAX_RANDOM_BIT = 15

fun applyMutation(bits: Map<Trait, Int>, chances: Map<Trait, Double>, random: RandomSource): Pair<Map<Trait, Int>, Boolean> {

    // 特性数上限を加味した抽選リスト
    val defaultTraits = bits.keys
    val actualRandomTraitChances = if (defaultTraits.size >= MAX_TRAIT_COUNT) {
        chances.entries.filter { (trait, _) -> trait in defaultTraits }
    } else {
        chances.entries
    }.map { Chance(it.value, it.key) }

    // 確率があふれていた場合に凝縮率に還元し、ハズレを加味した特性の提供割合
    val actualCondensedTraitChances = actualRandomTraitChances
        .compressWeight()
        .map { Chance(it.weight, Single(it.item)) }
        .filled { Single(null) }

    // 抽選
    val selectedCondensedTraitResult = actualCondensedTraitChances.weightedRandom(random)!!
    val selectedCondensedTrait = selectedCondensedTraitResult.first
    if (selectedCondensedTrait == null) return Pair(bits, false)

    // 凝縮率を加味したビット番号の抽選リスト
    val bitNumberChances = (1..MAX_RANDOM_BIT).map { bitNumber ->
        val a = 1.0 - 1.0 / sqrt(10.0) // 0.6837...
        val b = sqrt(0.1) // 0.3162...
        val c = (bitNumber - 1).toDouble() // 0 .. MAX_RANDOM_BIT - 1
        val weight = a * b.pow(c) * selectedCondensedTrait.count // 2左シフトごとに1/10、全部合わせて約1
        Chance(weight, bitNumber)
    }

    // 確率があふれていた場合に凝縮率に還元し、ハズレを加味したビット番号の提供割合
    val actualCondensedBitNumberChances = bitNumberChances
        .compressWeight()
        .map { Chance(it.weight, Single(it.item)) }
        .filled { Single(null) }

    // ビット番号の抽選
    val selectedCondensedBitNumberResult = actualCondensedBitNumberChances.weightedRandom(random)!!
    val selectedCondensedBitNumber = selectedCondensedBitNumberResult.first
    if (selectedCondensedBitNumber == null) return Pair(bits, false)

    // 抽選結果を加味した特性リストの生成
    // ビット番号の凝縮数があふれた分は、単に無視する
    val selectedTrait = selectedCondensedTrait.item
    val selectedBits = 1 shl (selectedCondensedBitNumber.item - 1)
    val actualTraitBits = bits.toMutableMap()
    val newBits = (actualTraitBits[selectedTrait] ?: 0) xor selectedBits
    if (newBits == 0) {
        actualTraitBits.remove(selectedTrait)
    } else {
        actualTraitBits[selectedTrait] = newBits
    }

    return Pair(actualTraitBits, true)
}
