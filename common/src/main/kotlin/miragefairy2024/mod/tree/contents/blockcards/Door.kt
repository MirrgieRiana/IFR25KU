package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.registerBlockFamily
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerLootTableGeneration
import net.minecraft.world.item.DoubleHighBlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.PushReaction

class TreeDoorBlockCard(configuration: TreeBlockConfiguration, private val parent: () -> Block) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createPlankSettings()
        .strength(3.0F)
        .noOcclusion()
        .pushReaction(PushReaction.DESTROY)

    override suspend fun createItem(block: Block, properties: Item.Properties) = DoubleHighBlockItem(block, properties)

    context(_: ModContext)
    override fun init() {
        super.init()

        registerBlockFamily(parent, false) { it.door(block()) }
        block.registerLootTableGeneration { it, _ -> it.createDoorTable(block()) }
        // MIGRATION2612_0 ----- DELETE START ----- //

        // レンダリング
        block.registerCutoutRenderLayer()

        // MIGRATION2612_0 ----- DELETE END ----- //
    }
}
