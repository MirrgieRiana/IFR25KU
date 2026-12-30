package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dev.architectury.registry.fuel.FuelRegistry
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.lib.BlockEntityStorage
import miragefairy2024.lib.MachineScreenHandler
import miragefairy2024.lib.ProxyBlockEntityStorage
import miragefairy2024.mod.PoemList
import miragefairy2024.mod.fairybuilding.FairyBuildingCard
import miragefairy2024.mod.materials.BlockMaterialCard
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.poem
import miragefairy2024.util.AdvancementCard
import miragefairy2024.util.AdvancementCardType
import miragefairy2024.util.EnJa
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.Registration
import miragefairy2024.util.createEmptyModel
import miragefairy2024.util.createItemStack
import miragefairy2024.util.generator
import miragefairy2024.util.get
import miragefairy2024.util.getIdentifier
import miragefairy2024.util.immediateSuccessInteractionResultOf
import miragefairy2024.util.isIn
import miragefairy2024.util.isNotIn
import miragefairy2024.util.normal
import miragefairy2024.util.on
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.read
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.register
import miragefairy2024.util.registerChild
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.registerCutoutRenderLayer
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.registerLootTableGeneration
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerShapedRecipeGeneration
import miragefairy2024.util.registerVariantsBlockStateGeneration
import miragefairy2024.util.rotateY90
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.store
// MIGRATION2612_0 ----- DELETE END ----- //
import miragefairy2024.util.string
import miragefairy2024.util.times
import miragefairy2024.util.with
import miragefairy2024.util.withHorizontalRotation
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.HolderLookup
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.core.registries.BuiltInRegistries
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.util.RandomSource
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.level.LevelAccessor
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ScheduledTickAccess
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.pathfinder.PathComputationType
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

object AthanorCard : SimpleMachineCard<AthanorBlock, AthanorBlockEntity, AthanorScreenHandler, AthanorRecipe>() {
    override fun createIdentifier() = MirageFairy2024.identifier("athanor")
    override fun createName() = EnJa("Athanor", "アタノール")
    override fun createPoemList() = PoemList(2).poem(EnJa("Long-term heating by fuel tower", "天をつらぬく燃料塔。")) // 油脂、灰、そして金属塩。 // 時空に聳えるフロギストン。
    override fun createBlockSettings(): BlockBehaviour.Properties = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F, 6.0F).noOcclusion().lightLevel { if (it[BlockStateProperties.LIT]) 12 else 0 }
    override fun createBlock() = AthanorBlock(this)
    override fun createBlockEntityAccessor() = BlockEntityAccessor(::AthanorBlockEntity)
    override fun createScreenHandler(arguments: MachineScreenHandler.Arguments) = AthanorScreenHandler(this, arguments)
    override val guiWidth = 176
    override val guiHeight = 174

    override val inputSlots = listOf(
        SlotConfiguration(40, 17, setOf(Direction.NORTH), setOf()),
        SlotConfiguration(18, 39, setOf(Direction.WEST), setOf()),
        SlotConfiguration(62, 39, setOf(Direction.EAST), setOf()),
        SlotConfiguration(40, 61, setOf(Direction.SOUTH), setOf()),
    )
    val fuelSlot = object : SlotConfiguration(40, 39, setOf(Direction.UP), setOf()) {
        override fun isValid(itemStack: ItemStack, level: Level) = getFuelValue(itemStack, level) != 0
    }
    override val outputSlots = listOf(
        SlotConfiguration(120, 30, setOf(), setOf(Direction.DOWN)),
        SlotConfiguration(138, 30, setOf(), setOf(Direction.DOWN)),
        SlotConfiguration(120, 48, setOf(), setOf(Direction.DOWN)),
        SlotConfiguration(138, 48, setOf(), setOf(Direction.DOWN)),
    )
    override val slots = inputSlots + fuelSlot + outputSlots

    val FUEL_PROPERTY = FairyBuildingCard.PropertyConfiguration<AthanorBlockEntity>({ fuel }, { fuel = it })
    val FUEL_MAX_PROPERTY = FairyBuildingCard.PropertyConfiguration<AthanorBlockEntity>({ fuelMax }, { fuelMax = it })
    override val properties = super.properties + FUEL_PROPERTY + FUEL_MAX_PROPERTY

    override val recipeType = AthanorRecipeCard.type

    // MIGRATION2612_0 ----- DELETE START ----- //
    @Suppress("UNUSED_PARAMETER")
    fun getFuelValue(itemStack: ItemStack, level: Level) = FuelRegistry.get(itemStack)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun getFuelValue(itemStack: ItemStack, level: Level) = FuelRegistry.get(itemStack, null, level.fuelValues())
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun createAdvancement() = AdvancementCard(
        identifier = identifier,
        context = AdvancementCard.Sub { MaterialCard.FAIRY_CRYSTAL.advancement!!.await() },
        icon = { item().createItemStack() },
        name = EnJa("Magical Furnace", "魔法の炉"),
        description = EnJa("Craft an Athanor from a Fairy Pot, Fairy Ceramic Bricks, and a few other materials", "妖精のポット、妖精のセラミックレンガ、およびいくつかの素材からアタノールを作る"),
        criterion = AdvancementCard.hasItem(item),
        type = AdvancementCardType.NORMAL,
    )

    context(_: ModContext)
    override fun init() {
        super.init()

        Registration(BuiltInRegistries.BLOCK_TYPE, MirageFairy2024.identifier("athanor")) { AthanorBlock.CODEC }.register()

        registerModelGeneration({ "block/" * identifier * "_lit" }) {
            ModelData(
                parent = "block/" * identifier,
                textures = ModelTexturesData("main" to ("block/" * identifier * "_lit").string),
            )
        }
        registerModelGeneration({ "block/" * identifier * "_top" }) { createEmptyModel("block/" * BlockMaterialCard.FAIRY_CERAMIC_BRICKS.identifier) }
        registerModelGeneration({ "block/" * identifier * "_top_lit" }) { createEmptyModel("block/" * BlockMaterialCard.FAIRY_CERAMIC_BRICKS.identifier) }

        // MIGRATION2612_0 ----- DELETE START ----- //
        block.registerCutoutRenderLayer()

        // MIGRATION2612_0 ----- DELETE END ----- //
        BlockTags.MINEABLE_WITH_PICKAXE.generator.registerChild(block)
        BlockTags.NEEDS_STONE_TOOL.generator.registerChild(block)

        registerShapedRecipeGeneration(item) {
            pattern("BIB")
            pattern("BPB")
            pattern("BFB")
            define('B', BlockMaterialCard.FAIRY_CERAMIC_BRICKS.item)
            define('I', Items.HOPPER)
            define('P', MaterialCard.FAIRY_POT.item)
            define('F', Items.FURNACE)
        } on MaterialCard.FAIRY_POT.item
    }

    context(_: ModContext)
    override fun registerBlockStateGeneration() {
        block.registerVariantsBlockStateGeneration {
            normal("block/" * block().getIdentifier())
                .withHorizontalRotation(HorizontalDirectionalBlock.FACING)
                .with(AthanorBlock.HALF) { model, entry -> if (entry.value == DoubleBlockHalf.UPPER) model * "_top" else model }
                .with(AthanorBlock.LIT) { model, entry -> if (entry.value) model * "_lit" else model }
        }
    }

    context(_: ModContext)
    override fun registerBlockLootTableGeneration() {
        block.registerLootTableGeneration { provider, _ ->
            provider.createSinglePropConditionTable(block(), AthanorBlock.HALF, DoubleBlockHalf.LOWER)
        }
    }
}

class AthanorBlock(private val card: AthanorCard) : SimpleMachineBlock(card) {
    companion object {
        val CODEC: MapCodec<AthanorBlock> = simpleCodec { AthanorBlock(AthanorCard) }
        val LIT: BooleanProperty = BlockStateProperties.LIT
        val HALF: EnumProperty<DoubleBlockHalf> = BlockStateProperties.DOUBLE_BLOCK_HALF

        private val LOWER_SHAPES = Shapes.or(
            box(0.0, 0.0, 1.0, 16.0, 7.0, 15.0),
            box(1.0, 7.0, 2.0, 15.0, 13.0, 14.0),
            box(2.0, 13.0, 3.0, 14.0, 15.0, 13.0),
            box(3.0, 15.0, 4.0, 13.0, 16.0, 12.0),
            box(4.0, 0.0, 0.5, 12.0, 8.0, 1.5),
            box(4.0, 13.0, 2.5, 12.0, 16.0, 3.5),
        ).let {
            arrayOf(
                it,
                it.rotateY90(),
                it.rotateY90().rotateY90(),
                it.rotateY90().rotateY90().rotateY90(),
            )
        }
        private val UPPER_SHAPES = Shapes.or(
            box(5.0, 0.0, 5.0, 11.0, 12.0, 11.0),
            box(4.0, 12.0, 4.0, 12.0, 14.0, 12.0),
            box(5.0, 14.0, 5.0, 11.0, 15.0, 11.0),
            box(6.0, 15.0, 6.0, 10.0, 16.0, 10.0),
            box(4.0, 0.0, 2.5, 12.0, 3.0, 3.5),
            box(4.0, 3.0, 3.0, 12.0, 9.0, 4.0),
            box(4.0, 9.0, 3.5, 12.0, 14.0, 4.5),
        ).let {
            arrayOf(
                it,
                it.rotateY90(),
                it.rotateY90().rotateY90(),
                it.rotateY90().rotateY90().rotateY90(),
            )
        }
    }

    override fun codec() = CODEC


    // BlockState

    init {
        registerDefaultState(defaultBlockState().with(LIT, false).with(HALF, DoubleBlockHalf.LOWER))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(LIT)
        builder.add(HALF)
    }


    // Place

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        val pos = context.clickedPos
        val level = context.level
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (pos.y + 1 >= level.maxBuildHeight) return null
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (pos.y + 1 > level.maxY) return null
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!level.getBlockState(pos.above()).canBeReplaced(context)) return null
        return super.getStateForPlacement(context)
    }

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        level.setBlock(pos.above(), state.with(HALF, DoubleBlockHalf.UPPER), 3)
    }


    // Remove

    @Suppress("OVERRIDE_DEPRECATION")
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun updateShape(state: BlockState, direction: Direction, neighborState: BlockState, level: LevelAccessor, pos: BlockPos, neighborPos: BlockPos): BlockState {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun updateShape(state: BlockState, level: LevelReader, ticks: ScheduledTickAccess, pos: BlockPos, direction: Direction, neighbourPos: BlockPos, neighborState: BlockState, random: RandomSource): BlockState {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val connectingDirection = when (state[HALF]) {
            DoubleBlockHalf.UPPER -> Direction.DOWN
            DoubleBlockHalf.LOWER -> Direction.UP
        }
        if (direction == connectingDirection) {
            return if (neighborState isIn this && neighborState[HALF] != state[HALF]) {
                neighborState.with(HALF, state[HALF])
            } else {
                Blocks.AIR.defaultBlockState()
            }
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighborState, random)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun playerWillDestroy(level: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
        if (!level.isClientSide() && (player.isCreative || !player.hasCorrectToolForDrops(state))) {
            if (state[HALF] == DoubleBlockHalf.UPPER) run {
                val lowerPos = pos.below()
                val lowerBlockState = level.getBlockState(lowerPos)
                if (lowerBlockState isNotIn this) return@run
                if (lowerBlockState[HALF] != DoubleBlockHalf.LOWER) return@run
                level.setBlock(lowerPos, Blocks.AIR.defaultBlockState(), 1 or 2 or 32)
                level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, lowerPos, getId(lowerBlockState))
            }
        }
        return super.playerWillDestroy(level, pos, state, player)
    }


    // Use

    @Suppress("OVERRIDE_DEPRECATION")
    override fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
        val actualPos = when (state[HALF]) {
            DoubleBlockHalf.UPPER -> pos.below()
            DoubleBlockHalf.LOWER -> pos
        }
        openMenu(level, actualPos, player)
        return immediateSuccessInteractionResultOf(level.isClientSide())
    }


    // Shape

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return when (state[HALF]) {
            DoubleBlockHalf.UPPER -> UPPER_SHAPES[state[FACING].get2DDataValue()]
            DoubleBlockHalf.LOWER -> LOWER_SHAPES[state[FACING].get2DDataValue()]
        }
    }


    // Status

    @Suppress("OVERRIDE_DEPRECATION")
    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType) = false


    // Move

    override fun <T : BlockEntity> getTicker(level: Level, state: BlockState, type: BlockEntityType<T>): BlockEntityTicker<T>? {
        return when (state[HALF]) {
            DoubleBlockHalf.UPPER -> null
            DoubleBlockHalf.LOWER -> super.getTicker(level, state, type)
        }
    }

}

class AthanorBlockEntity(private val card: AthanorCard, pos: BlockPos, state: BlockState) : SimpleMachineBlockEntity<AthanorBlockEntity>(card, pos, state) {
    override fun getThis() = this

    override fun createInventory(): BlockEntityStorage {
        return when (blockState[AthanorBlock.HALF]) {
            DoubleBlockHalf.UPPER -> ProxyBlockEntityStorage {
                val level = level ?: return@ProxyBlockEntityStorage null
                val blockEntity = level.getBlockEntity(worldPosition.below()) as? AthanorBlockEntity ?: return@ProxyBlockEntityStorage null
                blockEntity.inventorySlotAccessors.getOrNull(it)
            }

            DoubleBlockHalf.LOWER -> super.createInventory()
        }
    }

    private class Data {
        var fuelMax = 0
        var fuel = 0

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.INT.fieldOf("FuelMax").orElse(0).forGetter { it.fuelMax },
                    Codec.INT.fieldOf("Fuel").orElse(0).forGetter { it.fuel },
                ).apply(instance) { fuelMax, fuel ->
                    val data = Data()
                    data.fuelMax = fuelMax
                    data.fuel = fuel
                    data
                }
            }
        }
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
        fuelMax = data.fuelMax
        fuel = data.fuel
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
        data.fuelMax = fuelMax
        data.fuel = fuel
        // MIGRATION2612_0 ----- DELETE START ----- //
        nbt.store(Data.CODEC, data, registries)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        output.store(Data.CODEC, data)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun setChanged() {
        super.setChanged()
        shouldUpdateFuel = true
    }

    var shouldUpdateFuel = true
    var fuelMax = 0
    var fuel = 0

    fun checkFuelInsert(level: Level): (() -> Unit)? {
        if (!shouldUpdateFuel) return null
        shouldUpdateFuel = false

        val fuelItemStack = this[card.inventorySlotIndexTable[card.fuelSlot]!!]
        val fuelValue = card.getFuelValue(fuelItemStack, level).takeIf { it != 0 }
        if (!(fuelValue != null && fuelItemStack.count >= 1)) return null

        return {
            fuelItemStack.shrink(1)
            fuelMax = fuelValue
            fuel = fuelMax
            setChanged()
        }
    }

    fun setLit(lit: Boolean) {
        val level = level ?: return
        if (blockState[AthanorBlock.LIT] != lit) {
            level.setBlock(worldPosition, blockState.with(AthanorBlock.LIT, lit), Block.UPDATE_ALL)
        }
        // TODO state
    }

    override fun onRecipeCheck(level: ServerLevel, pos: BlockPos, state: BlockState, listeners: MutableList<() -> Unit>): Boolean {
        if (!super.onRecipeCheck(level, pos, state, listeners)) return false
        if (fuel == 0) listeners += checkFuelInsert(level) ?: return false
        return true
    }

    override fun onCraftingTick(level: Level, pos: BlockPos, state: BlockState, listeners: MutableList<() -> Unit>): Boolean {
        if (!super.onCraftingTick(level, pos, state, listeners)) return false
        if (fuel == 0) listeners += checkFuelInsert(level) ?: return false
        return true
    }

    override fun onPostServerTick(level: Level, pos: BlockPos, state: BlockState) {
        super.onPostServerTick(level, pos, state)
        val oldFuel = fuel
        if (fuel > 0) fuel--
        setLit(oldFuel > 0)
    }
}

class AthanorScreenHandler(card: AthanorCard, arguments: Arguments) : SimpleMachineScreenHandler(card, arguments) {
    var fuel by Property(AthanorCard.FUEL_PROPERTY)
    var fuelMax by Property(AthanorCard.FUEL_MAX_PROPERTY)
}
