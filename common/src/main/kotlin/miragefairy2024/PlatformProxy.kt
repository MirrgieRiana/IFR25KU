package miragefairy2024

import com.mojang.serialization.Codec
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
// MIGRATION2612_0 ----- DELETE START ----- //
import miragefairy2024.mod.materials.contents.ApostleWandItem
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.SpawnPlacementType
import net.minecraft.world.entity.SpawnPlacements
import net.minecraft.world.item.Item
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.storage.loot.LootTable
import java.util.function.Predicate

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
// MIGRATION2612_0 +++++ ADD END +++++ */

var platformProxy: PlatformProxy? = null


interface PlatformProxy {
    fun registerModifyItemEnchantmentsHandler(handler: ModifyItemEnchantmentsHandler)
    fun registerComposterInput(item: Item, chance: Float)
    fun registerFlammable(block: Block, burn: Int, spread: Int)
    fun modifyBuiltInLootTable(key: ResourceKey<LootTable>, modifier: (LootTableModification, HolderLookup.Provider) -> Unit)
    fun registerStrippable(block: Block, strippedBlock: Block)
    fun registerBlockSetType(identifier: Identifier): BlockSetType
    fun registerWoodType(identifier: Identifier, blockSetType: BlockSetType): WoodType
    context(_: ModContext)
    fun <T : Mob> registerSpawnPlacement(entityType: () -> EntityType<T>, placementType: SpawnPlacementType, heightmap: Heightmap.Types, predicate: SpawnPlacements.SpawnPredicate<T>)
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun getCraftingRemainder(stack: ItemStack): ItemStack
    fun createApostleWandItem(settings: Item.Properties): ApostleWandItem
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun <E : BlockEntity> createBlockEntityType(creator: (BlockPos, BlockState) -> E, blocks: Set<Block>): BlockEntityType<E>
    fun synchronizeRecipeSerializer(serializer: RecipeSerializer<*>)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    fun addBiomeFeature(predicate: Predicate<Holder<Biome>>, step: GenerationStep.Decoration, feature: ResourceKey<PlacedFeature>)
    fun addBiomeSpawn(predicate: Predicate<Holder<Biome>>, category: MobCategory, type: EntityType<*>, weight: Int, minCount: Int, maxCount: Int)
    fun <T : CustomIngredient> registerIngredient(type: CustomIngredientType<T>): (T) -> Ingredient
    fun <T : Any> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T>
    fun <T : Any> createEntityAttachment(identifier: Identifier, codec: Codec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>, copyOnDeath: Boolean, initializer: () -> T): EntityAttachmentType<T>
}

fun interface ModifyItemEnchantmentsHandler {
    // MIGRATION2612_0 ----- DELETE START ----- //
    fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    fun modifyItemEnchantments(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>)
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
