package miragefairy2024.mod.recipeviewer

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.recipeviewer.rei.hasRei
import miragefairy2024.mod.recipeviewer.rei.initReiSupport
import miragefairy2024.util.EnJa
import miragefairy2024.util.SubscribableBuffer
import miragefairy2024.util.Translation
import miragefairy2024.util.enJa
import miragefairy2024.util.invoke
import miragefairy2024.util.plusAssign
import miragefairy2024.util.text
import mirrg.kotlin.helium.stripTrailingZeros
import mirrg.kotlin.hydrogen.formatAs
import net.minecraft.core.component.DataComponentType
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeType

object RecipeViewerEvents {
    val informationEntries = SubscribableBuffer<InformationEntry>()
    val recipeViewerCategoryCards = SubscribableBuffer<RecipeViewerCategoryCard<*>>()
    val recipeViewerCategoryCardRecipeManagerBridges = SubscribableBuffer<RecipeViewerCategoryCardRecipeManagerBridge<*, *>>()
    val itemIdentificationDataComponentTypesList = SubscribableBuffer<Pair<() -> Item, () -> List<DataComponentType<*>>>>()
}

class InformationEntry(val input: () -> List<ItemStack>, val title: Component, val contents: List<Component>, val id: Identifier)

class RecipeViewerCategoryCardRecipeManagerBridge<I : RecipeInput, R : Recipe<I>>(val recipeClass: Class<R>, val recipeType: RecipeType<R>, val card: RecipeViewerCategoryCard<R>)

val SECONDS_TRANSLATION = Translation({ MirageFairy2024.identifier("recipe_viewer").toLanguageKey("gui", "seconds").toString() }, EnJa("%s sec", "%s 秒"))
val CONSUMPTION_CHANCE_TRANSLATION = Translation({ MirageFairy2024.identifier("recipe_viewer").toLanguageKey("gui", "consumption_chance").toString() }, EnJa("consumption chance", "消費確率"))
val SCROLL_AREA_TRANSLATION = Translation({ MirageFairy2024.identifier("recipe_viewer").toLanguageKey("gui", "scroll_area").toString() }, EnJa("Scroll area", "スクロール領域"))

fun Int.toSecondsTextAsTicks() = text { SECONDS_TRANSLATION((this@toSecondsTextAsTicks.toDouble() / 20.0 formatAs "%.2f").stripTrailingZeros()) }

context(_: ModContext)
fun initRecipeViewerModule() {
    if (hasRei()) initReiSupport()

    SECONDS_TRANSLATION.enJa()
    CONSUMPTION_CHANCE_TRANSLATION.enJa()
    SCROLL_AREA_TRANSLATION.enJa()
}

context(_: ModContext)
@JvmName("registerItemIdentificationDataComponentTypes")
fun (() -> Item).registerIdentificationDataComponentTypes(components: () -> List<DataComponentType<*>>) {
    RecipeViewerEvents.itemIdentificationDataComponentTypesList += Pair(this, components)
}
