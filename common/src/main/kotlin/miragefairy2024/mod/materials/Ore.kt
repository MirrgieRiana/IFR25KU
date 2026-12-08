package miragefairy2024.mod.materials

import miragefairy2024.util.EnJa
import miragefairy2024.util.toBlockTag
import miragefairy2024.util.toIngredient
import miragefairy2024.util.toItemTag
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

data class Ore(val shape: Shape, val material: Material)

val Ore.title get() = EnJa("${this.material.prefix.en} ${this.shape.title.en}", "${this.material.prefix.ja}の${this.shape.title.ja}")
val Ore.tag get() = Identifier.fromNamespaceAndPath("c", "${this.shape.path}/${this.material.path}").toItemTag()
val Ore.blockTag get() = Identifier.fromNamespaceAndPath("c", "${this.shape.path}/${this.material.path}").toBlockTag()
val Ore.ingredient get() = this.tag.toIngredient()
fun tagOf(shape: Shape, material: Material) = Ore(shape, material).tag
fun ingredientOf(shape: Shape, material: Material) = Ore(shape, material).ingredient
