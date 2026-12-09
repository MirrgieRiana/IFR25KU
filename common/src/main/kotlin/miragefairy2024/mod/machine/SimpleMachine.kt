package miragefairy2024.mod.machine

import miragefairy2024.ModContext
import miragefairy2024.lib.HorizontalFacingMachineBlock
import miragefairy2024.lib.MachineBlockEntity
import miragefairy2024.lib.MachineCard
import miragefairy2024.lib.MachineScreenHandler
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.fairybuilding.FairyBuildingCard
import miragefairy2024.util.compound
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.int
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.list
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.mergeInventory
import miragefairy2024.util.normal
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.times
import miragefairy2024.util.toInventoryDelegate
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.toItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.withHorizontalRotation
import miragefairy2024.util.wrapper
import miragefairy2024.util.writeToNbt
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Containers
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.BlockState
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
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

    private class Data {
        var craftingInventory = mutableListOf<ItemStack>()
        var waitingInventory = mutableListOf<ItemStack>()
        var progressMax = 0
        var progress = 0
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        fun readQueue(key: String, destination: MutableList<ItemStack>) {
            destination.clear()
            nbt.wrapper[key].compound.get()?.wrapper?.get("Items")?.list?.get()?.forEach { item ->
                val stack = item.wrapper.compound.get()?.toItemStack(registries)
                if (stack != null) destination += stack
            }
        }
        readQueue("CraftingInventory", craftingInventory)
        readQueue("WaitingInventory", waitingInventory)
        progressMax = nbt.wrapper["ProgressMax"].int.get() ?: 0
        progress = nbt.wrapper["Progress"].int.get() ?: 0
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
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
        val data = Data()
        data.craftingInventory = craftingInventory
        data.waitingInventory = waitingInventory
        data.progressMax = progressMax
        data.progress = progress
        nbt.wrapper["CraftingInventory"].compound.set(data.craftingInventory.writeToNbt(registries))
        nbt.wrapper["WaitingInventory"].compound.set(data.waitingInventory.writeToNbt(registries))
        nbt.wrapper["ProgressMax"].int.set(data.progressMax)
        nbt.wrapper["Progress"].int.set(data.progress)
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
