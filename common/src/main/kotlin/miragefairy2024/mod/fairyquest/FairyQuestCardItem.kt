package miragefairy2024.mod.fairyquest

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.common.mirageFairy2024ItemGroupCard
import miragefairy2024.mod.common.rootAdvancement
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.recipeviewer.registerIdentificationDataComponentTypes
import miragefairy2024.util.AdvancementCard
import miragefairy2024.util.AdvancementCardType
import miragefairy2024.util.EnJa
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.Registration
import miragefairy2024.util.ResourceLocation
import miragefairy2024.util.Translation
import miragefairy2024.util.createItemStack
import miragefairy2024.util.enJa
import miragefairy2024.util.from
import miragefairy2024.util.invoke
import miragefairy2024.util.isIn
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.itemPropertiesOf
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.on
import miragefairy2024.util.red
import miragefairy2024.util.register
import miragefairy2024.util.registerColorProvider
import miragefairy2024.util.registerItemGroup
import miragefairy2024.util.registerModelGeneration
import miragefairy2024.util.registerShapelessRecipeGeneration
import miragefairy2024.util.sortedEntrySet
import miragefairy2024.util.string
import miragefairy2024.util.text
import miragefairy2024.util.times
import mirrg.kotlin.helium.unit
import mirrg.kotlin.hydrogen.argbOf
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
// MIGRATION2612_0 ----- DELETE START ----- //
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory as ExtendedMenuProvider
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider
// MIGRATION2612_0 +++++ ADD END +++++ */
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.Holder
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemStackTemplate
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.TooltipFlag
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.crafting.display.SlotDisplay
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.Level
import java.util.function.Consumer
/* MIGRATION2612_0 +++++ ADD START +++++ //
import java.util.stream.Stream
// MIGRATION2612_0 +++++ ADD END +++++ */

object FairyQuestCardCard {
    val enName = "Broken Fairy Quest Card"
    val jaName = "破損したフェアリークエストカード"
    val identifier = MirageFairy2024.identifier("fairy_quest_card")
    // MIGRATION2612_0 ----- DELETE START ----- //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { FairyQuestCardItem(Item.Properties()) }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    val item = Registration(BuiltInRegistries.ITEM, identifier) { FairyQuestCardItem(itemPropertiesOf(identifier)) }
    // MIGRATION2612_0 +++++ ADD END +++++ */
    val advancement = AdvancementCard(
        identifier = identifier,
        context = AdvancementCard.Sub { rootAdvancement.await() },
        icon = { item().createItemStack().also { it.setFairyQuestRecipe(FairyQuestRecipeCard.VEGETATION_SURVEY) } },
        name = EnJa("Time Crystal Radio", "時間結晶ラジオ"),
        description = EnJa("Look for the Fairy Quest Card lying around nearby", "その辺に落ちているフェアリークエストカードを探そう"),
        criterion = AdvancementCard.hasItem { item() },
        type = AdvancementCardType.NORMAL,
    )
}

private val fairyQuestCardFairyQuestTranslation = Translation({ FairyQuestCardCard.item().descriptionId + ".format" }, "“%s”", "『%s』")

context(_: ModContext)
fun initFairyQuestCardItem() {
    FairyQuestCardCard.let { card ->
        card.item.register()
        card.item.registerItemGroup(mirageFairy2024ItemGroupCard.itemGroupKey) {
            fairyQuestRecipeRegistry.sortedEntrySet.map {
                val itemStack = card.item().createItemStack()
                itemStack.setFairyQuestRecipe(it.value)
                itemStack
            }
        }
        card.item.registerModelGeneration { createFairyQuestCardModel() }
        card.item.registerColorProvider { itemStack, tintIndex ->
            if (tintIndex == 0) {
                itemStack.getFairyQuestRecipe()?.color?.let { argbOf(0xFF, it) } ?: 0xFFFF00FF.toInt()
            } else {
                0xFFFFFFFF.toInt()
            }
        }
        card.item.enJa(EnJa(card.enName, card.jaName))
        card.advancement.init()
        card.item.registerIdentificationDataComponentTypes { listOf(FAIRY_QUEST_RECIPE_DATA_COMPONENT_TYPE) }
    }

    fairyQuestCardFairyQuestTranslation.enJa()

    registerShapelessRecipeGeneration(MaterialCard.FAIRY_QUEST_CARD_BASE.item) {
        requires(FairyQuestCardIngredient.toVanilla())
    } on FairyQuestCardCard.item from FairyQuestCardCard.item

    FairyQuestCardIngredient.SERIALIZER.register()

    Registration(BuiltInRegistries.DATA_COMPONENT_TYPE, MirageFairy2024.identifier("fairy_quest_recipe")) { FAIRY_QUEST_RECIPE_DATA_COMPONENT_TYPE }.register()
}

class FairyQuestCardItem(settings: Properties) : Item(settings) {
    override fun getName(stack: ItemStack): Component {
        val recipe = stack.getFairyQuestRecipe() ?: return super.getName(stack).red
        return text { fairyQuestCardFairyQuestTranslation(recipe.title) }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val builder = Consumer<Component> { tooltipComponents += it }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val recipe = stack.getFairyQuestRecipe()
        if (recipe == null) {
            builder.accept(text { "null"() })
        } else {
            if (fairyQuestRecipeRegistry.contains(recipe)) {
                // nop
            } else {
                builder.accept(text { fairyQuestRecipeRegistry.getKey(recipe)!!.string() })
            }
        }
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val itemStack = user.getItemInHand(hand)
        // MIGRATION2612_0 ----- DELETE START ----- //
        val recipe = itemStack.getFairyQuestRecipe() ?: return InteractionResultHolder.fail(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val recipe = itemStack.getFairyQuestRecipe() ?: return InteractionResult.FAIL
        // MIGRATION2612_0 +++++ ADD END +++++ */
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (level.isClientSide) return InteractionResultHolder.success(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (level.isClientSide) return InteractionResult.SUCCESS
        // MIGRATION2612_0 +++++ ADD END +++++ */
        user.openMenu(object : ExtendedMenuProvider<Identifier> {
            override fun createMenu(syncId: Int, playerInventory: Inventory, player: Player): AbstractContainerMenu {
                return FairyQuestCardScreenHandler(syncId, playerInventory, recipe, ContainerLevelAccess.create(level, player.blockPosition()))
            }

            override fun getDisplayName() = recipe.title

            override fun getScreenOpeningData(player: ServerPlayer) = fairyQuestRecipeRegistry.getKey(recipe)!!
        })
        // MIGRATION2612_0 ----- DELETE START ----- //
        return InteractionResultHolder.consume(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return InteractionResult.CONSUME
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
}

val FAIRY_QUEST_RECIPE_DATA_COMPONENT_TYPE: DataComponentType<FairyQuestRecipe> = DataComponentType.builder<FairyQuestRecipe>()
    .persistent(fairyQuestRecipeRegistry.byNameCodec())
    .networkSynchronized(ByteBufCodecs.registry(fairyQuestRecipeRegistryKey))
    .cacheEncoding()
    .build()

fun ItemStack.getFairyQuestRecipe() = this.get(FAIRY_QUEST_RECIPE_DATA_COMPONENT_TYPE)
fun ItemStack.setFairyQuestRecipe(recipe: FairyQuestRecipe) = unit { this.set(FAIRY_QUEST_RECIPE_DATA_COMPONENT_TYPE, recipe) }

private fun createFairyQuestCardModel(): ModelData {
    return ModelData(
        parent = ResourceLocation("item/generated"),
        textures = ModelTexturesData(
            "layer0" to MirageFairy2024.identifier("item/fairy_quest_card_background").string,
            "layer1" to MirageFairy2024.identifier("item/fairy_quest_card_frame").string,
        ),
    )
}

object FairyQuestCardIngredient : CustomIngredient {
    val ID = MirageFairy2024.identifier("fairy_quest_card")
    val SERIALIZER = object : CustomIngredientSerializer<FairyQuestCardIngredient> {
        override fun getIdentifier() = ID
        // MIGRATION2612_0 ----- DELETE START ----- //
        override fun getCodec(allowEmpty: Boolean): MapCodec<FairyQuestCardIngredient> = MapCodec.unit(FairyQuestCardIngredient)
        override fun getPacketCodec(): StreamCodec<RegistryFriendlyByteBuf, FairyQuestCardIngredient> = StreamCodec.unit(FairyQuestCardIngredient)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        override fun getCodec(): MapCodec<FairyQuestCardIngredient> = MapCodec.unit(FairyQuestCardIngredient)
        override fun getStreamCodec(): StreamCodec<RegistryFriendlyByteBuf, FairyQuestCardIngredient> = StreamCodec.unit(FairyQuestCardIngredient)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun requiresTesting() = true
    override fun test(stack: ItemStack) = stack isIn FairyQuestCardCard.item()

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun items(): Stream<Holder<Item>> = Stream.of(FairyQuestCardCard.item().builtInRegistryHolder())

    // MIGRATION2612_0 +++++ ADD END +++++ */
    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun getMatchingStacks(): List<ItemStack> {
        return fairyQuestRecipeRegistry.sortedEntrySet.map {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun display(): SlotDisplay {
        val displays: List<SlotDisplay> = fairyQuestRecipeRegistry.sortedEntrySet.map {
    // MIGRATION2612_0 +++++ ADD END +++++ */
            val itemStack = FairyQuestCardCard.item().createItemStack()
            itemStack.setFairyQuestRecipe(it.value)
            // MIGRATION2612_0 ----- DELETE START ----- //
            itemStack
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(itemStack))
            // MIGRATION2612_0 +++++ ADD END +++++ */
        }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return SlotDisplay.Composite(displays)
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun getSerializer() = SERIALIZER
}
