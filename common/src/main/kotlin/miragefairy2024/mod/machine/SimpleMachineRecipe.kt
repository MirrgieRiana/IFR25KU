package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
/* MIGRATION2612_0 +++++ ADD START +++++ //
import dev.architectury.platform.Platform
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.ModEvents
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.mod.common.CustomizedRemainderRegistry
import miragefairy2024.util.RecipeGenerationSettings
import miragefairy2024.util.Registration
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.group
import miragefairy2024.util.isNotEmpty
import miragefairy2024.util.list
import miragefairy2024.util.register
import miragefairy2024.util.string
import miragefairy2024.util.times
import miragefairy2024.util.toIngredientStack
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.toNonNullList
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.with
// MIGRATION2612_0 +++++ ADD END +++++ */
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.helium.min
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.Criterion
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderLookup
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.NonNullList
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.util.RandomSource
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.PlacementInfo
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.Recipe
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.RecipeBookCategories
import net.minecraft.world.item.crafting.RecipeBookCategory
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level

abstract class SimpleMachineRecipeCard<R : SimpleMachineRecipe> {

    abstract val identifier: Identifier

    abstract fun getIcon(): ItemStack

    val type = object : RecipeType<R> {
        override fun toString() = identifier.string
    }

    @Suppress("LeakingThis")
    val serializer = SimpleMachineRecipe.createSerializer(this)

    abstract val recipeClass: Class<R>

    // MIGRATION2612_0 ----- DELETE START ----- //
    abstract fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStack>, duration: Int): R
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    abstract fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStackTemplate>, duration: Int): R
    // MIGRATION2612_0 +++++ ADD END +++++ */

    context(_: ModContext)
    fun init() {
        Registration(BuiltInRegistries.RECIPE_TYPE, identifier) { type }.register()
        Registration(BuiltInRegistries.RECIPE_SERIALIZER, identifier) { serializer }.register()
        /* MIGRATION2612_0 +++++ ADD START +++++ //

        ModEvents.onInitialize {
            // PF-EMI は Fabric では IFR のシリアライザー登録前に同期対象を走査し、NeoForge ではデータパック同期時にレシピを送信するのだ～🌱
            // PF-EMI のないサーバーが機械レシピだけを送ると、クライアントの PF-EMI がバニラレシピの代替表示をやめるのだ～🌱
            if (Platform.isFabric() && Platform.isModLoaded("emi")) RecipeSynchronization.synchronizeRecipeSerializer(serializer)
        }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

}

class SimpleMachineRecipeInput(private val itemStacks: List<ItemStack>) : RecipeInput {
    override fun getItem(index: Int) = itemStacks[index]
    override fun size() = itemStacks.size
}

open class SimpleMachineRecipe(
    private val card: SimpleMachineRecipeCard<*>,
    private val group: String,
    val inputs: List<Input>,
    // MIGRATION2612_0 ----- DELETE START ----- //
    val outputs: List<ItemStack>,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val outputTemplates: List<ItemStackTemplate>,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val duration: Int,
) : Recipe<SimpleMachineRecipeInput> {
    init {
        // MIGRATION2612_0 ----- DELETE START ----- //
        require(outputs.isNotEmpty())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        require(outputTemplates.isNotEmpty())
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val outputs: List<ItemStack> by lazy { outputTemplates.map { it.create() } }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    data class Input(val ingredient: Ingredient, val count: Int, val consumptionChance: Double = 1.0) {
        init {
            require(consumptionChance in 0.0..1.0)
        }

        val ingredientStack by lazy { ingredient.toIngredientStack(count) }

        companion object {
            val CODEC: Codec<Input> = RecordCodecBuilder.create { instance ->
                instance.group(
                    Ingredient.CODEC.fieldOf("Ingredient").forGetter { it.ingredient },
                    Codec.INT.fieldOf("Amount").forGetter { it.count },
                    Codec.DOUBLE.optionalFieldOf("consumptionChance", 1.0).forGetter { it.consumptionChance },
                ).apply(instance, ::Input)
            }
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Input> = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                { it.ingredient },
                ByteBufCodecs.VAR_INT,
                { it.count },
                ByteBufCodecs.DOUBLE,
                { it.consumptionChance },
                ::Input,
            )
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getGroup() = group
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun group() = group
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun showNotification() = true

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun placementInfo(): PlacementInfo = PlacementInfo.create(inputs.map { it.ingredient })
    override fun recipeBookCategory(): RecipeBookCategory = RecipeBookCategories.CRAFTING_MISC

    // MIGRATION2612_0 +++++ ADD END +++++ */
    interface MatchResult {
        fun craft(random: RandomSource?, isSimulating: Boolean): CraftResult
    }

    data class CraftResult(val extractedItemStacks: List<ItemStack>, val remainingItemStacks: List<ItemStack>)

    private data class Consumption(val slotIndex: Int, val count: Int, val consumptionChance: Double)

    private fun matchImpl(inventory: SimpleMachineRecipeInput): List<Consumption>? {
        val virtualCounts = IntArray(inventory.size()) { inventory.getItem(it).count }
        val result = mutableListOf<List<Consumption>>()
        inputs.forEach { input ->
            val consumptions = mutableListOf<Consumption>()
            run inputEntryCompleted@{
                var neededCount = input.count
                (0 until inventory.size()).forEach nextSlot@{ slotIndex ->
                    if (virtualCounts[slotIndex] == 0) return@nextSlot
                    if (!input.ingredient.test(inventory.getItem(slotIndex))) return@nextSlot
                    val takeCount = neededCount min virtualCounts[slotIndex]
                    virtualCounts[slotIndex] -= takeCount
                    neededCount -= takeCount
                    consumptions += Consumption(slotIndex, takeCount, input.consumptionChance)
                    if (neededCount == 0) return@inputEntryCompleted
                }
                return null
            }
            result += consumptions
        }
        return result.flatten()
    }

    fun match(inventory: SimpleMachineRecipeInput): MatchResult? {
        val consumptions = matchImpl(inventory) ?: return null
        return object : MatchResult {
            override fun craft(random: RandomSource?, isSimulating: Boolean): CraftResult {
                val extractedItemStacks = mutableListOf<ItemStack>()
                val remainingItemStacks = mutableListOf<ItemStack>()
                consumptions.forEach { consumption ->
                    val isConsumed = if (isSimulating || random == null) {
                        consumption.consumptionChance > 0.0
                    } else {
                        consumption.consumptionChance >= 1.0 || random.nextDouble() < consumption.consumptionChance
                    }
                    if (isConsumed) {
                        val inputMutableItemStack = inventory.getItem(consumption.slotIndex)
                        val remainingItemStackSample = getCustomizedRemainder(inputMutableItemStack)
                        extractedItemStacks += if (isSimulating) {
                            inputMutableItemStack.copyWithCount(consumption.count)
                        } else {
                            inputMutableItemStack.split(consumption.count)
                        }
                        if (remainingItemStackSample.isNotEmpty) {
                            var remainingItemStackCount = remainingItemStackSample.count * consumption.count
                            while (remainingItemStackCount > 0) {
                                val count = remainingItemStackCount atMost remainingItemStackSample.maxStackSize
                                remainingItemStacks += remainingItemStackSample.copyWithCount(count)
                                remainingItemStackCount -= count
                            }
                        }
                    }
                }
                return CraftResult(extractedItemStacks, remainingItemStacks)
            }
        }
    }

    override fun matches(inventory: SimpleMachineRecipeInput, level: Level): Boolean {
        return match(inventory) != null
    }

    open fun getCustomizedRemainder(itemStack: ItemStack): ItemStack {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val remainder = itemStack.item.getRecipeRemainder(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val remainder = itemStack.getCraftingRemainder()?.create() ?: ItemStack.EMPTY
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (remainder.isNotEmpty) return remainder
        return CustomizedRemainderRegistry.getCustomizedRemainder(itemStack)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getRemainingItems(inventory: SimpleMachineRecipeInput): NonNullList<ItemStack> {
        val matchResult = match(inventory) ?: return NonNullList.create()
        val craftResult = matchResult.craft(null, true)
        return craftResult.remainingItemStacks.toNonNullList()
    }

    override fun assemble(inventory: SimpleMachineRecipeInput, registries: HolderLookup.Provider): ItemStack = outputs.first().copy()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun assemble(input: SimpleMachineRecipeInput): ItemStack = outputs.first().copy()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= inputs.size
    override fun getResultItem(registries: HolderLookup.Provider) = outputs.first()
    override fun getToastSymbol() = card.getIcon()
    // MIGRATION2612_0 ----- DELETE END ----- //
    override fun getSerializer() = card.serializer
    override fun getType() = card.type

    companion object {
        fun <R : SimpleMachineRecipe> createSerializer(card: SimpleMachineRecipeCard<R>): RecipeSerializer<R> {
            // MIGRATION2612_0 ----- DELETE START ----- //
            return object : RecipeSerializer<R> {
                override fun codec() = createCodec(card)
                override fun streamCodec() = createStreamCodec(card)
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            return RecipeSerializer(createCodec(card), createStreamCodec(card))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }

        private fun <R : SimpleMachineRecipe> createCodec(card: SimpleMachineRecipeCard<R>): MapCodec<R> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                Codec.STRING.fieldOf("group").forGetter { it.group },
                Input.CODEC.listOf().fieldOf("inputs").forGetter { it.inputs },
                // MIGRATION2612_0 ----- DELETE START ----- //
                ItemStack.CODEC.listOf().fieldOf("outputs").forGetter { it.outputs },
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                ItemStackTemplate.CODEC.listOf(1, Int.MAX_VALUE).fieldOf("outputs").forGetter { it.outputTemplates },
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Codec.INT.fieldOf("duration").forGetter { it.duration },
            ).apply(instance, card::createRecipe)
        }

        private fun <R : SimpleMachineRecipe> createStreamCodec(card: SimpleMachineRecipeCard<R>): StreamCodec<RegistryFriendlyByteBuf, R> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            { it.group },
            Input.STREAM_CODEC.list(),
            { it.inputs },
            // MIGRATION2612_0 ----- DELETE START ----- //
            ItemStack.STREAM_CODEC.list(),
            { it.outputs },
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            ItemStackTemplate.STREAM_CODEC.list(),
            { it.outputTemplates },
            // MIGRATION2612_0 +++++ ADD END +++++ */
            ByteBufCodecs.VAR_INT,
            { it.duration },
            card::createRecipe,
        )
    }

}

context(_: ModContext)
fun <R : SimpleMachineRecipe> registerSimpleMachineRecipeGeneration(
    card: SimpleMachineRecipeCard<R>,
    inputs: List<(HolderGetter<Item>) -> SimpleMachineRecipe.Input>,
    outputs: List<() -> ItemStack>,
    duration: Int,
    block: SimpleMachineRecipeJsonBuilder<R>.() -> Unit = {},
): RecipeGenerationSettings<SimpleMachineRecipeJsonBuilder<R>> {
    require(outputs.isNotEmpty())
    val settings = RecipeGenerationSettings<SimpleMachineRecipeJsonBuilder<R>>()
    DataGenerationEvents.onGenerateRecipe { recipeOutput, registries, _ ->
        val items: HolderGetter<Item> = registries.lookupOrThrow(Registries.ITEM)
        // MIGRATION2612_0 ----- DELETE START ----- //
        val builder = SimpleMachineRecipeJsonBuilder(card, RecipeCategory.MISC, inputs.map { it(items) }, outputs.map { p -> p() }, duration)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val builder = SimpleMachineRecipeJsonBuilder(card, RecipeCategory.MISC, inputs.map { it(items) }, outputs.map { ItemStackTemplate.fromNonEmptyStack(it()) }, duration)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.group(outputs.first()().item)
        settings.listeners.forEach { listener ->
            // MIGRATION2612_0 ----- DELETE START ----- //
            listener(builder)
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            listener(builder, registries.lookupOrThrow(Registries.ITEM))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        block(builder)
        val identifier = settings.idModifiers.fold(outputs.first()().item.getIdentifier()) { id, idModifier -> idModifier(id) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.save(recipeOutput, identifier)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.save(recipeOutput, Registries.RECIPE with identifier)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    return settings
}

class SimpleMachineRecipeJsonBuilder<R : SimpleMachineRecipe>(
    private val card: SimpleMachineRecipeCard<R>,
    private val category: RecipeCategory,
    private val inputs: List<SimpleMachineRecipe.Input>,
    // MIGRATION2612_0 ----- DELETE START ----- //
    private val outputs: List<ItemStack>,
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private val outputTemplates: List<ItemStackTemplate>,
    // MIGRATION2612_0 +++++ ADD END +++++ */
    private val duration: Int,
) : RecipeBuilder {
    init {
        // MIGRATION2612_0 ----- DELETE START ----- //
        require(outputs.isNotEmpty())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        require(outputTemplates.isNotEmpty())
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    private val criteria = mutableMapOf<String, Criterion<*>>()
    private var group = ""

    override fun unlockedBy(name: String, condition: Criterion<*>) = this.also { criteria[name] = condition }
    override fun group(string: String?) = this.also { this.group = string ?: "" }
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getResult(): Item = outputs.first().item
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun defaultId(): ResourceKey<Recipe<*>> = Registries.RECIPE with outputTemplates.first().item().value().getIdentifier()
    // MIGRATION2612_0 +++++ ADD END +++++ */

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun save(recipeOutput: RecipeOutput, recipeId: Identifier) {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun save(output: RecipeOutput, location: ResourceKey<Recipe<*>>) {
        val recipeOutput = output
        val recipeId = location
    // MIGRATION2612_0 +++++ ADD END +++++ */
        check(criteria.isNotEmpty()) { "No way of obtaining recipe $recipeId" }
        val advancementBuilder = recipeOutput.advancement()
            .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
            .rewards(AdvancementRewards.Builder.recipe(recipeId))
            .requirements(AdvancementRequirements.Strategy.OR)
        criteria.forEach {
            advancementBuilder.addCriterion(it.key, it.value)
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        recipeOutput.accept(recipeId, card.createRecipe(group, inputs, outputs, duration), advancementBuilder.build("recipes/${category.folderName}/" * recipeId))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        recipeOutput.accept(recipeId, card.createRecipe(group, inputs, outputTemplates, duration), advancementBuilder.build("recipes/${category.folderName}/" * recipeId.identifier()))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
