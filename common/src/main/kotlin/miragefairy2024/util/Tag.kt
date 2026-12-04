package miragefairy2024.util

import miragefairy2024.InitializationEventRegistry
import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput as FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider as FabricTagsProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.levelgen.structure.Structure
import java.util.concurrent.CompletableFuture

fun <T : Any> Identifier.toTag(registry: ResourceKey<Registry<T>>): TagKey<T> = TagKey.create(registry, this)
fun Identifier.toItemTag(): TagKey<Item> = this.toTag(Registries.ITEM)
fun Identifier.toBlockTag(): TagKey<Block> = this.toTag(Registries.BLOCK)
fun Identifier.toBiomeTag(): TagKey<Biome> = this.toTag(Registries.BIOME)
fun Identifier.toDamageTypeTag(): TagKey<DamageType> = this.toTag(Registries.DAMAGE_TYPE)
fun Identifier.toStructureTag(): TagKey<Structure> = this.toTag(Registries.STRUCTURE)

val TagKey<Block>.generator @JvmName("getBlockGenerator") get() = Pair(this, TagGenerator.BLOCK)
val TagKey<Item>.generator @JvmName("getItemGenerator") get() = Pair(this, TagGenerator.ITEM)
val TagKey<Biome>.generator @JvmName("getBiomeGenerator") get() = Pair(this, TagGenerator.BIOME)
val TagKey<DimensionType>.generator @JvmName("getDimensionTypeGenerator") get() = Pair(this, TagGenerator.DIMENSION_TYPE)
val TagKey<ConfiguredFeature<*, *>>.generator @JvmName("getConfiguredFeatureGenerator") get() = Pair(this, TagGenerator.CONFIGURED_FEATURE)
val TagKey<Structure>.generator @JvmName("getStructureGenerator") get() = Pair(this, TagGenerator.STRUCTURE)
val TagKey<EntityType<*>>.generator @JvmName("getEntityTypeGenerator") get() = Pair(this, TagGenerator.ENTITY_TYPE)
val TagKey<DamageType>.generator @JvmName("getDamageTypeGenerator") get() = Pair(this, TagGenerator.DAMAGE_TYPE)
val TagKey<Enchantment>.generator @JvmName("getEnchantmentGenerator") get() = Pair(this, TagGenerator.ENCHANTMENT)

class TagGenerator<T : Any>(private val registryKey: ResourceKey<out Registry<T>>) {
    companion object {
        val entries = mutableListOf<TagGenerator<*>>()
        private operator fun <T : Any> TagGenerator<T>.not() = this.also { entries.add(it) }

        val BLOCK = !TagGenerator(Registries.BLOCK)
        val ITEM = !TagGenerator(Registries.ITEM)
        val BIOME = !TagGenerator(Registries.BIOME)
        val DIMENSION_TYPE = !TagGenerator(Registries.DIMENSION_TYPE)
        val CONFIGURED_FEATURE = !TagGenerator(Registries.CONFIGURED_FEATURE)
        val STRUCTURE = !TagGenerator(Registries.STRUCTURE)
        val ENTITY_TYPE = !TagGenerator(Registries.ENTITY_TYPE)
        val DAMAGE_TYPE = !TagGenerator(Registries.DAMAGE_TYPE)
        val ENCHANTMENT = !TagGenerator(Registries.ENCHANTMENT)
    }

    val eventRegistry = InitializationEventRegistry<((TagKey<T>) -> TagAppender<ResourceKey<T>, T>, (T) -> ResourceKey<T>) -> Unit>()

    fun createProvider(output: FabricPackOutput, registriesFuture: CompletableFuture<HolderLookup.Provider>): FabricTagsProvider<T> {
        return object : FabricTagsProvider<T>(output, registryKey, registriesFuture) {
            override fun addTags(arg: HolderLookup.Provider) {
                val keysByValue by lazy {
                    IdentityHashMap<T, ResourceKey<T>>().apply {
                        arg.lookupOrThrow(registryKey).listElements().forEach { holder ->
                            put(holder.value(), holder.key())
                        }
                    }
                }
                eventRegistry.fire { generate ->
                    generate({ tag -> builder(tag) }, { value -> keysByValue.getValue(value) })
                }
            }
        }
    }
}


context(_: ModContext)
fun <T : Any> Pair<TagKey<T>, TagGenerator<T>>.registerChild(elementGetter: () -> T) {
    this.second.eventRegistry { tagBuilder, keyOf ->
        tagBuilder(this.first).add(keyOf(elementGetter()))
    }
}

context(_: ModContext)
fun <T : Any> Pair<TagKey<T>, TagGenerator<T>>.registerChild(identifier: Identifier) {
    this.registerChild(ResourceKey.create(this.first.registry(), identifier))
}

context(_: ModContext)
fun <T : Any> Pair<TagKey<T>, TagGenerator<T>>.registerChild(resourceKey: ResourceKey<T>) {
    this.second.eventRegistry { tagBuilder, _ ->
        tagBuilder(this.first).add(resourceKey)
    }
}

context(_: ModContext)
fun <T : Any> Pair<TagKey<T>, TagGenerator<T>>.registerChild(tag: TagKey<T>) {
    this.second.eventRegistry { tagBuilder, _ ->
        tagBuilder(this.first).addOptionalTag(tag)
    }
}

context(_: ModContext)
fun TagKey<Block>.registerBlockAndItemTagGeneration(block: () -> Block, item: () -> Item) {
    this.generator.registerChild(block)
    this.location().toItemTag().generator.registerChild(item)
}

context(_: ModContext)
fun TagKey<Block>.registerBlockAndItemTagGeneration(tag: TagKey<Block>) {
    this.generator.registerChild(tag)
    this.location().toItemTag().generator.registerChild(tag.location().toItemTag())
}
