package miragefairy2024.mod.machine

// MIGRATION2612_0 ----- DELETE START ----- //
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.ModContext
import miragefairy2024.lib.HorizontalFacingMachineBlock
import miragefairy2024.lib.MachineBlockEntity
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.fairybuilding.FairyBuildingCard
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.EMPTY_ITEM_STACK
import miragefairy2024.util.INVENTORY_ITEMS_CODEC
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.mergeInventory
import miragefairy2024.util.normal
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.read
import miragefairy2024.util.readInventoryItems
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
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.writeInventory
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.writeInventoryItems
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE END ----- //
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

    fun match(level: Level, inventory: SimpleMachineRecipeInput) = level.recipeManager.getRecipeFor(recipeType, inventory, level).getOrNull()

    context(_: ModContext)
    override fun init() {
        super.init()

        item.registerItemGroup(mirageFairy2024ItemGroupCard.itemGroupKey)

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

    // MIGRATION2612_0 ----- DELETE START ----- //
    private class Data(var craftingItems: List<CompoundTag>, var waitingItems: List<CompoundTag>, var progressMax: Int, var progress: Int) {
        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    INVENTORY_ITEMS_CODEC.codec().fieldOf("CraftingInventory").orElse(emptyList()).forGetter { it.craftingItems },
                    INVENTORY_ITEMS_CODEC.codec().fieldOf("WaitingInventory").orElse(emptyList()).forGetter { it.waitingItems },
                    Codec.INT.fieldOf("ProgressMax").orElse(0).forGetter { it.progressMax },
                    Codec.INT.fieldOf("Progress").orElse(0).forGetter { it.progress },
                ).apply(instance, ::Data)
            }
        }
    }

    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = nbt.read(Data.CODEC, registries)
        val loadedCraftingInventory = MutableList(craftingInventory.size) { EMPTY_ITEM_STACK }
        loadedCraftingInventory.readInventoryItems(data.craftingItems, registries)
        val loadedWaitingInventory = MutableList(waitingInventory.size) { EMPTY_ITEM_STACK }
        loadedWaitingInventory.readInventoryItems(data.waitingItems, registries)
        loadedCraftingInventory.forEachIndexed { index, itemStack ->
            craftingInventory[index] = itemStack
        }
        loadedWaitingInventory.forEachIndexed { index, itemStack ->
            waitingInventory[index] = itemStack
        }
        progressMax = data.progressMax
        progress = data.progress
    }

    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
        val data = Data(craftingInventory.writeInventoryItems(registries), waitingInventory.writeInventoryItems(registries), progressMax, progress)
        nbt.store(Data.CODEC, data, registries)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        fun readQueue(key: String, destination: MutableList<ItemStack>) {
            destination.clear()
            input.childOrEmpty(key).childrenListOrEmpty("Items").forEach { item ->
                val stack = item.read(ItemStack.MAP_CODEC).getOrNull()
                if (stack != null) destination += stack
            }
        }
        readQueue("CraftingInventory", craftingInventory)
        readQueue("WaitingInventory", waitingInventory)
        progressMax = input.getIntOr("ProgressMax", 0)
        progress = input.getIntOr("Progress", 0)
    }

    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
        craftingInventory.writeInventory(output.child("CraftingInventory"))
        waitingInventory.writeInventory(output.child("WaitingInventory"))
        output.putInt("ProgressMax", progressMax)
        output.putInt("Progress", progress)
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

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

    fun checkRecipe(level: Level): (() -> Unit)? {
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

    open fun onRecipeCheck(level: Level, pos: BlockPos, state: BlockState, listeners: MutableList<() -> Unit>): Boolean {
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
            if (!onRecipeCheck(level, pos, state, listeners)) return@run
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
