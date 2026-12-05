package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.Model
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.registerModelDataModelGeneration
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerSingletonBlockStateGeneration
import miragefairy2024.util.string
import miragefairy2024.util.times
import net.minecraft.world.item.Item

class TreeLeavesBlockCard(configuration: TreeBlockConfiguration, sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) : AbstractTreeLeavesBlockCard(configuration, sapling, extraDrop) {
    context(_: ModContext)
    override fun init() {
        super.init()
        block.registerSingletonBlockStateGeneration()
        block.registerModelDataModelGeneration {
            ModelData(
                parent = ResourceLocation("minecraft", "block/leaves"),
                textures = ModelTexturesData("all" to ("block/" * block().getIdentifier()).string),
            )
        }
        item.registerModelGeneration(Model("block/" * identifier))
    }
}
