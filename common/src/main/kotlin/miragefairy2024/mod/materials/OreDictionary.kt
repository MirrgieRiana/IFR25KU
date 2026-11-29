package miragefairy2024.mod.materials

import miragefairy2024.ModContext
import miragefairy2024.util.enJa

context(_: ModContext)
fun initOreDictionary() {

    MaterialCard.entries.mapNotNull { it.ore }.distinct().forEach {
        it.tag.enJa(it.title)
    }
    MaterialCard.entries.mapNotNull { it.ore }.distinct().map { it.shape }.distinct().forEach {
        it.tag.enJa(it.title)
    }

    BlockMaterialCard.entries.mapNotNull { it.ore }.distinct().forEach {
        it.blockTag.enJa(it.title)
    }
    BlockMaterialCard.entries.mapNotNull { it.ore }.distinct().map { it.shape }.distinct().forEach {
        it.blockTag.enJa(it.title)
    }

}
