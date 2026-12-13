package miragefairy2024.mod.materials

import miragefairy2024.util.EnJa
import miragefairy2024.util.identifierOf
import miragefairy2024.util.toBlockTag
import miragefairy2024.util.toIngredient
import miragefairy2024.util.toItemTag
import net.minecraft.core.HolderGetter
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient

data class Ore(val shape: Shape, val material: Material)

val Ore.title get() = EnJa("${this.material.prefix.en} ${this.shape.title.en}", "${this.material.prefix.ja}の${this.shape.title.ja}")
val Ore.tag get() = identifierOf("c", "${this.shape.path}/${this.material.path}").toItemTag()
val Ore.blockTag get() = identifierOf("c", "${this.shape.path}/${this.material.path}").toBlockTag()
val Ore.ingredient get() = this.tag.toIngredient()
// MIGRATION2612_0 ----- DELETE START ----- //
fun Ore.ingredient(items: HolderGetter<Item>) = this.tag.toIngredient()
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Ore.ingredient(items: HolderGetter<Item>): Ingredient = Ingredient.of(items.getOrThrow(this.tag))
// MIGRATION2612_0 +++++ ADD END +++++ */
fun tagOf(shape: Shape, material: Material) = Ore(shape, material).tag
fun ingredientOf(shape: Shape, material: Material) = Ore(shape, material).ingredient
