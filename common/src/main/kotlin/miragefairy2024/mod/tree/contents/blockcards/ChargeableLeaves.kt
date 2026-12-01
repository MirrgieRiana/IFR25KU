package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.isModelDataGeneration
import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.mod.tree.contents.ChargeableLeavesBlock
import miragefairy2024.mod.tree.contents.chargedChargeableLeavesTexturedModelFactory
import miragefairy2024.mod.tree.contents.unchargedChargeableLeavesTexturedModelFactory
import miragefairy2024.util.BlockStateVariant
import miragefairy2024.util.Model
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.propertiesOf
import miragefairy2024.util.registerFoliageColorProvider
import miragefairy2024.util.registerModelGeneration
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
        if (isModelDataGeneration) registerModelGeneration({ "block/charged_" * block().getIdentifier() }, { chargedChargeableLeavesTexturedModelFactory.get(block()) })
        if (isModelDataGeneration) registerModelGeneration({ "block/uncharged_" * block().getIdentifier() }, { unchargedChargeableLeavesTexturedModelFactory.get(block()) })
        if (isModelDataGeneration) item.registerModelGeneration(Model("block/charged_" * identifier))
    }
}
