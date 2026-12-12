package miragefairy2024.neoforge

import miragefairy2024.util.CustomIngredient
import miragefairy2024.util.CustomIngredientType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
import net.minecraft.world.item.Item
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.crafting.display.SlotDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.crafting.ICustomIngredient
import net.neoforged.neoforge.common.crafting.IngredientType
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.RegisterEvent
import java.util.stream.Stream

fun <T : CustomIngredient> registerNeoForgeIngredient(modEventBus: IEventBus, type: CustomIngredientType<T>): (T) -> Ingredient {
    lateinit var ingredientType: IngredientType<NeoForgeIngredient<T>>
    fun wrap(value: T) = NeoForgeIngredient(value) { ingredientType }
    ingredientType = IngredientType(type.codec.xmap({ wrap(it) }, { it.value }), type.streamCodec.map({ wrap(it) }, { it.value }))
    modEventBus.addListener(RegisterEvent::class.java) {
        it.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES, type.identifier) { ingredientType }
    }
    return { wrap(it).toVanilla() }
}

private class NeoForgeIngredient<T : CustomIngredient>(val value: T, val typeSupplier: () -> IngredientType<*>) : ICustomIngredient {
    override fun test(stack: ItemStack) = value.test(stack)
    override fun isSimple() = false
    override fun getType() = typeSupplier()
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getItems(): Stream<ItemStack> = value.getMatchingStacks().stream()
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = value.items()
    override fun display(): SlotDisplay = value.display()
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
