package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.registerBlockGeneratedModelGeneration
import miragefairy2024.util.registerComposterInput
import miragefairy2024.util.registerCrossBlockModelGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerSingletonBlockStateGeneration
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction

class TreeSaplingBlockCard(configuration: TreeBlockConfiguration) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = super.createSettings()
        .mapColor(MapColor.PLANT)
        // MIGRATION2612_0 ----- DELETE START ----- //
        .noCollission()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        .noCollision()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        .randomTicks()
        .instabreak()
        .sound(SoundType.GRASS)
        .pushReaction(PushReaction.DESTROY)

    context(_: ModContext)
    override fun init() {
        super.init()

        // レンダリング
        block.registerSingletonBlockStateGeneration()
        block.registerCrossBlockModelGeneration()
        item.registerBlockGeneratedModelGeneration(block)
        // MIGRATION2612_0 ----- DELETE START ----- //
        block.registerCutoutRenderLayer()
        // MIGRATION2612_0 ----- DELETE END ----- //

        // レシピ
        block.registerDefaultLootTableGeneration()
        item.registerComposterInput(0.3F)

    }
}
