package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.ItemTint
// MIGRATION2612_0 +++++ ADD END +++++ */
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
import miragefairy2024.util.registerModelGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerRedirectColorProvider
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.times
import miragefairy2024.util.with
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.FoliageColor
// MIGRATION2612_0 +++++ ADD END +++++ */

class TreeChargeableLeavesBlockCard(configuration: TreeBlockConfiguration, sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) : AbstractTreeLeavesBlockCard(configuration, sapling, extraDrop) {
    context(_: ModContext)
    override fun init() {
        super.init()
        block.registerFoliageColorProvider()
        // MIGRATION2612_0 ----- DELETE START ----- //
        item.registerRedirectColorProvider()
        // MIGRATION2612_0 ----- DELETE END ----- //
        block.registerVariantsBlockStateGeneration {
            val normal = BlockStateVariant(model = "block/" * block().getIdentifier())
            listOf(
                propertiesOf(ChargeableLeavesBlock.CHARGED with true) with normal.with(model = "block/charged_" * block().getIdentifier()),
                propertiesOf(ChargeableLeavesBlock.CHARGED with false) with normal.with(model = "block/uncharged_" * block().getIdentifier()),
            )
        }
        registerModelGeneration({ "block/charged_" * block().getIdentifier() }) { createChargedChargeableLeavesBlockModel(block()) }
        registerModelGeneration({ "block/uncharged_" * block().getIdentifier() }) { createUnchargedChargeableLeavesBlockModel(block()) }
        // MIGRATION2612_0 ----- DELETE START ----- //
        item.registerModelGeneration { ModelData(parent = "block/charged_" * identifier) }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        item.registerModelGeneration(ItemTint.Constant(FoliageColor.FOLIAGE_DEFAULT)) { ModelData(parent = "block/charged_" * identifier) }
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}
