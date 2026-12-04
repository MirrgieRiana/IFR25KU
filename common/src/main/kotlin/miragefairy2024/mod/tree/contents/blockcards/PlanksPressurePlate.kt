package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.registerBlockFamily
import miragefairy2024.util.registerDefaultLootTableGeneration
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.PushReaction

class TreePlanksPressurePlateBlockCard(configuration: TreeBlockConfiguration, private val parent: () -> Block) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createPlankSettings(sound = false)
        .forceSolidOn()
        // MIGRATION2612_0 ----- DELETE START ----- //
        .noCollission()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        .noCollision()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        .strength(0.5F)
        .pushReaction(PushReaction.DESTROY)

    context(_: ModContext)
    override fun init() {
        super.init()

        registerBlockFamily(parent, false) { it.pressurePlate(block()) }
        block.registerDefaultLootTableGeneration()

    }
}
