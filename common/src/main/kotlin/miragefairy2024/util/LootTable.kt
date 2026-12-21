package miragefairy2024.util

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem
import net.minecraft.world.level.storage.loot.entries.EntryGroup
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer
import net.minecraft.world.level.storage.loot.entries.SequentialEntry
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
/* MIGRATION2612_0 +++++ ADD START +++++ //
import kotlin.jvm.optionals.getOrNull
// MIGRATION2612_0 +++++ ADD END +++++ */

inline fun <T> T.apply2(block: T.() -> Unit) = this.apply(block)


@Suppress("FunctionName")
fun LootTable(vararg pools: LootPool.Builder, initializer: LootTable.Builder.() -> Unit = {}): LootTable.Builder = LootTable.lootTable().apply2 {
    pools.forEach {
        this.withPool(it)
    }
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun LootPool(vararg entries: LootPoolEntryContainer.Builder<*>, initializer: LootPool.Builder.() -> Unit = {}): LootPool.Builder = LootPool.lootPool().apply2 {
    entries.forEach {
        this.add(it)
    }
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun EmptyLootPoolEntry(initializer: LootPoolSingletonContainer.Builder<*>.() -> Unit = {}): LootPoolSingletonContainer.Builder<*> = EmptyLootItem.emptyItem().apply2 {
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun ItemLootPoolEntry(item: Item, initializer: LootPoolSingletonContainer.Builder<*>.() -> Unit = {}): LootPoolSingletonContainer.Builder<*> = LootItem.lootTableItem(item).apply2 {
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun AlternativeLootPoolEntry(vararg children: LootPoolEntryContainer.Builder<*>, initializer: AlternativesEntry.Builder.() -> Unit = {}): AlternativesEntry.Builder = AlternativesEntry.alternatives(*children).apply2 {
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun GroupLootPoolEntry(vararg children: LootPoolEntryContainer.Builder<*>, initializer: EntryGroup.Builder.() -> Unit = {}): EntryGroup.Builder = EntryGroup.list(*children).apply2 {
    initializer.invoke(this)
}

@Suppress("FunctionName")
fun SequenceLootPoolEntry(vararg children: LootPoolEntryContainer.Builder<*>, initializer: SequentialEntry.Builder.() -> Unit = {}): SequentialEntry.Builder = SequentialEntry.sequential(*children).apply2 {
    initializer.invoke(this)
}


interface LootTableModification {
    fun withPool(pool: LootPool.Builder)
    fun addToPools(entry: LootPoolEntryContainer.Builder<*>)
}

interface BlockLootGeneration {
    fun hasSilkTouch(): LootItemCondition.Builder
    fun doesNotHaveSilkTouch(): LootItemCondition.Builder
    fun doesNotHaveShearsOrSilkTouch(): LootItemCondition.Builder
    fun add(block: Block, builder: LootTable.Builder)
    fun createSingleItemTable(item: ItemLike): LootTable.Builder
    fun createSilkTouchOnlyTable(item: ItemLike): LootTable.Builder
    fun createSilkTouchDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder
    fun createShearsDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder
    fun createSlabItemTable(block: Block): LootTable.Builder
    fun createDoorTable(doorBlock: Block): LootTable.Builder
    fun createGrassDrops(block: Block): LootTable.Builder
    fun createLeavesDrops(leavesBlock: Block, saplingBlock: Block, vararg chances: Float): LootTable.Builder
    fun <T> createSinglePropConditionTable(block: Block, property: Property<T>, value: T): LootTable.Builder where T : Comparable<T>, T : StringRepresentable
    fun <T : FunctionUserBuilder<T>> applyExplosionDecay(item: ItemLike, functionBuilder: FunctionUserBuilder<T>): T
    fun <T : ConditionUserBuilder<T>> applyExplosionCondition(item: ItemLike, conditionBuilder: ConditionUserBuilder<T>): T
}

context(_: ModContext)
fun (() -> Block).registerLootTableGeneration(initializer: (BlockLootGeneration, HolderLookup.Provider) -> LootTable.Builder) = DataGenerationEvents.onGenerateBlockLootTable { it, registries ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    it.add(this(), initializer(it, registries).setRandomSequence(this().lootTable.location()))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val block = this()
    val lootTable = block.lootTable.getOrNull() ?: return@onGenerateBlockLootTable
    it.add(block, initializer(it, registries).setRandomSequence(lootTable.identifier()))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun (() -> Block).registerDefaultLootTableGeneration() = this.registerLootTableGeneration { it, _ ->
    it.createSingleItemTable(this())
}

context(_: ModContext)
fun registerChestLootTableGeneration(lootTableId: ResourceKey<LootTable>, initializer: (HolderLookup.Provider) -> LootTable.Builder) = DataGenerationEvents.onGenerateChestLootTable { it, registries ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.location()))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.identifier()))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun registerArchaeologyLootTableGeneration(lootTableId: ResourceKey<LootTable>, initializer: (HolderLookup.Provider) -> LootTable.Builder) = DataGenerationEvents.onGenerateArchaeologyLootTable { it, registries ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.location()))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.identifier()))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun (() -> EntityType<*>).registerLootTableGeneration(initializer: (HolderLookup.Provider) -> LootTable.Builder) = DataGenerationEvents.onGenerateEntityLootTable { it, registries ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    it(this(), initializer(registries).setRandomSequence(this().defaultLootTable.location()))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    it(this(), initializer(registries).setRandomSequence(this().defaultLootTable.orElseThrow().identifier()))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

context(_: ModContext)
fun registerAdvancementRewardLootTableGeneration(lootTableId: ResourceKey<LootTable>, initializer: (HolderLookup.Provider) -> LootTable.Builder) = DataGenerationEvents.onGenerateAdvancementRewardLootTable { it, registries ->
    // MIGRATION2612_0 ----- DELETE START ----- //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.location()))
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    it(lootTableId, initializer(registries).setRandomSequence(lootTableId.identifier()))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

enum class FortuneEffect {
    IGNORE,
    ORE,
    UNIFORM,
}

context(_: ModContext)
fun (() -> Block).registerOreLootTableGeneration(drop: () -> Item, additionalCount: ClosedFloatingPointRange<Float>? = null, fortuneEffect: FortuneEffect = FortuneEffect.ORE) = this.registerLootTableGeneration { it, registries ->
    it.createSilkTouchDispatchTable(this(), it.applyExplosionDecay(this(), ItemLootPoolEntry(drop()) {
        if (additionalCount != null) apply(SetItemCountFunction.setCount(UniformGenerator.between(additionalCount.start, additionalCount.endInclusive)))
        when (fortuneEffect) {
            FortuneEffect.IGNORE -> Unit
            FortuneEffect.ORE -> apply(ApplyBonusCount.addOreBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE]))
            FortuneEffect.UNIFORM -> apply(ApplyBonusCount.addUniformBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE]))
        }
    }))
}
