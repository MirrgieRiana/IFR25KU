package miragefairy2024.mod.common

/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.SharedConstants
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ItemLore
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ItemStackIngredientTest {

    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    @Test
    fun `個数や最大スタック数に関係なく同じアイテムとコンポーネントを受け付けるのだ`() {
        val namedTag = ItemStack(Items.NAME_TAG, 2).also {
            it[DataComponents.CUSTOM_NAME] = Component.literal("Sender")
            it[DataComponents.LORE] = ItemLore(listOf(Component.literal("Address")))
        }
        val sword = ItemStack(Items.IRON_SWORD).also { it.damageValue = 4 }
        val ingredient = ItemStackIngredient(listOf(namedTag, sword))

        Assertions.assertTrue(ingredient.test(namedTag.copyWithCount(12)))
        Assertions.assertTrue(ingredient.test(sword.copy()))
        Assertions.assertFalse(ingredient.test(namedTag.copy().also { it.remove(DataComponents.LORE) }))
        Assertions.assertFalse(ingredient.test(sword.copy().also { it.damageValue = 5 }))
        Assertions.assertFalse(ingredient.test(ItemStack(Items.NAME_TAG)))

        val display = ingredient.getDisplayItemStacks()
        Assertions.assertEquals(2, display.size)
        Assertions.assertTrue(ItemStack.matches(namedTag, display[0]))
        Assertions.assertTrue(ItemStack.matches(sword, display[1]))
    }

}
