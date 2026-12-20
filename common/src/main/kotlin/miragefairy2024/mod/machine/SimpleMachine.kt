package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.ModContext
import miragefairy2024.lib.HorizontalFacingMachineBlock
import miragefairy2024.lib.MachineBlockEntity
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.fairybuilding.FairyBuildingCard
import miragefairy2024.util.ItemStacks
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.mergeInventory
import miragefairy2024.util.normal
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.read
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerVariantsBlockStateGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.store
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.times
import miragefairy2024.util.toInventoryDelegate
import miragefairy2024.util.withHorizontalRotation
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Containers
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.BlockState
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import kotlin.jvm.optionals.getOrNull

abstract class SimpleMachineCard<B : SimpleMachineBlock, E : SimpleMachineBlockEntity<E>, H : SimpleMachineScreenHandler, R : SimpleMachineRecipe> : MachineCard<B, E, H>() {
    companion object {
        val PROGRESS_PROPERTY = FairyBuildingCard.PropertyConfiguration<SimpleMachineBlockEntity<*>>({ progress }, { progress = it })
        val PROGRESS_MAX_PROPERTY = FairyBuildingCard.PropertyConfiguration<SimpleMachineBlockEntity<*>>({ progressMax }, { progressMax = it })
    }

    open class SlotConfiguration(
        override val x: Int,
        override val y: Int,
        private val insertDirections: Set<Direction> = setOf(),
        private val extractDirections: Set<Direction> = setOf(),
    ) : MachineBlockEntity.InventorySlotConfiguration, MachineScreenHandler.GuiSlotConfiguration {
        override fun isValid(itemStack: ItemStack, level: Level) = true
        override fun getTooltip() = null
        override fun canInsert(direction: Direction) = direction in insertDirections
        override fun canExtract(direction: Direction) = direction in extractDirections
        override val isObservable = false
        override val dropItem = true
    }

    abstract val inputSlots: List<SlotConfiguration>
    abstract val outputSlots: List<SlotConfiguration>
    abstract val slots: List<SlotConfiguration>

    open val properties: List<MachineScreenHandler.PropertyConfiguration<E>> = listOf(PROGRESS_PROPERTY, PROGRESS_MAX_PROPERTY)

    abstract val recipeType: RecipeType<R>

    // MIGRATION2612_0 ----- DELETE START ----- //
    fun match(level: ServerLevel, inventory: SimpleMachineRecipeInput) = level.recipeManager.getRecipeFor(recipeType, inventory, level).getOrNull()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun match(level: ServerLevel, inventory: SimpleMachineRecipeInput) = level.recipeAccess().getRecipeFor(recipeType, inventory, level).getOrNull()
    // MIGRATION2612_0 +++++ ADD END +++++ */

    context(_: ModContext)
    override fun init() {
        super.init()

        item.registerItemGroup(mirageFairy2024ItemGroupCard)

        registerBlockStateGeneration()

        registerBlockLootTableGeneration()

        inventorySlotConfigurations += slots
        guiSlotConfigurations += slots
        propertyConfigurations += properties

    }

    context(_: ModContext)
    open fun registerBlockStateGeneration() {
        block.registerVariantsBlockStateGeneration { normal("block/" * block().getIdentifier()).withHorizontalRotation(HorizontalDirectionalBlock.FACING) }
    }

    context(_: ModContext)
    open fun registerBlockLootTableGeneration() {
        block.registerDefaultLootTableGeneration()
    }
}

abstract class SimpleMachineBlock(card: SimpleMachineCard<*, *, *, *>) : HorizontalFacingMachineBlock(card)

abstract class SimpleMachineBlockEntity<E : SimpleMachineBlockEntity<E>>(private val card: SimpleMachineCard<*, E, *, *>, pos: BlockPos, state: BlockState) : MachineBlockEntity<E>(card, pos, state) {

    private class Data {
        var craftingInventory = ItemStacks.EMPTY
        var waitingInventory = ItemStacks.EMPTY
        var progressMax = 0
        var progress = 0

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    ItemStacks.INVENTORY_CODEC.fieldOf("CraftingInventory").orElse(ItemStacks.EMPTY).forGetter { it.craftingInventory },
                    ItemStacks.INVENTORY_CODEC.fieldOf("WaitingInventory").orElse(ItemStacks.EMPTY).forGetter { it.waitingInventory },
                    Codec.INT.fieldOf("ProgressMax").orElse(0).forGetter { it.progressMax },
                    Codec.INT.fieldOf("Progress").orElse(0).forGetter { it.progress },
                ).apply(instance) { craftingInventory, waitingInventory, progressMax, progress ->
                    val data = Data()
                    data.craftingInventory = craftingInventory
                    data.waitingInventory = waitingInventory
                    data.progressMax = progressMax
                    data.progress = progress
                    data
                }
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = nbt.read(Data.CODEC, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        val data: Data = input.read(Data.CODEC).orElseGet(::Data)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        craftingInventory.clear()
        craftingInventory += data.craftingInventory.itemStacks
        waitingInventory.clear()
        waitingInventory += data.waitingInventory.itemStacks
        progressMax = data.progressMax
        progress = data.progress
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val data = Data()
        data.craftingInventory = ItemStacks(craftingInventory)
        data.waitingInventory = ItemStacks(waitingInventory)
        data.progressMax = progressMax
        data.progress = progress
        // MIGRATION2612_0 ----- DELETE START ----- //
        nbt.store(Data.CODEC, data, registries)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        output.store(Data.CODEC, data)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun setChanged() {
        super.setChanged()
        shouldUpdateRecipe = true
        shouldUpdateWaiting = true
    }

    override fun getActualSide(side: Direction) = HorizontalFacingMachineBlock.getActualSide(blockState, side)

    val craftingInventory = mutableListOf<ItemStack>()
    val waitingInventory = mutableListOf<ItemStack>()

    override fun clearContent() {
        super.clearContent()
        craftingInventory.clear()
        waitingInventory.clear()
    }

    override fun dropItems() {
        super.dropItems()
        val level = level ?: return
        craftingInventory.forEach {
            Containers.dropItemStack(level, worldPosition.x.toDouble(), worldPosition.y.toDouble(), worldPosition.z.toDouble(), it)
        }
    }

    var shouldUpdateRecipe = true
    var shouldUpdateWaiting = true
    var progressMax = 0
    var progress = 0

    fun checkRecipe(level: ServerLevel): (() -> Unit)? {
        if (!shouldUpdateRecipe) return null
        shouldUpdateRecipe = false

        val inventory = SimpleMachineRecipeInput(card.inputSlots.map { this[card.inventorySlotIndexTable[it]!!] })

        val recipeHolder = card.match(level, inventory) ?: return null
        val recipe = recipeHolder.value()
        val matchResult = recipe.match(inventory) ?: return null

        return {
            val craftResult = matchResult.craft(level.random, false)
            craftingInventory += craftResult.extractedItemStacks
            recipe.outputs.forEach {
                waitingInventory += it.copy()
            }
            waitingInventory += craftResult.remainingItemStacks
            progressMax = recipe.duration
            setChanged()
        }
    }

    open fun onRecipeCheck(level: ServerLevel, pos: BlockPos, state: BlockState, listeners: MutableList<() -> Unit>): Boolean {
        listeners += checkRecipe(level) ?: return false
        return true
    }

    open fun onCraftingTick(level: Level, pos: BlockPos, state: BlockState, listeners: MutableList<() -> Unit>): Boolean {
        return true
    }

    open fun onPostServerTick(level: Level, pos: BlockPos, state: BlockState) {

    }

    override fun serverTick(level: Level, pos: BlockPos, state: BlockState) {
        super.serverTick(level, pos, state)

        // クラフトが開始されていなければ、開始を試みる
        if (progressMax == 0) run {
            val listeners = mutableListOf<() -> Unit>()
            if (!onRecipeCheck(level as ServerLevel, pos, state, listeners)) return@run
            listeners.forEach {
                it()
            }
        }

        // クラフトが開始されていれば、クラフトの進行を試みる
        if (progressMax > 0) {

            // クラフトが完了していなければ、プログレスの進行を試みる
            if (progress < progressMax) run success@{
                run fail@{
                    val listeners = mutableListOf<() -> Unit>()
                    if (!onCraftingTick(level, pos, state, listeners)) return@fail
                    listeners.forEach {
                        it()
                    }

                    progress++
                    setChanged()
                    return@success
                }

                progress = 0
                setChanged()
            }

            // プログレスが完了していれば、クラフトの完了を試みる
            if (progress >= progressMax) {
                if (shouldUpdateWaiting) {
                    shouldUpdateWaiting = false

                    val result = mergeInventory(
                        waitingInventory.toInventoryDelegate(),
                        this.toInventoryDelegate(),
                        destIndices = card.outputSlots.map { card.inventorySlotIndexTable[it]!! },
                    )
                    if (result.movementTimes > 0) setChanged()
                    if (result.completed) {
                        progress = 0
                        progressMax = 0
                        craftingInventory.clear()
                        waitingInventory.clear() // mergeInventory は空のスロットを残すから、消さないとメモリリークになっちゃうのだぁ…🌧️
                        setChanged()
                    }

                }
            }

        }

        onPostServerTick(level, pos, state)

    }
}

// TODO レシピブック対応
open class SimpleMachineScreenHandler(card: SimpleMachineCard<*, *, *, *>, arguments: Arguments) : MachineScreenHandler(card, arguments) {
    var progress by Property(SimpleMachineCard.PROGRESS_PROPERTY)
    var progressMax by Property(SimpleMachineCard.PROGRESS_MAX_PROPERTY)
}
