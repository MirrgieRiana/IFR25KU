package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dev.architectury.platform.Platform
import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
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
import miragefairy2024.util.with
import mirrg.kotlin.helium.atMost
import mirrg.kotlin.helium.min
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.PlacementInfo
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeBookCategories
import net.minecraft.world.item.crafting.RecipeBookCategory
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

    abstract fun createRecipe(group: String, inputs: List<SimpleMachineRecipe.Input>, outputs: List<ItemStackTemplate>, duration: Int): R

    context(_: ModContext)
    fun init() {
        Registration(BuiltInRegistries.RECIPE_TYPE, identifier) { type }.register()
        Registration(BuiltInRegistries.RECIPE_SERIALIZER, identifier) { serializer }.register()

        ModEvents.onInitialize {
            // PF-EMI は Fabric では IFR のシリアライザー登録前に同期対象を走査し、NeoForge ではデータパック同期時にレシピを送信するのだ～🌱
            // PF-EMI のないサーバーが機械レシピだけを送ると、クライアントの PF-EMI がバニラレシピの代替表示をやめるのだ～🌱
            if (Platform.isFabric() && Platform.isModLoaded("emi")) RecipeSynchronization.synchronizeRecipeSerializer(serializer)
        }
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
    private val outputTemplates: List<ItemStackTemplate>,
    val duration: Int,
) : Recipe<SimpleMachineRecipeInput> {
    init {
        require(outputTemplates.isNotEmpty())
    }

    val outputs: List<ItemStack> by lazy { outputTemplates.map { it.create() } }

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

    override fun group() = group
    override fun showNotification() = true

    override fun placementInfo(): PlacementInfo = PlacementInfo.create(inputs.map { it.ingredient })
    override fun recipeBookCategory(): RecipeBookCategory = RecipeBookCategories.CRAFTING_MISC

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
        val remainder = itemStack.getCraftingRemainder()?.create() ?: ItemStack.EMPTY
        if (remainder.isNotEmpty) return remainder
        return CustomizedRemainderRegistry.getCustomizedRemainder(itemStack)
    }

    override fun assemble(input: SimpleMachineRecipeInput): ItemStack = outputs.first().copy()
    override fun getSerializer() = card.serializer
    override fun getType() = card.type

    companion object {
        fun <R : SimpleMachineRecipe> createSerializer(card: SimpleMachineRecipeCard<R>): RecipeSerializer<R> {
            return RecipeSerializer(createCodec(card), createStreamCodec(card))
        }

        private fun <R : SimpleMachineRecipe> createCodec(card: SimpleMachineRecipeCard<R>): MapCodec<R> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                Codec.STRING.fieldOf("group").forGetter { it.group },
                Input.CODEC.listOf().fieldOf("inputs").forGetter { it.inputs },
                ItemStackTemplate.CODEC.listOf(1, Int.MAX_VALUE).fieldOf("outputs").forGetter { it.outputTemplates },
                Codec.INT.fieldOf("duration").forGetter { it.duration },
            ).apply(instance, card::createRecipe)
        }

        private fun <R : SimpleMachineRecipe> createStreamCodec(card: SimpleMachineRecipeCard<R>): StreamCodec<RegistryFriendlyByteBuf, R> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            { it.group },
            Input.STREAM_CODEC.list(),
            { it.inputs },
            ItemStackTemplate.STREAM_CODEC.list(),
            { it.outputTemplates },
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
        val builder = SimpleMachineRecipeJsonBuilder(card, RecipeCategory.MISC, inputs.map { it(items) }, outputs.map { ItemStackTemplate.fromNonEmptyStack(it()) }, duration)
        builder.group(outputs.first()().item)
        settings.listeners.forEach { listener ->
            listener(builder, items)
        }
        block(builder)
        val identifier = settings.idModifiers.fold(outputs.first()().item.getIdentifier()) { id, idModifier -> idModifier(id) }
        builder.save(recipeOutput, Registries.RECIPE with identifier)
    }
    return settings
}

class SimpleMachineRecipeJsonBuilder<R : SimpleMachineRecipe>(
    private val card: SimpleMachineRecipeCard<R>,
    private val category: RecipeCategory,
    private val inputs: List<SimpleMachineRecipe.Input>,
    private val outputTemplates: List<ItemStackTemplate>,
    private val duration: Int,
) : RecipeBuilder {
    init {
        require(outputTemplates.isNotEmpty())
    }

    private val criteria = mutableMapOf<String, Criterion<*>>()
    private var group = ""

    override fun unlockedBy(name: String, condition: Criterion<*>) = this.also { criteria[name] = condition }
    override fun group(string: String?) = this.also { this.group = string ?: "" }
    override fun defaultId(): ResourceKey<Recipe<*>> = Registries.RECIPE with outputTemplates.first().item().value().getIdentifier()

    override fun save(output: RecipeOutput, location: ResourceKey<Recipe<*>>) {
        val recipeOutput = output
        val recipeId = location
        check(criteria.isNotEmpty()) { "No way of obtaining recipe $recipeId" }
        val advancementBuilder = recipeOutput.advancement()
            .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
            .rewards(AdvancementRewards.Builder.recipe(recipeId))
            .requirements(AdvancementRequirements.Strategy.OR)
        criteria.forEach {
            advancementBuilder.addCriterion(it.key, it.value)
        }
        recipeOutput.accept(recipeId, card.createRecipe(group, inputs, outputTemplates, duration), advancementBuilder.build("recipes/${category.folderName}/" * recipeId.identifier()))
    }
}
