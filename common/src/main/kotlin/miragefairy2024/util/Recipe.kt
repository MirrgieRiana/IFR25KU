package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import com.mojang.serialization.codecs.RecordCodecBuilder
// MIGRATION2612_0 +++++ ADD END +++++ */
import dev.architectury.registry.fuel.FuelRegistry
import miragefairy2024.DataGenerationEvents
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.mod.recipeGroupRegistry
import miragefairy2024.platformProxy
import mirrg.kotlin.gson.hydrogen.jsonElement
import mirrg.kotlin.gson.hydrogen.jsonObject
import net.fabricmc.fabric.api.loot.v3.LootTableEvents
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.advancements.critereon.EnchantmentPredicate
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate as EnchantmentsPredicate
import net.minecraft.advancements.critereon.ItemPredicate
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.advancements.criterion.DataComponentMatchers
import net.minecraft.advancements.criterion.EnchantmentPredicate
import net.minecraft.advancements.criterion.InventoryChangeTrigger
import net.minecraft.advancements.criterion.ItemPredicate
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.advancements.critereon.ItemSubPredicates
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.MinMaxBounds
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.advancements.criterion.LocationPredicate
import net.minecraft.advancements.criterion.MinMaxBounds
import net.minecraft.core.HolderGetter
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.NonNullList
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.component.predicates.DataComponentPredicates
import net.minecraft.core.component.predicates.EnchantmentsPredicate
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.data.recipes.ShapelessRecipeBuilder
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.data.recipes.SingleItemRecipeBuilder
import net.minecraft.data.recipes.SpecialRecipeBuilder
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.CookingBookCategory
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.CraftingRecipe
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.Ingredient
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.crafting.RecipeSerializer
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LocationCheck
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import net.minecraft.world.level.storage.loot.predicates.MatchTool
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator

// Crafting

fun <T : RecipeBuilder> T.criterion(item: Item) = this.also { it.unlockedBy("has_${item.getIdentifier().path}", InventoryChangeTrigger.TriggerInstance.hasItems(item)) }
// MIGRATION2612_0 ----- DELETE START ----- //
fun <T : RecipeBuilder> T.criterion(tagKey: TagKey<Item>) = this.also { it.unlockedBy("has_${tagKey.location().path}", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tagKey))) }
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun <T : RecipeBuilder> T.criterion(tagKey: TagKey<Item>, items: HolderGetter<Item>) = this.also { it.unlockedBy("has_${tagKey.location.path}", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items, tagKey))) }
// MIGRATION2612_0 +++++ ADD END +++++ */
fun <T : RecipeBuilder> T.group(item: Item) = this.also { it.group(recipeGroupRegistry[item] ?: "${item.getIdentifier()}") }

class RecipeGenerationSettings<T> {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val listeners = mutableListOf<(T) -> Unit>()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val listeners = mutableListOf<(T, HolderGetter<Item>) -> Unit>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val idModifiers = mutableListOf<(Identifier) -> Identifier>()
    var recipeCategory = RecipeCategory.MISC
    var noGroup = false
}

@JvmName("onItem")
infix fun <T : RecipeBuilder> RecipeGenerationSettings<T>.on(item: () -> Item) = this.apply {
    // MIGRATION2612_0 ----- DELETE START ----- //
    this.listeners += { it.criterion(item()) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    this.listeners += { recipe, _ -> recipe.criterion(item()) }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

@JvmName("onTag")
infix fun <T : RecipeBuilder> RecipeGenerationSettings<T>.on(tag: TagKey<Item>) = this.apply {
    // MIGRATION2612_0 ----- DELETE START ----- //
    this.listeners += { it.criterion(tag) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    this.listeners += { recipe, items -> recipe.criterion(tag, items) }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

infix fun <T> RecipeGenerationSettings<T>.modId(modId: String) = this.apply {
    this.idModifiers += { identifierOf(modId, it.path) }
}

@JvmName("fromItem")
infix fun <T> RecipeGenerationSettings<T>.from(item: () -> Item) = this.apply {
    this.idModifiers += { it * "_from_" * item().getIdentifier().path }
}

@JvmName("fromTag")
infix fun <T> RecipeGenerationSettings<T>.from(tag: TagKey<Item>) = this.apply {
    this.idModifiers += { it * "_from_" * tag.location.path }
}

fun <T> RecipeGenerationSettings<T>.noGroup(noGroup: Boolean = true) = this.apply {
    this.noGroup = noGroup
}

infix fun <T> RecipeGenerationSettings<T>.using(string: String) = this.apply {
    this.idModifiers += { it * "_by_" * string }
}

infix fun <T> RecipeGenerationSettings<T>.path(string: String) = this.apply {
    this.idModifiers += { string * ("/" * it) }
}

context(_: ModContext)
fun <T : RecipeBuilder> registerRecipeGeneration(
    // MIGRATION2612_0 ----- DELETE START ----- //
    creator: (RecipeCategory, Item, Int) -> T,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    creator: (HolderGetter<Item>, RecipeCategory, Item, Int) -> T,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    item: () -> Item,
    count: Int = 1,
    block: T.() -> Unit = {},
): RecipeGenerationSettings<T> {
    val settings = RecipeGenerationSettings<T>()
    // MIGRATION2612_0 ----- DELETE START ----- //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, _, _ ->
        val builder = creator(settings.recipeCategory, item(), count)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, registries, _ ->
        val builder = creator(registries.lookupOrThrow(Registries.ITEM), settings.recipeCategory, item(), count)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        settings.listeners.forEach { listener ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            listener(builder)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            listener(builder, registries.lookupOrThrow(Registries.ITEM))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        if (!settings.noGroup) builder.group(item())
        block(builder)
        val identifier = settings.idModifiers.fold(item().getIdentifier()) { id, idModifier -> idModifier(id) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.save(recipeOutput, identifier)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.save(recipeOutput, Registries.RECIPE with identifier)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    return settings
}

context(_: ModContext)
fun registerShapedRecipeGeneration(
    item: () -> Item,
    count: Int = 1,
    block: ShapedRecipeBuilder.() -> Unit = {},
): RecipeGenerationSettings<ShapedRecipeBuilder> = registerRecipeGeneration(ShapedRecipeBuilder::shaped, item, count, block)

context(_: ModContext)
fun registerShapelessRecipeGeneration(
    item: () -> Item,
    count: Int = 1,
    block: ShapelessRecipeBuilder.() -> Unit = {},
): RecipeGenerationSettings<ShapelessRecipeBuilder> = registerRecipeGeneration(ShapelessRecipeBuilder::shapeless, item, count, block)

context(_: ModContext)
fun registerSmeltingRecipeGeneration(
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    cookingBookCategory: CookingBookCategory,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    input: () -> Item,
    output: () -> Item,
    experience: Double = 0.0,
    cookingTime: Int = 200,
    block: SimpleCookingRecipeBuilder.() -> Unit = {},
): RecipeGenerationSettings<SimpleCookingRecipeBuilder> {
    val settings = RecipeGenerationSettings<SimpleCookingRecipeBuilder>()
    // MIGRATION2612_0 ----- DELETE START ----- //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, _, _ ->
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, registries, _ ->
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        val builder = SimpleCookingRecipeBuilder.smelting(input().toIngredient(), RecipeCategory.MISC, output(), experience.toFloat(), cookingTime)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val builder = SimpleCookingRecipeBuilder.smelting(input().toIngredient(), RecipeCategory.MISC, cookingBookCategory, output(), experience.toFloat(), cookingTime)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.group(output())
        settings.listeners.forEach { listener ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            listener(builder)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            listener(builder, registries.lookupOrThrow(Registries.ITEM))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        block(builder)
        val identifier = settings.idModifiers.fold(output().getIdentifier()) { id, idModifier -> idModifier(id) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.save(recipeOutput, identifier)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.save(recipeOutput, Registries.RECIPE with identifier)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    return settings
}

context(_: ModContext)
fun registerBlastingRecipeGeneration(
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    cookingBookCategory: CookingBookCategory,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    input: () -> Item,
    output: () -> Item,
    experience: Double = 0.0,
    cookingTime: Int = 100,
    block: SimpleCookingRecipeBuilder.() -> Unit = {},
): RecipeGenerationSettings<SimpleCookingRecipeBuilder> {
    val settings = RecipeGenerationSettings<SimpleCookingRecipeBuilder>()
    // MIGRATION2612_0 ----- DELETE START ----- //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, _, _ ->
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    DataGenerationEvents.onGenerateRecipe { recipeOutput, registries, _ ->
    // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        val builder = SimpleCookingRecipeBuilder.blasting(input().toIngredient(), RecipeCategory.MISC, output(), experience.toFloat(), cookingTime)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val builder = SimpleCookingRecipeBuilder.blasting(input().toIngredient(), RecipeCategory.MISC, cookingBookCategory, output(), experience.toFloat(), cookingTime)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.group(output())
        settings.listeners.forEach { listener ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            listener(builder)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            listener(builder, registries.lookupOrThrow(Registries.ITEM))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        block(builder)
        val identifier = settings.idModifiers.fold(output().getIdentifier() * "_from_blasting") { id, idModifier -> idModifier(id) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.save(recipeOutput, identifier)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.save(recipeOutput, Registries.RECIPE with identifier)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    return settings
}


// Special Recipe

context(_: ModContext)
fun registerSpecialRecipe(
    path: String,
    // MIGRATION2612_0 ----- DELETE START ----- //
    @Suppress("unused") vararg dummy: Void,
    minSlots: Int? = null,
    minHeight: Int? = null,
    minWidth: Int? = null,
    // MIGRATION2612_0 ----- DELETE END ----- //
    matcher: (CraftingInput) -> SpecialRecipeResult?,
) {
    val identifier = MirageFairy2024.identifier(path)
    lateinit var serializer: RecipeSerializer<out CustomRecipe>

    // MIGRATION2612_0 ----- DELETE START ----- //
    class SpecialCraftingRecipeImpl(category: CraftingBookCategory) : CustomRecipe(category) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    class SpecialCraftingRecipeImpl(private val category: CraftingBookCategory) : CustomRecipe() {
        override fun category() = category
    // MIGRATION2612_0 +++++ ADD END +++++ */
        override fun matches(input: CraftingInput, level: Level) = matcher(input) != null
        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun assemble(input: CraftingInput, registries: HolderLookup.Provider) = matcher(input)?.craft() ?: EMPTY_ITEM_STACK
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun assemble(input: CraftingInput) = matcher(input)?.craft() ?: EMPTY_ITEM_STACK
        // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun getRemainingItems(input: CraftingInput) = matcher(input)?.getRemainder() ?: getDefaultRemainingItems(input) // interfaceのsuperを呼び出そうとするとNoSuchMethodErrorになる
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun getRemainingItems(input: CraftingInput) = matcher(input)?.getRemainder() ?: CraftingRecipe.defaultCraftingReminder(input)
        // MIGRATION2612_0 +++++ ADD END +++++ */

        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun canCraftInDimensions(width: Int, height: Int): Boolean {
            if (minSlots != null && width * height < minSlots) return false
            if (minWidth != null && width < minWidth) return false
            if (minHeight != null && height < minHeight) return false
            return true
        }
        // MIGRATION2612_0 ----- DELETE END ----- //

        override fun getSerializer() = serializer
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    serializer = SimpleCraftingRecipeSerializer(::SpecialCraftingRecipeImpl)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    serializer = RecipeSerializer(
        RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter { it.category() },
            ).apply(instance, ::SpecialCraftingRecipeImpl)
        },
        StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC,
            { it.category() },
            ::SpecialCraftingRecipeImpl,
        ),
    )
    // MIGRATION2612_0 +++++ ADD END +++++ */
    Registration(BuiltInRegistries.RECIPE_SERIALIZER, identifier) { serializer }.register()
    DataGenerationEvents.onGenerateRecipe { recipeOutput, _, _ ->
        SpecialRecipeBuilder.special { SpecialCraftingRecipeImpl(CraftingBookCategory.MISC) }.save(recipeOutput, identifier.string)
    }
}

// MIGRATION2612_0 ----- DELETE START ----- //
private fun <T : RecipeInput> getDefaultRemainingItems(input: T): NonNullList<ItemStack> {
    val recipe = object : Recipe<T> {
        override fun matches(input: T, level: Level): Boolean = throw AssertionError()
        override fun assemble(input: T, registries: HolderLookup.Provider): ItemStack? = throw AssertionError()
        override fun canCraftInDimensions(width: Int, height: Int): Boolean = throw AssertionError()
        override fun getResultItem(registries: HolderLookup.Provider): ItemStack? = throw AssertionError()
        override fun getSerializer(): RecipeSerializer<*> = throw AssertionError()
        override fun getType(): RecipeType<*> = throw AssertionError()
    }
    return recipe.getRemainingItems(input)
}

// MIGRATION2612_0 ----- DELETE END ----- //
interface SpecialRecipeResult {
    fun craft(): ItemStack
    fun getRemainder(): NonNullList<ItemStack>? = null
}

fun MutableList<ItemStack>.pull(predicate: (ItemStack) -> Boolean): ItemStack? {
    val index = this.indexOfFirst { predicate(it) }
    if (index == -1) return null
    return this.removeAt(index)
}


// Others

context(_: ModContext)
fun registerCompressionRecipeGeneration(
    lowerItem: () -> Item,
    // MIGRATION2612_0 ----- DELETE START ----- //
    lowerIngredient: () -> Ingredient,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    lowerIngredient: (HolderGetter<Item>) -> Ingredient,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    higherItem: () -> Item,
    // MIGRATION2612_0 ----- DELETE START ----- //
    higherIngredient: () -> Ingredient,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    higherIngredient: (HolderGetter<Item>) -> Ingredient,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    count: Int = 9,
    noGroup: Boolean = false,
) {
    // MIGRATION2612_0 ----- DELETE START ----- //
    registerShapelessRecipeGeneration(higherItem, count = 1) {
        repeat(count) {
            requires(lowerIngredient())
        }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerShapelessRecipeGeneration(higherItem, count = 1).also { settings ->
        settings.listeners += { builder, items ->
            repeat(count) {
                builder.requires(lowerIngredient(items))
            }
        }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }.noGroup(noGroup) on lowerItem from lowerItem
    // MIGRATION2612_0 ----- DELETE START ----- //
    registerShapelessRecipeGeneration(lowerItem, count = count) {
        requires(higherIngredient())
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    registerShapelessRecipeGeneration(lowerItem, count = count).also { settings ->
        settings.listeners += { builder, items ->
            builder.requires(higherIngredient(items))
        }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }.noGroup(noGroup) on higherItem from higherItem
}

context(_: ModContext)
fun (() -> Item).registerLootTableModification(lootTableIdGetter: () -> ResourceKey<LootTable>, block: (LootTable.Builder, HolderLookup.Provider) -> Unit) = ModEvents.onInitialize {
    val lootTableId = lootTableIdGetter()
    LootTableEvents.MODIFY.register { id, tableBuilder, source, registries ->
        if (source.isBuiltin) {
            if (id == lootTableId) {
                block(tableBuilder, registries)
            }
        }
    }
}

context(_: ModContext)
fun (() -> Item).registerGrassDrop(
    amount: Float = 1.0F,
    fortuneMultiplier: Int = 2,
    biome: (() -> ResourceKey<Biome>)? = null,
// MIGRATION2612_0 ----- DELETE START ----- //
) = this.registerLootTableModification({ Blocks.SHORT_GRASS.lootTable }) { tableBuilder, registries ->
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
) = this.registerLootTableModification({ Blocks.SHORT_GRASS.lootTable.orElseThrow() }) { tableBuilder, registries ->
// MIGRATION2612_0 +++++ ADD END +++++ */
    tableBuilder.apply2 {
        withPool(LootPool(AlternativeLootPoolEntry {
            otherwise(EmptyLootPoolEntry {
                // MIGRATION2612_0 ----- DELETE START ----- //
                `when`(MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS)))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                `when`(MatchTool.toolMatches(ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), Items.SHEARS)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
            })
            otherwise(ItemLootPoolEntry(this@registerGrassDrop()) {
                `when`(LootItemRandomChanceCondition.randomChance(0.125F * amount))
                if (biome != null) `when`(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(HolderSet.direct(registries[Registries.BIOME, biome()]))))
                apply(ApplyBonusCount.addUniformBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE], fortuneMultiplier))
                apply(ApplyExplosionDecay.explosionDecay())
            })
        }))
    }
}

context(_: ModContext)
fun (() -> Item).registerExtraOreDrop(
    oreBlock: Block,
    chance: Float = 1.0F,
    fortuneMultiplier: Int = 0,
// MIGRATION2612_0 ----- DELETE START ----- //
) = this.registerLootTableModification({ oreBlock.lootTable }) { tableBuilder, registries ->
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
) = this.registerLootTableModification({ oreBlock.lootTable.orElseThrow() }) { tableBuilder, registries ->
// MIGRATION2612_0 +++++ ADD END +++++ */
    tableBuilder.apply2 {
        withPool(LootPool(AlternativeLootPoolEntry {
            otherwise(EmptyLootPoolEntry {
                // MIGRATION2612_0 ----- DELETE START ----- //
                `when`(MatchTool.toolMatches(ItemPredicate.Builder.item().withSubPredicate(ItemSubPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(listOf(EnchantmentPredicate(registries[Registries.ENCHANTMENT, Enchantments.SILK_TOUCH], MinMaxBounds.Ints.atLeast(1)))))))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                val silkTouchPredicate = EnchantmentPredicate(registries[Registries.ENCHANTMENT, Enchantments.SILK_TOUCH], MinMaxBounds.Ints.atLeast(1))
                val components: DataComponentMatchers = DataComponentMatchers.Builder.components()
                    .partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(listOf(silkTouchPredicate)))
                    .build()
                `when`(MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(components)))
                // MIGRATION2612_0 +++++ ADD END +++++ */
            })
            otherwise(ItemLootPoolEntry(this@registerExtraOreDrop()) {
                if (chance < 1.0F) `when`(LootItemRandomChanceCondition.randomChance(chance))
                if (fortuneMultiplier > 0) apply(ApplyBonusCount.addUniformBonusCount(registries[Registries.ENCHANTMENT, Enchantments.FORTUNE], fortuneMultiplier))
                apply(ApplyExplosionDecay.explosionDecay())
            })
        }))
    }
}

context(_: ModContext)
fun (() -> Item).registerMobDrop(
    entityType: EntityType<*>,
    onlyKilledByPlayer: Boolean = false,
    dropRate: Pair<Float, Float>? = null,
    amount: NumberProvider? = null,
    fortuneFactor: NumberProvider? = null,
// MIGRATION2612_0 ----- DELETE START ----- //
) = this.registerLootTableModification({ entityType.defaultLootTable }) { tableBuilder, registries ->
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
) = this.registerLootTableModification({ entityType.defaultLootTable.orElseThrow() }) { tableBuilder, registries ->
// MIGRATION2612_0 +++++ ADD END +++++ */
    tableBuilder.apply2 {
        withPool(LootPool(ItemLootPoolEntry(this@registerMobDrop()) {
            if (amount != null) apply(SetItemCountFunction.setCount(amount, false))
            if (fortuneFactor != null) apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, fortuneFactor))
        }) {
            if (onlyKilledByPlayer) `when`(LootItemKilledByPlayerCondition.killedByPlayer())
            if (dropRate != null) `when`(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, dropRate.first, dropRate.second))
        })
    }
}

context(_: ModContext)
fun (() -> Item).registerSinglePoolChestLoot(
    lootTableIdGetter: () -> ResourceKey<LootTable>,
    weight: Int,
    count: IntRange? = null,
    block: LootPoolSingletonContainer.Builder<*>.() -> Unit = {},
) = this.registerLootTableModification(lootTableIdGetter) { tableBuilder, registries ->
    tableBuilder.modifyPools { lootPool ->
        lootPool.apply2 {
            add(ItemLootPoolEntry(this@registerSinglePoolChestLoot()) {
                setWeight(weight)
                if (count != null) apply(SetItemCountFunction.setCount(UniformGenerator.between(count.first.toFloat(), count.last.toFloat())))
                block(this)
            })
        }
    }
}

context(_: ModContext)
fun (() -> Item).registerChestLoot(
    lootTableIdGetter: () -> ResourceKey<LootTable>,
    chance: Float,
    count: IntRange? = null,
    block: LootPoolSingletonContainer.Builder<*>.() -> Unit = {},
) = this.registerLootTableModification(lootTableIdGetter) { tableBuilder, registries ->
    tableBuilder.apply2 {
        withPool(LootPool {
            add(ItemLootPoolEntry(this@registerChestLoot()) {
                `when`(LootItemRandomChanceCondition.randomChance(chance))
                if (count != null) apply(SetItemCountFunction.setCount(UniformGenerator.between(count.first.toFloat(), count.last.toFloat())))
                block(this)
            })
        })
    }
}

context(_: ModContext)
fun (() -> Item).registerComposterInput(chance: Float) {
    ModEvents.onInitialize {
        platformProxy!!.registerComposterInput(this(), chance)
    }
    DataGenerationEvents.onGenerateDataMap { it, _ ->
        it.accept(
            Registries.ITEM,
            identifierOf("neoforge", "compostables"),
            BuiltInRegistries.ITEM.getResourceKey(this()).get(),
            jsonObject(
                "chance" to chance.jsonElement,
            ),
        )
    }
}

/** @param ticks coal is `200 * 8 = 1600` */
context(_: ModContext)
fun (() -> Item).registerFuel(ticks: Int) = ModEvents.onInitialize {
    FuelRegistry.register(ticks, this())
}

context(_: ModContext)
fun registerStonecutterRecipeGeneration(input: () -> Item, output: () -> Item, count: Int = 1, category: RecipeCategory = RecipeCategory.BUILDING_BLOCKS) = DataGenerationEvents.onGenerateRecipe { recipeOutput, _, _ ->
    val inputItem = input()
    val outputItem = output()
    SingleItemRecipeBuilder.stonecutting(inputItem.toIngredient(), category, outputItem, count)
        .criterion(inputItem)
        .save(recipeOutput, "${outputItem.getIdentifier().path}_from_${inputItem.getIdentifier().path}_stonecutting")
}
