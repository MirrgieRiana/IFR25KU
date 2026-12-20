package miragefairy2024.client.mod.recipeviewer

import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import dev.emi.emi.api.widget.SlotWidget
import me.shedaniel.math.Point
import me.shedaniel.rei.api.client.gui.widgets.Slot
import me.shedaniel.rei.api.client.gui.widgets.Widgets
import me.shedaniel.rei.api.common.entry.EntryIngredient
import me.shedaniel.rei.api.common.util.EntryIngredients
import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.client.mod.recipeviewer.emi.EMI_VIEW_PLACER_REGISTRY
import miragefairy2024.client.mod.recipeviewer.emi.EmiContainerWidget
import miragefairy2024.client.mod.recipeviewer.emi.EmiViewPlacerContext
import miragefairy2024.client.mod.recipeviewer.emi.SupportedEmiRecipe
import miragefairy2024.client.mod.recipeviewer.emi.initEmiViewPlacers
import miragefairy2024.client.mod.recipeviewer.rei.REI_VIEW_PLACER_REGISTRY
import miragefairy2024.client.mod.recipeviewer.rei.ReiContainerWidget
import miragefairy2024.client.mod.recipeviewer.rei.initReiViewPlacers
import miragefairy2024.client.mod.recipeviewer.vanilla.GuiTestEnvironment
import miragefairy2024.mod.recipeviewer.RecipeViewerCategoryCard
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.RenderingProxy
import miragefairy2024.mod.recipeviewer.view.evaluateActualSize
import miragefairy2024.mod.recipeviewer.views.InputSlotView
import miragefairy2024.util.IngredientStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.WATER_BOTTLE_ITEM_STACK_TEMPLATE
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.hasSameItemAndComponentsAndCount
import miragefairy2024.util.invoke
import miragefairy2024.util.text
import miragefairy2024.util.toIngredientStack
import net.minecraft.SharedConstants
import net.minecraft.core.RegistryAccess
import net.minecraft.core.component.DataComponents
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Items
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mockito.Mockito

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InputSlotViewTest {

    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        initTestViewRenderers()
        with(ModContext()) {
            initReiViewPlacers()
            initEmiViewPlacers()
        }
    }

    @Test
    fun `名札の名前と説明文と要求数を入力欄に渡すのだ`() {
        val sample = ItemStack(Items.NAME_TAG)
        sample.set(DataComponents.CUSTOM_NAME, text { "sample name"() })
        sample.set(DataComponents.LORE, ItemLore(listOf(text { "sample lore"() })))
        val ingredient: Ingredient = Mockito.mock(Ingredient::class.java)
        // MIGRATION2612_0 ----- DELETE START ----- //
        Mockito.`when`(ingredient.items).thenReturn(arrayOf(sample))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        Mockito.`when`(ingredient.display()).thenReturn(SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(sample)))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        checkInput(ingredient.toIngredientStack(2), listOf(sample.copyWithCount(2)))
    }

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    @Test
    fun `水入り瓶の入力欄に水の成分を渡すのだ`() {
        val ingredient: Ingredient = Mockito.mock(Ingredient::class.java)
        Mockito.`when`(ingredient.display()).thenReturn(SlotDisplay.ItemStackSlotDisplay(WATER_BOTTLE_ITEM_STACK_TEMPLATE))
        checkInput(ingredient.toIngredientStack(), listOf(PotionContents.createItemStack(Items.POTION, Potions.WATER)))
    }

    // MIGRATION2612_0 +++++ ADD END +++++ */
    @Test
    fun `二択の入力欄では両方の候補に要求数を反映するのだ`() {
        checkInput(listOf(Items.DIRT, Items.STONE).toIngredientStack(8), listOf(ItemStack(Items.DIRT, 8), ItemStack(Items.STONE, 8)))
    }

    @Test
    fun `空き枠には候補を渡さないのだ`() {
        checkInput(null, emptyList())
    }

    private fun checkInput(ingredientStack: IngredientStack?, expected: List<ItemStack>) {
        val view = InputSlotView(ingredientStack)
        view.initSizeCalculation(Mockito.mock(RenderingProxy::class.java), { 18 }, { 18 })
        Assertions.assertEquals(IntPoint(18, 18), view.evaluateActualSize())

        fun checkStacks(actual: List<ItemStack>) {
            Assertions.assertEquals(expected.size, actual.size)
            expected.zip(actual).forEach { (sample, stack) ->
                Assertions.assertTrue(sample hasSameItemAndComponentsAndCount stack)
            }
        }

        GuiTestEnvironment().use {
            val container = ReiContainerWidget(RegistryAccess.EMPTY)
            val slot: Slot = Mockito.mock(Slot::class.java, Mockito.RETURNS_SELF)
            val entries: EntryIngredient = Mockito.mock(EntryIngredient::class.java)
            Mockito.mockStatic(Widgets::class.java).use { widgets ->
                widgets.`when`<Slot> { Widgets.createSlot(Mockito.any(Point::class.java)) }.thenReturn(slot)
                Mockito.mockStatic(EntryIngredients::class.java).use { ingredients ->
                    ingredients.`when`<EntryIngredient> { EntryIngredients.ofItemStacks(Mockito.anyList()) }.thenAnswer {
                        checkStacks(it.getArgument(0))
                        entries
                    }
                    view.attachTo(IntPoint.ZERO) { child, bounds -> REI_VIEW_PLACER_REGISTRY.place(container, child, bounds) }
                    Mockito.verify(slot).entries(entries)
                    Assertions.assertSame(slot, container.children().single())
                }
            }
        }

        val recipe: SupportedEmiRecipe<*> = Mockito.mock(SupportedEmiRecipe::class.java)
        val entry: RecipeViewerCategoryCard.RecipeEntry<*> = Mockito.mock(RecipeViewerCategoryCard.RecipeEntry::class.java)
        Mockito.`when`(entry.registryAccess).thenReturn(RegistryAccess.EMPTY)
        Mockito.doReturn(entry).`when`(recipe).recipeEntry
        val context = EmiViewPlacerContext(mutableListOf(), EmiContainerWidget(), recipe)
        val ingredient: EmiIngredient = Mockito.mock(EmiIngredient::class.java)
        Mockito.mockStatic(EmiIngredient::class.java).use { ingredients ->
            ingredients.`when`<EmiIngredient> { EmiIngredient.of(Mockito.anyList<EmiStack>()) }.thenAnswer {
                checkStacks(it.getArgument<List<EmiStack>>(0).map { stack -> stack.itemStack })
                ingredient
            }
            view.attachTo(IntPoint.ZERO) { child, bounds -> EMI_VIEW_PLACER_REGISTRY.place(context, child, bounds) }
            Assertions.assertSame(ingredient, (context.containerWidget.widgets.single() as SlotWidget).stack)
        }
    }
}
