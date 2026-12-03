package miragefairy2024.util

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.migration.get__MIGRATION2612_879_ReplaceMethod
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.platformProxy
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.BlockFamily
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.model.TexturedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.model.TexturedModel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.data.recipes.RecipeProvider
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import kotlin.jvm.optionals.getOrNull

/** レジストリに登録する前に呼び出すことはできません。 */
fun Block.getIdentifier() = BuiltInRegistries.BLOCK.getKey(this)

fun Identifier.toBlock() = BuiltInRegistries.BLOCK.get__MIGRATION2612_879_ReplaceMethod(this)

context(_: ModContext)
fun (() -> Block).registerFlammable(burn: Int, spread: Int) = ModEvents.onInitialize {
    FlammableBlockRegistry.getDefaultInstance().add(this(), burn, spread)
}

operator fun <T : Comparable<T>> BlockState.get(property: Property<T>): T = this.getValue(property)

fun <T : Comparable<T>> BlockState.getOrNull(property: Property<T>): T? = this.getOptionalValue(property).getOrNull()

fun <T : Comparable<T>> BlockState.getOr(property: Property<T>, default: () -> T) = this.getOrNull(property) ?: default()

fun <T : Comparable<T>> BlockState.with(property: Property<T>, value: T): BlockState = this.setValue(property, value)

infix fun BlockState.isIn(block: Block) = this.`is`(block)
infix fun BlockState.isNotIn(block: Block) = !(this isIn block)
infix fun BlockState.isIn(tag: TagKey<Block>) = this.`is`(tag)
infix fun BlockState.isNotIn(tag: TagKey<Block>) = !(this isIn tag)

context(_: ModContext)
fun registerBlockFamily(texturedModelProvider: TexturedModel.Provider, baseBlock: () -> Block, initializer: (BlockFamily.Builder) -> BlockFamily.Builder) {
    val family by lazy { initializer(BlockFamily.Builder(baseBlock())).family }
    DataGenerationEvents.onGenerateBlockModel {
        val texturedModel = texturedModelProvider[baseBlock()]
        val blockFamilyProvider = it.BlockFamilyProvider(texturedModel.mapping)
        platformProxy!!.setFullBlock(blockFamilyProvider, "block/" * baseBlock().getIdentifier())
        blockFamilyProvider.generateFor(family)
    }
    DataGenerationEvents.onGenerateRecipe { recipeOutput, _ ->
        RecipeProvider.generateRecipes(recipeOutput, family, FeatureFlagSet.of(FeatureFlags.VANILLA))
    }
}
