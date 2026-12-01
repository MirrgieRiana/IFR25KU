package miragefairy2024.mod.materials

import net.minecraft.world.item.Item
import net.minecraft.core.HolderGetter
import miragefairy2024.util.EnJa
import miragefairy2024.util.Identifier
import miragefairy2024.util.toBlockTag
import miragefairy2024.util.toIngredient
import miragefairy2024.util.toItemTag

data class Ore(val shape: Shape, val material: Material)

val Ore.title get() = EnJa("${this.material.prefix.en} ${this.shape.title.en}", "${this.material.prefix.ja}の${this.shape.title.ja}")
val Ore.tag get() = Identifier("c", "${this.shape.path}/${this.material.path}").toItemTag()
val Ore.blockTag get() = Identifier("c", "${this.shape.path}/${this.material.path}").toBlockTag()
fun Ore.ingredient(items: HolderGetter<Item>) = this.tag.toIngredient(items)
fun tagOf(shape: Shape, material: Material) = Ore(shape, material).tag
fun ingredientOf(shape: Shape, material: Material, items: HolderGetter<Item>) = Ore(shape, material).ingredient(items)
