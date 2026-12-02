package miragefairy2024.util

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.migration.get__MIGRATION2612_879_ReplaceMethod // MIGRATION2612_879_RemoveImport
import miragefairy2024.platformProxy
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.BlockFamily
import net.minecraft.data.models.model.TexturedModel // MIGRATION2612_905_ReplaceImport net.minecraft.client.data.models.model.TexturedModel
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.resources.ResourceLocation as Identifier // MIGRATION2612_868_ReplaceImport net.minecraft.resources.Identifier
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

fun BlockBehaviour.Properties.withId(identifier: Identifier) = this.setId(Registries.BLOCK with identifier)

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
    DataGenerationEvents.onGenerateRecipe {
        it.generateBlockFamily(family, FeatureFlagSet.of(FeatureFlags.VANILLA))
    }
}
