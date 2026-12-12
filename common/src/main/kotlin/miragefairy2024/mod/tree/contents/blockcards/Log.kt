package miragefairy2024.mod.tree.contents.blockcards

import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.TreeBlockConfiguration
import miragefairy2024.mod.tree.createBaseWoodSetting
import miragefairy2024.platformProxy
import miragefairy2024.util.identifierOf
import miragefairy2024.util.on
import miragefairy2024.util.registerDefaultLootTableGeneration
import miragefairy2024.util.registerFlammable
import miragefairy2024.util.registerShapedRecipeGeneration
import mirrg.kotlin.gson.hydrogen.jsonElement
import mirrg.kotlin.gson.hydrogen.jsonObject
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour

abstract class AbstractTreeLogBlockCard(configuration: TreeBlockConfiguration) : TreeBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = createBaseWoodSetting().strength(2.0F)

    context(_: ModContext)
    override fun init() {
        super.init()

        // レシピ
        block.registerDefaultLootTableGeneration()

        // 性質
        block.registerFlammable(5, 5)

    }

    context(_: ModContext)
    protected fun registerLogWithHorizontalBlockModelGeneration() = DataGenerationEvents.onGenerateLogWithHorizontalBlockModel { block() }

    context(_: ModContext)
    protected fun registerWoodBlockModelGeneration(parent: () -> Block) = DataGenerationEvents.onGenerateWoodBlockModel { Pair(parent(), block()) }

    context(_: ModContext)
    protected fun initWood(input: () -> Item) {
        registerShapedRecipeGeneration(item, 3) {
            pattern("##")
            pattern("##")
            define('#', input())
        } on input
    }

    context(_: ModContext)
    protected fun initStripped(input: () -> Block) {
        ModEvents.onInitialize {
            platformProxy!!.registerStrippable(input(), block())
        }
        DataGenerationEvents.onGenerateDataMap { it, _ ->
            it.accept(
                Registries.BLOCK,
                identifierOf("neoforge", "strippables"),
                BuiltInRegistries.BLOCK.getResourceKey(input()).orElseThrow(),
                jsonObject("stripped_block" to BuiltInRegistries.BLOCK.getKey(block()).toString().jsonElement),
            )
        }
    }
}

class TreeStrippedLogBlockCard(configuration: TreeBlockConfiguration, private val log: () -> TreeBlockCard) : AbstractTreeLogBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = super.createSettings().mapColor { configuration.tree.getPlankMapColor() }

    context(_: ModContext)
    override fun init() {
        super.init()
        registerLogWithHorizontalBlockModelGeneration()
        initStripped { log().block() }
    }
}

class TreeWoodBlockCard(configuration: TreeBlockConfiguration, private val log: () -> TreeBlockCard) : AbstractTreeLogBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = super.createSettings().mapColor { configuration.tree.getWoodMapColor() }

    context(_: ModContext)
    override fun init() {
        super.init()
        registerWoodBlockModelGeneration { log().block() }
        initWood { log().item() }
    }
}

class TreeStrippedWoodBlockCard(configuration: TreeBlockConfiguration, private val strippedLog: () -> TreeBlockCard, private val wood: () -> TreeBlockCard) : AbstractTreeLogBlockCard(configuration) {
    override fun createSettings(): BlockBehaviour.Properties = super.createSettings().mapColor { configuration.tree.getPlankMapColor() }

    context(_: ModContext)
    override fun init() {
        super.init()
        registerWoodBlockModelGeneration { strippedLog().block() }
        initStripped { wood().block() }
        initWood { strippedLog().item() }
    }
}
