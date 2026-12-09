package miragefairy2024.mod.machine

import com.mojang.serialization.JsonOps
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.IngredientStack
import miragefairy2024.util.toIngredient
import net.minecraft.SharedConstants
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SimpleMachineRecipeInputTest {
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
    fun `照合条件とは別に指定した表示候補を使うのだ～🌱`() {
        val input = SimpleMachineRecipe.Input(IngredientStack(Items.DIRT.toIngredient(), 3) { listOf(ItemStack(Items.PAPER, 3)) })

        assertTrue(input.ingredient.test(ItemStack(Items.DIRT)))
        val displayItemStack = input.ingredientStack.getDisplayItemStacks().single()
        assertEquals(Items.PAPER, displayItemStack.item)
        assertEquals(3, displayItemStack.count)
    }

    @Test
    fun `既存のレシピ形式から表示候補と個数を復元するのだ～🌱`() {
        val codec = SimpleMachineRecipe.Input.CODEC
        val encoded = codec.encodeStart(JsonOps.INSTANCE, SimpleMachineRecipe.Input(Items.DIRT, 3)).getOrThrow()
        val input = codec.parse(JsonOps.INSTANCE, encoded).getOrThrow()

        val displayItemStack = input.ingredientStack.getDisplayItemStacks().single()
        assertEquals(Items.DIRT, displayItemStack.item)
        assertEquals(3, displayItemStack.count)
    }
}
