package miragefairy2024.mod.materials

import miragefairy2024.ModContext
import miragefairy2024.util.enJa

context(_: ModContext)
fun initOreDictionary() {

    val oreOres = OreCard.entries.mapNotNull { it.ore }

    val itemOres = (MaterialCard.entries.mapNotNull { it.ore } + oreOres).distinct()
    itemOres.forEach {
        it.tag.enJa(it.title)
    }
    itemOres.map { it.shape }.distinct().forEach {
        it.tag.enJa(it.title)
    }

    val blockOres = (BlockMaterialCard.entries.mapNotNull { it.ore } + oreOres).distinct()
    blockOres.forEach {
        it.blockTag.enJa(it.title)
    }
    blockOres.map { it.shape }.distinct().forEach {
        it.blockTag.enJa(it.title)
    }

}
