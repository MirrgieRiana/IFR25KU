package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.registerBlockFamily
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerDefaultLootTableGeneration
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour

class TreeTrapdoorBlockCard(configuration: TreeBlockConfiguration, private val parent: () -> Block) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createPlankSettings()
        .strength(3.0F)
        .noOcclusion()
        .isValidSpawn { _, _, _, _ -> false }

    context(_: ModContext)
    override fun init() {
        super.init()

        registerBlockFamily(parent, false) { it.trapdoor(block()) }
        block.registerDefaultLootTableGeneration()
        // MIGRATION2612_0 ----- DELETE START ----- //

        // レンダリング
        block.registerCutoutRenderLayer()

        // MIGRATION2612_0 ----- DELETE END ----- //
    }
}
