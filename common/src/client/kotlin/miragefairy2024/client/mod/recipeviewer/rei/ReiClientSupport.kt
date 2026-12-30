package miragefairy2024.client.mod.recipeviewer.rei

import me.shedaniel.math.Rectangle
import me.shedaniel.rei.api.client.gui.Renderer
import me.shedaniel.rei.api.client.gui.widgets.Widget
import me.shedaniel.rei.api.client.gui.widgets.Widgets
import me.shedaniel.rei.api.client.plugins.REIClientPlugin
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry
import me.shedaniel.rei.api.client.registry.display.DisplayCategory
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry
import me.shedaniel.rei.api.common.display.basic.BasicDisplay
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin
import miragefairy2024.ModContext
import miragefairy2024.ReusableInitializationEventRegistry
import miragefairy2024.client.mod.recipeviewer.ScreenClassRegistry
import miragefairy2024.client.mod.recipeviewer.renderingProxy
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCard
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCardRecipeManagerBridge
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.recipeviewer.RecipeViewerEvents
import miragefairy2024.mod.recipeviewer.rei.ReiSupport
import miragefairy2024.mod.recipeviewer.rei.SupportedDisplay
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mod.recipeviewer.rei.createDisplay
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.ViewPlacerRegistry
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.mod.recipeviewer.views.EmptyView
import miragefairy2024.util.invoke
import miragefairy2024.util.plus
import miragefairy2024.util.text
import miragefairy2024.util.toEntryIngredient
import miragefairy2024.util.toEntryStack
import mirrg.kotlin.helium.max
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.AbstractContainerMenu
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput
// MIGRATION2612_0 ----- DELETE END ----- //

object ReiClientEvents {
    val onRegisterCategories = ReusableInitializationEventRegistry<(CategoryRegistry) -> Unit>()
    val onRegisterDisplays = ReusableInitializationEventRegistry<(DisplayRegistry) -> Unit>()
    val onRegisterScreens = ReusableInitializationEventRegistry<(ScreenRegistry) -> Unit>()
}

val REI_VIEW_PLACER_REGISTRY = ViewPlacerRegistry<ReiContainerWidget>()

fun hasClientRei(): Boolean {
    try {
        check(REIClientPlugin::class.java.toString().isNotEmpty())
    } catch (_: NoClassDefFoundError) {
        return false
    }
    return true
}

context(_: ModContext)
fun initReiClientSupport() {
    RecipeViewerEvents.informationEntries.subscribe { informationEntry ->
        ReiClientEvents.onRegisterDisplays { _ ->
            BuiltinClientPlugin.getInstance().registerInformation(
                informationEntry.input().map { it.toEntryStack() }.toEntryIngredient(),
                informationEntry.title,
            ) { list -> list.also { list2 -> list2 += listOf(text { "== "() + informationEntry.title + " =="() }) + informationEntry.contents } }
        }
    }

    RecipeViewerEvents.recipeViewerCategoryCards.subscribe { card ->
        ReiClientEvents.onRegisterCategories { registry ->
            ReiClientSupport.get(card).registerCategories(registry)
        }
        ReiClientEvents.onRegisterDisplays { registry ->
            ReiClientSupport.get(card).registerDisplays(registry)
        }
        ReiClientEvents.onRegisterScreens { registry ->
            ReiClientSupport.get(card).registerScreens(registry)
        }
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    RecipeViewerEvents.recipeViewerCategoryCardRecipeManagerBridges.subscribe { bridge ->
        ReiClientEvents.onRegisterDisplays { registry ->
            fun <I : RecipeInput, R : Recipe<I>> f(bridge: RecipeViewerCategoryCardRecipeManagerBridge<I, R>) {
                val support = ReiSupport.get(bridge.card)
                registry.registerRecipeFiller(bridge.recipeClass, bridge.recipeType) { holder ->
                    support.createDisplay(holder)
                }
            }
            f(bridge)
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
}

class ReiClientSupport<R> private constructor(val card: RecipeViewerCategoryCard<R>) {
    companion object {
        private val table = mutableMapOf<RecipeViewerCategoryCard<*>, ReiClientSupport<*>>()
        fun <R> get(card: RecipeViewerCategoryCard<R>): ReiClientSupport<R> {
            @Suppress("UNCHECKED_CAST")
            return table.getOrPut(card) { ReiClientSupport(card) } as ReiClientSupport<R>
        }

        val MAX_SIZE = IntPoint(150, 130)
    }

    private val cacheLock = Any()
    private var heightCache: Int? = null
    private val sizeCache = mutableMapOf<RecipeViewerCategoryCard.RecipeEntry<R>, IntPoint>()

    private fun getSize(recipeEntry: RecipeViewerCategoryCard.RecipeEntry<R>): IntPoint {
        return synchronized(cacheLock) {
            sizeCache.getOrPut(recipeEntry) {
                val level = Minecraft.getInstance().level
                val view = if (level != null) card.createView(recipeEntry, level) else EmptyView()
                view.initSizeCalculation(renderingProxy, { MAX_SIZE.x - 5 - 5 }, { MAX_SIZE.y - 5 - 5 })
                val size = view.evaluateActualSize()
                if (level != null) heightCache = (heightCache ?: 0) max size.y
                size
            }
        }
    }

    val displayCategory = object : DisplayCategory<SupportedDisplay<R>> {
        override fun getCategoryIdentifier() = ReiSupport.get(card).categoryIdentifier.first
        override fun getTitle(): Component = card.displayName
        override fun getIcon(): Renderer = card.getIcon().toEntryStack()
        override fun getDisplayWidth(display: SupportedDisplay<R>) = 5 + getSize(display.recipeEntry).x + 5
        override fun getDisplayHeight() = synchronized(cacheLock) { 5 + (heightCache ?: 0) + 5 }
        override fun setupDisplay(display: SupportedDisplay<R>, bounds: Rectangle): List<Widget> {
            val containerWidget = ReiContainerWidget(display.recipeEntry.registryAccess)
            val level = Minecraft.getInstance().level
            val view = if (level != null) card.createView(display.recipeEntry, level) else EmptyView()
            view.initSizeCalculation(renderingProxy, { MAX_SIZE.x - 5 - 5 }, { MAX_SIZE.y - 5 - 5 })
            view.attachTo(IntPoint(bounds.x + 5, bounds.y + 5)) { view2, bounds ->
                REI_VIEW_PLACER_REGISTRY.place(containerWidget, view2, bounds)
            }
            return listOf(
                Widgets.createRecipeBase(Rectangle(bounds.x, bounds.y, 5 + view.evaluateActualSizeX() + 5, 5 + view.evaluateActualSizeY() + 5)),
                containerWidget,
            )
        }
    }

    fun registerCategories(registry: CategoryRegistry) {
        registry.add(displayCategory)
        registry.addWorkstations(displayCategory.categoryIdentifier, *card.getWorkstations().map { it.toEntryStack() }.toTypedArray())
    }

    fun registerDisplays(registry: DisplayRegistry) {
        val recipeEntries = card.createRecipeEntries(BasicDisplay.registryAccess())

        synchronized(cacheLock) {
            sizeCache.clear()
        }

        // レシピ登録
        recipeEntries.forEach {
            registry.add(SupportedDisplay(ReiSupport.get(card), it))
        }
    }

    fun registerScreens(registry: ScreenRegistry) {
        card.getScreenClickAreas().forEach {
            fun <C : AbstractContainerMenu, T : AbstractContainerScreen<C>> f(get: ScreenClassRegistry.ScreenClass<C, T>) {
                val rectangle = Rectangle(it.second.x, it.second.y, it.second.sizeX - 1, it.second.sizeY - 1)
                registry.registerContainerClickArea(rectangle, get.clazz, ReiSupport.get(card).categoryIdentifier.first)
            }
            f(ScreenClassRegistry.get(it.first))
        }
    }

}
