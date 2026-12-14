package miragefairy2024.util

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.HolderGetter
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient

fun TagKey<Item>.toIngredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(items.getOrThrow(this))
// MIGRATION2612_0 +++++ ADD END +++++ */
