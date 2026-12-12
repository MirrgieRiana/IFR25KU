package miragefairy2024.mod.magicplant.contents.magicplants

val SimpleMagicPlantCard<*>.maxAgedBlockState get() = this.block().withAge(this.block().maxAge)
