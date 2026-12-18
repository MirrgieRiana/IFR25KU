package miragefairy2024.fabric

import com.mojang.serialization.Codec
import miragefairy2024.ModEvents
import miragefairy2024.ModContext
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.PlatformProxy
import miragefairy2024.fabric.mixins.api.ItemEnchantmentsCallback
import miragefairy2024.util.CustomIngredient as CommonIngredient
import miragefairy2024.util.CustomIngredientType
import miragefairy2024.util.EntityAttachmentType
import miragefairy2024.util.LootTableModification
import net.fabricmc.fabric.api.`object`.builder.v1.block.type.BlockSetTypeBuilder
import net.fabricmc.fabric.api.`object`.builder.v1.block.type.WoodTypeBuilder
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.biome.v1.BiomeModifications
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.fabricmc.fabric.api.event.registry.RegistryAttribute
import net.fabricmc.fabric.api.loot.v3.LootTableEvents
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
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
import net.minecraft.world.level.block.ComposterBlock
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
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
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization
// MIGRATION2612_0 +++++ ADD END +++++ */

class FabricPlatformProxy : PlatformProxy {
    override fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        ItemEnchantmentsCallback.EVENT.register { itemStack, mutableItemEnchantments ->
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        ItemEnchantmentsCallback.EVENT.register { itemInstance, mutableItemEnchantments ->
        // MIGRATION2612_0 +++++ ADD END +++++ */
            val server = currentServer ?: return@register
            // MIGRATION2612_0 ----- DELETE START ----- //
            handler.modifyItemEnchantments(itemStack, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            handler.modifyItemEnchantments(itemInstance, mutableItemEnchantments, server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    override fun registerComposterInput(item: Item, chance: Float) {
        ComposterBlock.COMPOSTABLES.put(item, chance)
    }

    override fun <T : CommonIngredient> registerIngredient(type: CustomIngredientType<T>): (T) -> Ingredient {
        return registerFabricIngredient(type)
    }

    override fun <T : Any> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> {
        // MIGRATION2612_0 ----- DELETE START ----- //
        return FabricRegistryBuilder.createSimple(key).attribute(RegistryAttribute.SYNCED).buildAndRegister()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return FabricRegistryBuilder.create(key).attribute(RegistryAttribute.SYNCED).buildAndRegister()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun <T : Any> createEntityAttachment(identifier: Identifier, codec: Codec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, copyOnDeath: Boolean, initializer: () -> T): EntityAttachmentType<T> {
        val attachmentType = AttachmentRegistry.create(identifier) {
            it.persistent(codec)
            it.initializer(Supplier(initializer))
            it.syncWith(streamCodec, AttachmentSyncPredicate.targetOnly())
            if (copyOnDeath) it.copyOnDeath()
        }
        return object : EntityAttachmentType<T> {
            override val identifier = identifier
            override fun createDefault() = initializer()
            override fun get(entity: Entity): T? = entity.getAttached(attachmentType)
            override fun getOrCreate(entity: Entity): T = entity.getAttachedOrCreate(attachmentType)
            override fun set(entity: Entity, data: T?) {
                if (data != null) entity.setAttached(attachmentType, data) else entity.removeAttached(attachmentType)
            }
        }
    }

    override fun addBiomeFeature(predicate: Predicate<Holder<Biome>>, step: GenerationStep.Decoration, feature: ResourceKey<PlacedFeature>) {
        BiomeModifications.addFeature({ predicate.test(it.holder()) }, step, feature)
    }

    override fun addBiomeSpawn(predicate: Predicate<Holder<Biome>>, category: MobCategory, type: EntityType<*>, weight: Int, minCount: Int, maxCount: Int) {
        BiomeModifications.addSpawn({ predicate.test(it.holder()) }, category, type, weight, minCount, maxCount)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    private fun BiomeSelectionContext.holder(): Holder<Biome> = this.biomeRegistryEntry
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private fun BiomeSelectionContext.holder(): Holder<Biome> = this.biomeHolder
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun registerFlammable(block: Block, burn: Int, spread: Int) {
        FlammableBlockRegistry.getDefaultInstance().add(block, burn, spread)
    }

    override fun registerStrippable(block: Block, strippedBlock: Block) {
        StrippableBlockRegistry.register(block, strippedBlock)
    }

    override fun registerBlockSetType(identifier: Identifier): BlockSetType = BlockSetTypeBuilder().register(identifier)
    override fun registerWoodType(identifier: Identifier, blockSetType: BlockSetType): WoodType = WoodTypeBuilder().register(identifier, blockSetType)

    context(_: ModContext)
    override fun <T : Mob> registerSpawnPlacement(entityType: () -> EntityType<T>, placementType: SpawnPlacementType, heightmap: Heightmap.Types, predicate: SpawnPlacements.SpawnPredicate<T>) {
        ModEvents.onInitialize {
            SpawnPlacements.register(entityType(), placementType, heightmap, predicate)
        }
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    override fun getCraftingRemainder(stack: ItemStack): ItemStack = stack.item.getRecipeRemainder(stack)

    override fun createApostleWandItem(settings: Item.Properties): ApostleWandItem {
        return object : ApostleWandItem(settings) {
            override fun getRecipeRemainder(stack: ItemStack) = stack.item.createItemStack()
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun <E : BlockEntity> createBlockEntityType(creator: (BlockPos, BlockState) -> E, blocks: Set<Block>): BlockEntityType<E> {
        return FabricBlockEntityTypeBuilder.create(creator, *blocks.toTypedArray()).build()
    }

    override fun synchronizeRecipeSerializer(serializer: RecipeSerializer<*>) {
        RecipeSynchronization.synchronizeRecipeSerializer(serializer)
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun modifyBuiltInLootTable(key: ResourceKey<LootTable>, modifier: (LootTableModification, HolderLookup.Provider) -> Unit) {
        LootTableEvents.MODIFY.register { id, builder, source, registries ->
            if (source.isBuiltin && id == key) {
                modifier(object : LootTableModification {
                    override fun withPool(pool: LootPool.Builder) {
                        builder.withPool(pool)
                    }

                    override fun addToPools(entry: LootPoolEntryContainer.Builder<*>) {
                        builder.modifyPools {
                            it.add(entry)
                        }
                    }
                }, registries)
            }
        }
    }
}
