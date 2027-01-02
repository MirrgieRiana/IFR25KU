package miragefairy2024.mod

import miragefairy2024.mod.fairy.Motif
import miragefairy2024.mod.fairy.getFairyCondensation
import miragefairy2024.mod.fairy.getFairyMotif
import miragefairy2024.mod.fairy.getNiceCondensation
import miragefairy2024.mod.fairyquest.getFairyQuestRecipe
import miragefairy2024.mod.magicplant.getTraitStacks
import mirrg.kotlin.hydrogen.argbOf
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack

sealed interface ItemTint {
    fun getColor(itemStack: ItemStack): Int

    class Constant(val color: Int) : ItemTint {
        override fun getColor(itemStack: ItemStack) = color
    }

    enum class Fairy : ItemTint, StringRepresentable {
        SKIN, FRONT, BACK, HAIR, DRESS;

        override fun getSerializedName() = this.name.lowercase()

        override fun getColor(itemStack: ItemStack): Int {
            fun motifColor(getColor: (Motif) -> Int): Int {
                val motif = itemStack.getFairyMotif() ?: return 0xFFFF00FF.toInt()
                return argbOf(0xFF, getColor(motif))
            }

            return when (this) {
                SKIN -> motifColor { it.skinColor }
                FRONT -> motifColor { it.frontColor }
                BACK -> motifColor { it.backColor }
                HAIR -> motifColor { it.hairColor }
                DRESS -> {
                    val condensation = itemStack.getFairyCondensation()
                    when (getNiceCondensation(condensation).first) {
                        0 -> 0xFFFF8E8E.toInt() // 赤
                        1 -> 0xFFB90000.toInt()
                        2 -> 0xFFAAAAFF.toInt() // 青
                        3 -> 0xFF0000FF.toInt()
                        4 -> 0xFF00D100.toInt() // 緑
                        5 -> 0xFF007A00.toInt()
                        6 -> 0xFFFFFF60.toInt() // 黄色
                        7 -> 0xFF919100.toInt()
                        8 -> 0xFF00D1D1.toInt() // 水色
                        9 -> 0xFF009E9E.toInt()
                        10 -> 0xFFFF87FF.toInt() // マゼンタ
                        11 -> 0xFFDB00DB.toInt()
                        12 -> 0xFFFFBB77.toInt() // オレンジ
                        13 -> 0xFFCE6700.toInt()
                        14 -> 0xFF66FFB2.toInt() // 草
                        15 -> 0xFF00B758.toInt()
                        16 -> 0xFFD1A3FF.toInt() // 紫
                        17 -> 0xFFA347FF.toInt()
                        18 -> 0xFFCECECE.toInt() // 灰色
                        19 -> 0xFF919191.toInt()
                        else -> 0xFF333333.toInt()
                    }
                }
            }
        }
    }

    object FairyQuest : ItemTint {
        override fun getColor(itemStack: ItemStack) = itemStack.getFairyQuestRecipe()?.color?.let { argbOf(0xFF, it) } ?: 0xFFFF00FF.toInt()
    }

    object Trait : ItemTint {
        override fun getColor(itemStack: ItemStack): Int {
            val traitStack = itemStack.getTraitStacks()?.traitStackList?.firstOrNull() ?: return -1
            return argbOf(0xFF, traitStack.trait.primaryEffect.color)
        }
    }
}
