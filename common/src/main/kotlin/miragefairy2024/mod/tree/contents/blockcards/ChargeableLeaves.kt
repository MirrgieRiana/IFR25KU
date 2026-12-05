package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.mod.tree.contents.ChargeableLeavesBlock
import miragefairy2024.mod.tree.contents.createChargedChargeableLeavesBlockModel
import miragefairy2024.mod.tree.contents.createUnchargedChargeableLeavesBlockModel
import miragefairy2024.util.BlockStateVariant
import miragefairy2024.util.ModelData
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.propertiesOf
import miragefairy2024.util.registerFoliageColorProvider
import miragefairy2024.util.registerModelDataModelGeneration
import miragefairy2024.util.registerRedirectColorProvider
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.times
import miragefairy2024.util.with
import net.minecraft.world.item.Item

class TreeChargeableLeavesBlockCard(configuration: TreeBlockConfiguration, sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) : AbstractTreeLeavesBlockCard(configuration, sapling, extraDrop) {
    context(_: ModContext)
    override fun init() {
        super.init()
        block.registerFoliageColorProvider()
        item.registerRedirectColorProvider()
        block.registerVariantsBlockStateGeneration {
            val normal = BlockStateVariant(model = "block/" * block().getIdentifier())
            listOf(
                propertiesOf(ChargeableLeavesBlock.CHARGED with true) with normal.with(model = "block/charged_" * block().getIdentifier()),
                propertiesOf(ChargeableLeavesBlock.CHARGED with false) with normal.with(model = "block/uncharged_" * block().getIdentifier()),
            )
        }
        registerModelDataModelGeneration({ "block/charged_" * block().getIdentifier() }) { createChargedChargeableLeavesBlockModel(block()) }
        registerModelDataModelGeneration({ "block/uncharged_" * block().getIdentifier() }) { createUnchargedChargeableLeavesBlockModel(block()) }
        registerModelDataModelGeneration({ "item/" * identifier }) {
            ModelData(parent = "block/charged_" * identifier)
        }
    }
}
