package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.Model
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerSingletonBlockStateGeneration
import miragefairy2024.util.times
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.model.TexturedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.model.TexturedModel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item

class TreeLeavesBlockCard(configuration: TreeBlockConfiguration, sapling: () -> TreeBlockCard, extraDrop: (() -> Item)?) : AbstractTreeLeavesBlockCard(configuration, sapling, extraDrop) {
    context(_: ModContext)
    override fun init() {
        super.init()
        block.registerSingletonBlockStateGeneration()
        if (isModelDataGeneration) block.registerModelGeneration(TexturedModel.LEAVES)
        if (isModelDataGeneration) item.registerModelGeneration(Model("block/" * identifier))
    }
}
