package miragefairy2024.mod.materials

import miragefairy2024.util.EnJa
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.toBlockTag
import miragefairy2024.util.toItemTag

enum class Shape(val path: String, val title: EnJa) {
    TINY_DUST("tiny_dusts", EnJa("Tiny Dusts", "微粉")),
    DUST("dusts", EnJa("Dusts", "粉")),
    NUGGET("nuggets", EnJa("Nuggets", "塊")),
    INGOT("ingots", EnJa("Ingots", "インゴット")),
    ROD("rods", EnJa("Rods", "棒")),
    GEM("gems", EnJa("Gems", "ジェム")),
    ORE("ores", EnJa("Ores", "鉱石")),
    SHARD("shards", EnJa("Shards", "欠片")),
    STORAGE_BLOCKS("storage_blocks", EnJa("Storage Blocks", "保管用ブロック")),

    /** 原石 */
    RAW_MATERIAL("raw_materials", EnJa("Raw Materials", "原石")),

    /** ブロック */
    STORAGE_BLOCK("storage_blocks", EnJa("Blocks", "ブロック")),
}

val Shape.tag get() = ResourceLocation("c", this.path).toItemTag()
val Shape.blockTag get() = ResourceLocation("c", this.path).toBlockTag()
