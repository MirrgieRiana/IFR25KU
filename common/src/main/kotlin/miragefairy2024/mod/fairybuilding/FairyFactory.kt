package miragefairy2024.mod.fairybuilding

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.RenderingProxy
import miragefairy2024.mod.fairy.FairyCard
import miragefairy2024.mod.fairy.Motif
import miragefairy2024.mod.fairy.contains
import miragefairy2024.mod.fairy.getFairyCondensation
import miragefairy2024.mod.fairy.getFairyMotif
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.contents.ChargeableLeavesBlock
import miragefairy2024.util.NeighborType
import miragefairy2024.util.blockVisitor
import miragefairy2024.util.get
import miragefairy2024.util.isIn
import miragefairy2024.util.isNotIn
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.read
import miragefairy2024.util.store
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.with
import net.minecraft.core.BlockPos
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.EnumProperty
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import kotlin.math.log

abstract class FairyFactoryCard<B : FairyFactoryBlock, E : FairyFactoryBlockEntity<E>, H : FairyFactoryScreenHandler> : FairyBuildingCard<B, E, H>() {
    companion object {
        val FOLIA_PROPERTY = PropertyConfiguration<FairyFactoryBlockEntity<*>>({ folia }, { folia = it }, { (it / 10).toShort() }, { it.toInt() * 10 })

        fun isFairy(itemStack: ItemStack, motif: Motif): Boolean {
            if (itemStack isNotIn FairyCard.item()) return false
            val childMotif = itemStack.getFairyMotif() ?: return false
            return childMotif in motif
        }
    }

    override fun createBlockSettings(): BlockBehaviour.Properties = super.createBlockSettings().lightLevel { blockState -> if (blockState[FairyFactoryBlock.STATUS].isLit) 8 else 0 }

    override fun createPropertyConfigurations() = super.createPropertyConfigurations() + FOLIA_PROPERTY

    abstract val collectingFolia: Int
    abstract val maxFolia: Int
}

abstract class FairyFactoryBlock(card: FairyFactoryCard<*, *, *>) : FairyBuildingBlock(card) {
    companion object {
        val STATUS: EnumProperty<Status> = EnumProperty.create("status", Status::class.java)
    }

    enum class Status(private val string: String, val isLit: Boolean, val doMovePosition: Boolean) : StringRepresentable {
        OFFLINE("offline", false, false),
        IDLE("idle", true, false),
        PROCESSING("processing", true, true),
        ;

        override fun getSerializedName() = string
    }

    init {
        registerDefaultState(defaultBlockState().with(STATUS, Status.OFFLINE))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(STATUS)
    }
}

abstract class FairyFactoryBlockEntity<E : FairyFactoryBlockEntity<E>>(private val card: FairyFactoryCard<*, E, *>, pos: BlockPos, state: BlockState) : FairyBuildingBlockEntity<E>(card, pos, state) {
    companion object {
        fun getFairyLevel(itemStack: ItemStack): Double {
            if (itemStack isNotIn FairyCard.item()) return 0.0
            val motif = itemStack.getFairyMotif() ?: return 0.0
            val count = itemStack.getFairyCondensation().toDouble() * itemStack.count
            val level = motif.rare.toDouble() + log(count, 3.0)
            return level
        }
    }

    fun setStatus(status: FairyFactoryBlock.Status) {
        val level = level ?: return
        if (blockState[FairyFactoryBlock.STATUS] != status) {
            level.setBlock(worldPosition, blockState.with(FairyFactoryBlock.STATUS, status), Block.UPDATE_ALL)
        }
    }


    // MIGRATION2612_0 ----- DELETE START ----- //
    private class Data {
        var folia = 0
        var foliaCollectionCooldown = 0

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.INT.fieldOf("Folia").orElse(0).forGetter { it.folia },
                    Codec.INT.fieldOf("FoliaCollectionCooldown").orElse(0).forGetter { it.foliaCollectionCooldown },
                ).apply(instance) { folia, foliaCollectionCooldown ->
                    val data = Data()
                    data.folia = folia
                    data.foliaCollectionCooldown = foliaCollectionCooldown
                    data
                }
            }
        }
    }

    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = nbt.read(Data.CODEC, registries)
        folia = data.folia
        foliaCollectionCooldown = data.foliaCollectionCooldown
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        folia = input.getIntOr("Folia", 0)
        foliaCollectionCooldown = input.getIntOr("FoliaCollectionCooldown", 0)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
        val data = Data()
        data.folia = folia
        data.foliaCollectionCooldown = foliaCollectionCooldown
        nbt.store(Data.CODEC, data, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
        output.putInt("Folia", folia)
        output.putInt("FoliaCollectionCooldown", foliaCollectionCooldown)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }


    var folia = 0
    private var foliaCollectionCooldown = 0

    override fun serverTick(level: Level, pos: BlockPos, state: BlockState) {
        super.serverTick(level, pos, state)
        if (foliaCollectionCooldown > 0) {
            foliaCollectionCooldown--
        } else {
            if (folia < card.collectingFolia) {
                foliaCollectionCooldown = 200
                collectFolia()
            }
        }
    }

    private fun collectFolia() {
        val level = level ?: return

        // フォリアの導線ブロックを最大200個辿るのだ～🌱
        val conductors = blockVisitor(listOf(worldPosition), maxCount = 200, neighborType = NeighborType.VERTICES) { _, _, toBlockPos ->
            level.getBlockState(toBlockPos) isIn FOLIA_CONDUCTORS_BLOCK_TAG
        }.map { it.second }.toList()

        // 最大距離6までの葉をすべて探す
        var changed = false
        run finished@{
            blockVisitor(conductors, visitOrigins = false, maxDistance = 6) { _, _, toBlockPos ->
                level.getBlockState(toBlockPos) isIn TreeBlockCard.LEAVES.block()
            }.forEach { (_, blockPos) ->
                val blockState = level.getBlockState(blockPos)
                if (blockState[ChargeableLeavesBlock.CHARGED]) {
                    folia += 1000
                    changed = true
                    level.setBlock(blockPos, blockState.with(ChargeableLeavesBlock.CHARGED, false), Block.UPDATE_CLIENTS)
                    if (folia >= card.maxFolia) return@finished
                }
            }
        }
        if (changed) setChanged()

    }


    override val doMovePosition get() = blockState[FairyFactoryBlock.STATUS].doMovePosition

    override fun renderRotated(renderingProxy: RenderingProxy, tickDelta: Float, light: Int, overlay: Int) {
        super.renderRotated(renderingProxy, tickDelta, light, overlay)
        if (blockState[FairyFactoryBlock.STATUS].isLit) {
            renderingProxy.renderCutoutBlock(FairyBuildingModelCard.LANTERN.identifier, null, 1.0F, 1.0F, 1.0F, (light and 0x0000FF) or 0xF00000, overlay)
        } else {
            renderingProxy.renderCutoutBlock(FairyBuildingModelCard.LANTERN_OFF.identifier, null, 1.0F, 1.0F, 1.0F, light, overlay)
        }
    }

}

open class FairyFactoryScreenHandler(card: FairyFactoryCard<*, *, *>, arguments: Arguments) : FairyBuildingScreenHandler(card, arguments) {
    var folia by Property(FairyFactoryCard.FOLIA_PROPERTY)
}
