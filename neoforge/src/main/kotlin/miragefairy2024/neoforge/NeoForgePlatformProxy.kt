package miragefairy2024.neoforge

import com.mojang.serialization.Codec
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.neoforge.mixins.mixin.BlockSetTypeAccessor
import miragefairy2024.neoforge.mixins.mixin.WoodTypeAccessor
import miragefairy2024.util.CustomIngredient
import miragefairy2024.util.CustomIngredientType
import miragefairy2024.util.EntityAttachmentType
import miragefairy2024.util.LootTableModification
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mod.materials.contents.ApostleWandItem
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.SpawnPlacementType
import net.minecraft.world.entity.SpawnPlacements
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.util.createItemStack
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.FireBlock
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.storage.loot.LootTable
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.NewRegistryEvent
import net.neoforged.neoforge.registries.RegisterEvent
import net.neoforged.neoforge.registries.RegistryBuilder
import java.util.function.Predicate
import java.util.function.Supplier

// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.BlockPos
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import miragefairy2024.neoforge.mixins.mixin.FireBlockAccessor
// MIGRATION2612_0 +++++ ADD END +++++ */

class NeoForgePlatformProxy(private val modEventBus: IEventBus) : PlatformProxy {
    private val biomeModifier = NeoForgeBiomeModifier.Registration()

    init {
        modEventBus.addListener(RegisterEvent::class.java) {
            it.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MirageFairy2024.identifier("worldgen")) { biomeModifier.codec }
        }
    }

    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        NeoForge.EVENT_BUS.addListener(GetEnchantmentLevelEvent::class.java) { e ->
            handler.modifyItemEnchantments(e.stack, e.enchantments, e.lookup)
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        // nop
    }

    override fun <T : CustomIngredient> registerIngredient(type: CustomIngredientType<T>): (T) -> Ingredient {
        return registerNeoForgeIngredient(modEventBus, type)
    }

    override fun <T : Any> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> {
        val registry: Registry<T> = RegistryBuilder(key).sync(true).create()
        modEventBus.addListener(NewRegistryEvent::class.java) {
            it.register(registry)
        }
        return registry
    }

    override fun <T : Any> createEntityAttachment(identifier: Identifier, codec: Codec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, copyOnDeath: Boolean, initializer: () -> T): EntityAttachmentType<T> {
        val builder: AttachmentType.Builder<T> = AttachmentType.builder(Supplier(initializer))
        // MIGRATION2612_0 ----- DELETE START ----- //
        builder.serialize(codec)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        builder.serialize(codec.fieldOf("data"))
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (copyOnDeath) builder.copyOnDeath()
        val attachmentType: AttachmentType<T> = builder.sync({ holder, player -> holder === player }, streamCodec).build()
        modEventBus.addListener(RegisterEvent::class.java) {
            it.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, identifier) { attachmentType }
        }
        return object : EntityAttachmentType<T> {
            override val identifier = identifier
            override fun createDefault() = initializer()
            override fun get(entity: Entity): T? = entity.getExistingDataOrNull(attachmentType)
            override fun getOrCreate(entity: Entity): T = entity.getData(attachmentType)
            override fun set(entity: Entity, data: T?) {
                if (data != null) entity.setData(attachmentType, data) else entity.removeData(attachmentType)
            }
        }
    }

    override fun addBiomeFeature(predicate: Predicate<Holder<Biome>>, step: GenerationStep.Decoration, feature: ResourceKey<PlacedFeature>) {
        biomeModifier.addFeature(predicate, step, feature)
    }

    override fun addBiomeSpawn(predicate: Predicate<Holder<Biome>>, category: MobCategory, type: EntityType<*>, weight: Int, minCount: Int, maxCount: Int) {
        biomeModifier.addSpawn(predicate, category, type, weight, minCount, maxCount)
    }

    override fun registerFlammable(block: Block, burn: Int, spread: Int) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        (Blocks.FIRE as FireBlock).setFlammable(block, spread, burn)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        (Blocks.FIRE as FireBlockAccessor).mirageFairy2024SetFlammable(block, spread, burn)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun registerStrippable(block: Block, strippedBlock: Block) {
        // nop
    }

    override fun registerBlockSetType(identifier: Identifier): BlockSetType = BlockSetTypeAccessor.mirageFairy2024Register(BlockSetType(identifier.toString()))
    override fun registerWoodType(identifier: Identifier, blockSetType: BlockSetType): WoodType = WoodTypeAccessor.mirageFairy2024Register(WoodType(identifier.toString(), blockSetType))

    context(_: ModContext)
    override fun <T : Mob> registerSpawnPlacement(entityType: () -> EntityType<T>, placementType: SpawnPlacementType, heightmap: Heightmap.Types, predicate: SpawnPlacements.SpawnPredicate<T>) {
        modEventBus.addListener(RegisterSpawnPlacementsEvent::class.java) { event ->
            event.register(entityType(), placementType, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE)
        }
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    override fun getCraftingRemainder(stack: ItemStack): ItemStack = stack.craftingRemainingItem

    override fun createApostleWandItem(settings: Item.Properties): ApostleWandItem {
        return object : ApostleWandItem(settings) {
            override fun getCraftingRemainingItem(itemStack: ItemStack) = itemStack.item.createItemStack()
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun <E : BlockEntity> createBlockEntityType(creator: (BlockPos, BlockState) -> E, blocks: Set<Block>): BlockEntityType<E> {
        return BlockEntityType({ pos, state -> creator(pos, state) }, blocks)
    }

    override fun synchronizeRecipeSerializer(serializer: RecipeSerializer<*>) {
        // nop
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun modifyBuiltInLootTable(key: ResourceKey<LootTable>, modifier: (LootTableModification, HolderLookup.Provider) -> Unit) {
        NeoForgeLootTables.register(key, modifier)
    }
}
