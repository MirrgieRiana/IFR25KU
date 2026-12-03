package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.ModContext
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.migration.noCollission__MIGRATION2612_879_ReplaceMethod
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.util.registerBlockFamily
import miragefairy2024.util.registerDefaultLootTableGeneration
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.model.TexturedModel
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.model.TexturedModel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.PushReaction

class TreePlanksPressurePlateBlockCard(configuration: TreeBlockConfiguration, private val parent: () -> Block) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createPlankSettings(sound = false)
        .forceSolidOn()
        .noCollission__MIGRATION2612_879_ReplaceMethod()
        .strength(0.5F)
        .pushReaction(PushReaction.DESTROY)

    context(_: ModContext)
    override fun init() {
        super.init()

        registerBlockFamily(TexturedModel.CUBE, parent) { it.pressurePlate(block()) }
        block.registerDefaultLootTableGeneration()

    }
}
