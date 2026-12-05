package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.mod.tree.createBaseWoodSetting
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.normal
import miragefairy2024.util.registerFlammable
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.times
import miragefairy2024.util.withHorizontalRotation
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.BlockBehaviour

abstract class TreeHorizontalFacingLogBlockCard(configuration: TreeBlockConfiguration, protected val log: () -> TreeBlockCard) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createBaseWoodSetting().strength(2.0F).mapColor(configuration.tree.getPlankMapColor())

    context(_: ModContext)
    override fun init() {
        super.init()

        // レンダリング
        block.registerVariantsBlockStateGeneration { normal("block/" * block().getIdentifier()).withHorizontalRotation(HorizontalDirectionalBlock.FACING) }
        DataGenerationEvents.onGenerateCubeOrientableBlockModel {
            Pair(
                "block/" * block().getIdentifier(),
                Triple(
                    "block/" * log().block().getIdentifier() * "_top",
                    "block/" * log().block().getIdentifier(),
                    "block/" * block().getIdentifier(),
                ),
            )
        }

        // 性質
        block.registerFlammable(5, 5)

    }
}
