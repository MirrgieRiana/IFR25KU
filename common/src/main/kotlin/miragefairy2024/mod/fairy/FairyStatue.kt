package miragefairy2024.mod.fairy

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.RenderingProxy
import miragefairy2024.RenderingProxyBlockEntity
import miragefairy2024.lib.SimpleHorizontalFacingBlock
import miragefairy2024.mod.PoemList
import miragefairy2024.mod.PoemType
import miragefairy2024.mod.poem
import miragefairy2024.mod.registerPoem
import miragefairy2024.mod.registerPoemGeneration
import miragefairy2024.mod.text
import miragefairy2024.util.BlockEntityType
import miragefairy2024.util.EMPTY_ITEM_STACK
import miragefairy2024.util.EnJa
import miragefairy2024.util.ItemGroupCard
import miragefairy2024.util.ItemLootPoolEntry
import miragefairy2024.util.LootPool
import miragefairy2024.util.LootTable
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.Registration
import miragefairy2024.util.Translation
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.blockItemPropertiesOf
import miragefairy2024.util.blockPropertiesOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.createItemStack
import miragefairy2024.util.empty
import miragefairy2024.util.enJa
import miragefairy2024.util.generator
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.invoke
import miragefairy2024.util.normal
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.read
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.red
import miragefairy2024.util.register
import miragefairy2024.util.registerChild
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerGeneratedModelGeneration
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerLootTableGeneration
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerRenderingProxyBlockEntityRendererFactory
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.sortedEntrySet
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.store
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.string
import miragefairy2024.util.text
import miragefairy2024.util.times
import miragefairy2024.util.toIdentifier
import miragefairy2024.util.withHorizontalRotation
import mirrg.kotlin.helium.castOrNull
import mirrg.kotlin.java.hydrogen.toOptional
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.BlockItem
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.Item
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.TooltipDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntity
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.block.state.BlockBehaviour
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.pathfinder.PathComputationType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import java.util.Optional
import java.util.function.Consumer
import kotlin.jvm.optionals.getOrNull

object FairyStatue {
    val itemGroupCard = ItemGroupCard(MirageFairy2024.identifier("fairy_statue"), "Fairy Statue", "妖精の像") {
        FairyStatueCard.FAIRY_STATUE.item().createItemStack().also { it.setFairyMotif(motifRegistry.entrySet().random().value) }
    }
    val descriptionTranslation = Translation({ "block.${MirageFairy2024.identifier("fairy_statue").toLanguageKey()}.description" }, "Fairy dream can be obtained", "妖精の夢を獲得可能")
}

class FairyStatueCard(
    path: String,
    val brokenName: EnJa,
    format: EnJa,
    poem: EnJa,
    mapColor: MapColor,
) {
    val identifier = MirageFairy2024.identifier(path)
    // MIGRATION2612_0 ----- DELETE START ----- //
    val block = Registration(BuiltInRegistries.BLOCK, identifier) { FairyStatueBlock(this, BlockBehaviour.Properties.of().mapColor(mapColor).strength(0.5F).noOcclusion()) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val block = Registration(BuiltInRegistries.BLOCK, identifier) { FairyStatueBlock(this, blockPropertiesOf(identifier).mapColor(mapColor).strength(0.5F).noOcclusion()) }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val blockEntityType = Registration(BuiltInRegistries.BLOCK_ENTITY_TYPE, identifier) { BlockEntityType({ pos, state -> FairyStatueBlockEntity(this, pos, state) }, setOf(block.await())) }
    // MIGRATION2612_0 ----- DELETE START ----- //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { FairyStatueBlockItem(this, block.await(), Item.Properties()) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { FairyStatueBlockItem(this, block.await(), blockItemPropertiesOf(identifier)) }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    val formatTranslation = Translation({ identifier.toLanguageKey("block", "format") }, format)
    val poemList = PoemList(0)
        .poem(poem)
        .text(PoemType.DESCRIPTION, text { FairyStatue.descriptionTranslation() })

    companion object {
        val entries = mutableListOf<FairyStatueCard>()

        val FAIRY_STATUE = FairyStatueCard(
            "fairy_statue",
            EnJa("Broken Fairy Statue", "破損した妖精の像"),
            EnJa("%s Statue", "%sの像"),
            EnJa("Mysterious Method of Creation", "その製法は誰にも知られていない"),
            MapColor.METAL,
        ).also { entries += it }
        val GOLDEN_FAIRY_STATUE = FairyStatueCard(
            "golden_fairy_statue",
            EnJa("Broken Fairy Statue", "破損した妖精の像"),
            EnJa("%s Statue", "%sの像"),
            EnJa("Was their hair always this long...?", "妖精の髪が伸びている気がする…"),
            MapColor.GOLD,
        ).also { entries += it }
        val FANTASTIC_FAIRY_STATUE = FairyStatueCard(
            "fantastic_fairy_statue",
            EnJa("Broken Fairy Statue", "破損した妖精の像"),
            EnJa("%s Statue", "%sの像"),
            EnJa("Glossier and more beautiful.", "その翅は艶やかで、本物よりも美しい。"),
            MapColor.COLOR_MAGENTA,
        ).also { entries += it }
    }
}


context(_: ModContext)
fun initFairyStatue() {

    FairyStatue.itemGroupCard.init()

    FairyStatue.descriptionTranslation.enJa()

    Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("fairy_statue")) { FairyStatueBlock.CODEC }.register()

    FairyStatueCard.entries.forEach { card ->

        // 登録
        card.block.register()
        card.blockEntityType.register()
        card.item.register()

        // アイテムグループ
        card.item.registerItemGroup(FairyStatue.itemGroupCard) {
            motifRegistry.sortedEntrySet.map { card.item().createItemStack().also { itemStack -> itemStack.setFairyMotif(it.value) } }
        }

        // レンダリング
        card.block.registerVariantsBlockStateGeneration { normal("block/" * card.block().getIdentifier()).withHorizontalRotation(HorizontalDirectionalBlock.FACING) }
        card.block.registerModelGeneration {
            ModelData(
                parent = MirageFairy2024.identifier("block/fairy_statue_template"),
                textures = ModelTexturesData(
                    "particle" to ("block/" * card.identifier * "_base").string,
                    "case" to ("block/" * card.identifier * "_case").string,
                    "base" to ("block/" * card.identifier * "_base").string,
                    "end" to ("block/" * card.identifier * "_end").string,
                ),
            )
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        card.block.registerCutoutRenderLayer()
        // MIGRATION2612_0 ----- DELETE END ----- //
        card.blockEntityType.registerRenderingProxyBlockEntityRendererFactory()
        card.item.registerGeneratedModelGeneration()

        // 翻訳
        card.block.enJa(card.brokenName)
        card.formatTranslation.enJa()
        card.item.registerPoem(card.poemList)
        card.item.registerPoemGeneration(card.poemList)

        // タグ
        BlockTags.MINEABLE_WITH_PICKAXE.generator.registerChild(card.block)

        // ドロップ
        card.block.registerLootTableGeneration { provider, _ ->
            LootTable(
                LootPool(ItemLootPoolEntry(card.item())) {
                    setRolls(ConstantValue.exactly(1.0F))
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY).include(FAIRY_MOTIF_DATA_COMPONENT_TYPE))
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(FAIRY_MOTIF_DATA_COMPONENT_TYPE))
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                    provider.applyExplosionCondition(card.item(), this)
                },
            )
        }

    }

}


class FairyStatueBlock(private val card: FairyStatueCard, settings: Properties) : SimpleHorizontalFacingBlock(settings), EntityBlock, FairyDreamProviderBlock {
    companion object {
        val CODEC: MapCodec<FairyStatueBlock> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                Identifier.CODEC.xmap(
                    { identifier -> FairyStatueCard.entries.first { it.identifier == identifier } },
                    { card -> card.identifier },
                ).fieldOf("type").forGetter { it.card },
                propertiesCodec(),
            ).apply(instance, ::FairyStatueBlock)
        }
        private val SHAPE: VoxelShape = box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0)
    }

    override fun codec() = CODEC

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = FairyStatueBlockEntity(card, pos, state)

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun triggerEvent(state: BlockState, level: Level, pos: BlockPos, type: Int, data: Int): Boolean {
        super.triggerEvent(state, level, pos, type, data)
        val blockEntity = level.getBlockEntity(pos) ?: return false
        return blockEntity.triggerEvent(type, data)
    }

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, itemStack: ItemStack) {
        super.setPlacedBy(level, pos, state, placer, itemStack)
        if (level.isClientSide()) return
        val blockEntity = level.getBlockEntity(pos) as? FairyStatueBlockEntity ?: return
        blockEntity.setMotif(itemStack.getFairyMotif())
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType) = false

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) = SHAPE

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState): ItemStack {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState, includeData: Boolean): ItemStack {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        return asItem().createItemStack().also { itemStack -> itemStack.setFairyMotif(level.getBlockEntity(pos).castOrNull<FairyStatueBlockEntity>()?.getMotif()) }
    }

    override fun getFairyDreamMotifs(level: Level, blockPos: BlockPos): List<Motif> {
        val blockEntity = level.getBlockEntity(blockPos) as? FairyStatueBlockEntity ?: return listOf()
        return blockEntity.getMotif()?.let { listOf(it) } ?: listOf()
    }

}

class FairyStatueBlockEntity(card: FairyStatueCard, pos: BlockPos, state: BlockState) : BlockEntity(card.blockEntityType(), pos, state), RenderingProxyBlockEntity {
    companion object {
        private val INVALID_ITEM_STACK = EMPTY_ITEM_STACK
    }

    private var motif: Motif? = null
    private var itemStackCache: ItemStack? = null

    fun getMotif() = motif

    fun setMotif(motif: Motif?) {
        this.motif = motif
        itemStackCache = motif?.createFairyItemStack()
        setChanged()
    }


    private class Data {
        var motifId: Optional<String> = Optional.empty()

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.STRING.optionalFieldOf("Motif").orElse(Optional.empty()).forGetter { it.motifId },
                ).apply(instance) { motifId ->
                    val data = Data()
                    data.motifId = motifId
                    data
                }
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(nbt, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val data = Data()
        data.motifId = getMotif()?.getIdentifier()?.string.toOptional()
        // MIGRATION2612_0 ----- DELETE START ----- //
        nbt.store(Data.CODEC, data, registries)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        output.store(Data.CODEC, data)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(nbt, registries)
        val data = nbt.read(Data.CODEC, registries)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        val data: Data = input.read(Data.CODEC).orElseThrow()
    // MIGRATION2612_0 +++++ ADD END +++++ */
        setMotif(data.motifId.getOrNull()?.toIdentifier()?.toFairyMotif())
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): Packet<ClientGamePacketListener>? = ClientboundBlockEntityDataPacket.create(this)


    override fun render(renderingProxy: RenderingProxy, tickDelta: Float, light: Int, overlay: Int) {
        renderingProxy.stack {
            renderingProxy.translate(8.0 / 16.0, 5.5 / 16.0, 8.0 / 16.0)
            renderingProxy.rotateY(-(blockState[HorizontalDirectionalBlock.FACING].get2DDataValue() * 90) / 180F * Math.PI.toFloat())
            renderingProxy.renderItemStack(itemStackCache ?: INVALID_ITEM_STACK)
        }
    }

}


class FairyStatueBlockItem(private val card: FairyStatueCard, block: Block, settings: Properties) : BlockItem(block, settings), FairyDreamProviderItem {

    override fun getName(stack: ItemStack) = stack.getFairyMotif()?.let { text { card.formatTranslation(it.displayName) } } ?: super.getName(stack).red

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val builder = Consumer<Component> { tooltipComponents += it }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val motif = stack.getFairyMotif() ?: return
        val fairyItemStack = motif.createFairyItemStack()

        builder.accept(text { empty() })
        // MIGRATION2612_0 ----- DELETE START ----- //
        fairyItemStack.item.appendHoverText(fairyItemStack, context, tooltipComponents, tooltipFlag)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        fairyItemStack.item.appendHoverText(fairyItemStack, context, display, builder, tooltipFlag)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getFairyDreamMotifs(itemStack: ItemStack) = itemStack.getFairyMotif()?.let { listOf(it) } ?: listOf()

}
