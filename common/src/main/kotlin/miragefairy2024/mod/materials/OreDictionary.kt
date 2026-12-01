package miragefairy2024.mod.materials

import miragefairy2024.ModContext
import miragefairy2024.util.enJa

context(_: ModContext)
fun initOreDictionary() {

    val itemOres = MaterialCard.entries.mapNotNull { it.ore }
    val blockOres = BlockMaterialCard.entries.mapNotNull { it.ore }

    itemOres.distinct().forEach {
        it.tag.enJa(it.title)
    }
    itemOres.distinct().map { it.shape }.distinct().forEach {
        it.tag.enJa(it.title)
    }

    blockOres.distinct().forEach {
        it.blockTag.enJa(it.title)
    }
    blockOres.distinct().map { it.shape }.distinct().forEach {
        it.blockTag.enJa(it.title)
    }

}
