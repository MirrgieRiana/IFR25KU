package miragefairy2024.mod.recipeviewer.rei

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import me.shedaniel.rei.api.common.category.CategoryIdentifier
import me.shedaniel.rei.api.common.display.Display
import me.shedaniel.rei.api.common.display.DisplaySerializer
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry
import me.shedaniel.rei.api.common.display.basic.BasicDisplay
import me.shedaniel.rei.api.common.entry.comparison.EntryComparator
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry
import me.shedaniel.rei.api.common.plugins.REIPlugin
/* MIGRATION2612_0 +++++ ADD START +++++ //
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.ModContext
import miragefairy2024.ReusableInitializationEventRegistry
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCard
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCardRecipeManagerBridge
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.mod.recipeviewer.RecipeViewerEvents
import miragefairy2024.util.toEntryIngredient
import mirrg.kotlin.helium.Single
import mirrg.kotlin.java.hydrogen.toOptional
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.resources.RegistryOps
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.RecipeInput
// MIGRATION2612_0 +++++ ADD END +++++ */
import java.util.Objects

object ReiEvents {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val onRegisterDisplays = ReusableInitializationEventRegistry<(ServerDisplayRegistry) -> Unit>()
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val onRegisterDisplaySerializer = ReusableInitializationEventRegistry<(DisplaySerializerRegistry) -> Unit>()
    val onRegisterItemComparators = ReusableInitializationEventRegistry<(ItemComparatorRegistry) -> Unit>()
}

fun hasRei(): Boolean {
    try {
        check(REIPlugin::class.java.toString().isNotEmpty())
    } catch (_: NoClassDefFoundError) {
        return false
    }
    return true
}

context(_: ModContext)
fun initReiSupport() {
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    RecipeViewerEvents.recipeViewerCategoryCardRecipeManagerBridges.subscribe { bridge ->
        ReiEvents.onRegisterDisplays { registry -> registry.registerRecipeDisplays(bridge) }
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    RecipeViewerEvents.recipeViewerCategoryCards.subscribe { card ->
        ReiEvents.onRegisterDisplaySerializer { registry ->
            ReiSupport.get(card).registerDisplaySerializer(registry)
        }
    }

    RecipeViewerEvents.itemIdentificationDataComponentTypesList.subscribe { (item, dataComponentTypes) ->
        ReiEvents.onRegisterItemComparators { registry ->
            registry.register({ context, itemStack ->
                if (context.isExact) {
                    EntryComparator.itemComponents().hash(context, itemStack)
                } else {
                    Objects.hash(*dataComponentTypes().map { itemStack[it] }.toTypedArray()).toLong()
                }
            }, item())
        }
    }
}

/* MIGRATION2612_0 +++++ ADD START +++++ //
private fun <I : RecipeInput, R : Recipe<I>> ServerDisplayRegistry.registerRecipeDisplays(bridge: RecipeViewerCategoryCardRecipeManagerBridge<I, R>) {
    val support = ReiSupport.get(bridge.card)
    this.beginRecipeFiller<R, SupportedDisplay<R>>(bridge.recipeClass).filterType(bridge.recipeType).fill { support.createDisplay(it) }
}

// MIGRATION2612_0 +++++ ADD END +++++ */
class ReiSupport<R> private constructor(val card: RecipeViewerCategoryCard<R>) {
    companion object {
        private val table = mutableMapOf<RecipeViewerCategoryCard<*>, ReiSupport<*>>()
        fun <R> get(card: RecipeViewerCategoryCard<R>): ReiSupport<R> {
            @Suppress("UNCHECKED_CAST")
            return table.getOrPut(card) { ReiSupport(card) } as ReiSupport<R>
        }
    }

    val categoryIdentifier: Single<CategoryIdentifier<SupportedDisplay<R>>> by lazy { // 非ロード環境用のSingle
        Single(CategoryIdentifier.of(card.getId()))
    }

    private fun getDisplayEntryCodec(registryAccess: RegistryAccess): Codec<SupportedDisplay<R>> = card.getRecipeEntryCodec(registryAccess).xmap({ SupportedDisplay(this, it) }, { it.recipeEntry })
    // MIGRATION2612_0 ----- DELETE START ----- //
    private fun getDisplayMapCodec(registryAccess: RegistryAccess): MapCodec<SupportedDisplay<R>> = getDisplayEntryCodec(registryAccess).fieldOf("RecipeEntry")
    // MIGRATION2612_0 ----- DELETE END ----- //

    val displaySerializer: Single<DisplaySerializer<SupportedDisplay<R>>> by lazy { // 非ロード環境用のSingle
        // MIGRATION2612_0 ----- DELETE START ----- //
        Single(object : DisplaySerializer<SupportedDisplay<R>> {
            override fun save(tag: CompoundTag, display: SupportedDisplay<R>): CompoundTag {
                val registryAccess: RegistryAccess = BasicDisplay.registryAccess()
                val ops = RegistryOps.create(NbtOps.INSTANCE, registryAccess)
                return getDisplayMapCodec(registryAccess).codec().encodeStart(ops, display).orThrow as CompoundTag
            }

            override fun read(tag: CompoundTag): SupportedDisplay<R> {
                val registryAccess: RegistryAccess = BasicDisplay.registryAccess()
                val ops = RegistryOps.create(NbtOps.INSTANCE, registryAccess)
                return getDisplayMapCodec(registryAccess).codec().parse(ops, tag).orThrow
            }
        })
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val codec: MapCodec<SupportedDisplay<R>> = CompoundTag.CODEC.fieldOf("RecipeEntry").flatXmap(
            { tag ->
                val registryAccess: RegistryAccess = BasicDisplay.registryAccess()
                val ops: RegistryOps<Tag> = RegistryOps.create(NbtOps.INSTANCE, registryAccess)
                getDisplayEntryCodec(registryAccess).parse(ops, tag)
            },
            { display ->
                val registryAccess = display.recipeEntry.registryAccess
                val ops: RegistryOps<Tag> = RegistryOps.create(NbtOps.INSTANCE, registryAccess)
                getDisplayEntryCodec(registryAccess).encodeStart(ops, display).map { it.asCompound().orElseThrow() }
            },
        )
        val streamCodec: StreamCodec<RegistryFriendlyByteBuf, SupportedDisplay<R>> = StreamCodec.of(
            { buffer, display ->
                ByteBufCodecs.fromCodecWithRegistries(getDisplayEntryCodec(buffer.registryAccess())).encode(buffer, display)
            },
            { buffer ->
                ByteBufCodecs.fromCodecWithRegistries(getDisplayEntryCodec(buffer.registryAccess())).decode(buffer)
            },
        )
        Single(DisplaySerializer.of(codec, streamCodec))
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    fun registerDisplaySerializer(registry: DisplaySerializerRegistry) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        registry.register(categoryIdentifier.first, displaySerializer.first)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        registry.register(card.getId(), displaySerializer.first)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

}

class SupportedDisplay<R>(val support: ReiSupport<R>, val recipeEntry: RecipeViewerCategoryCard.RecipeEntry<R>) : Display {
    override fun getInputEntries() = support.card.getInputs(recipeEntry).map { it.itemStacks.toEntryIngredient() }
    override fun getOutputEntries() = support.card.getOutputs(recipeEntry).map { it.toEntryIngredient() }
    override fun getCategoryIdentifier() = support.categoryIdentifier.first
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getSerializer() = support.displaySerializer.first
    // MIGRATION2612_0 +++++ ADD END +++++ */
    override fun getDisplayLocation() = recipeEntry.takeIf { !it.isSynthetic }?.id.toOptional()
}

fun <R : Recipe<*>> ReiSupport<R>.createDisplay(recipeHolder: RecipeHolder<R>): SupportedDisplay<R> {
    // MIGRATION2612_0 ----- DELETE START ----- //
    val recipeEntry = RecipeViewerCategoryCard.RecipeEntry(BasicDisplay.registryAccess(), recipeHolder.id(), recipeHolder.value(), false)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val recipeEntry = RecipeViewerCategoryCard.RecipeEntry(BasicDisplay.registryAccess(), recipeHolder.id().identifier(), recipeHolder.value(), false)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    return SupportedDisplay(this, recipeEntry)
}
