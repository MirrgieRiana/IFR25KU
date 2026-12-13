package miragefairy2024.mod.tool.items

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModifyItemEnchantmentsHandler
import miragefairy2024.mod.SoundEventCard
import miragefairy2024.mod.enchantment.EnchantmentCard
import miragefairy2024.mod.enchantment.MAGIC_WEAPON_ITEM_TAG
import miragefairy2024.mod.entity.AntimatterBoltCard
import miragefairy2024.mod.entity.AntimatterBoltEntity
import miragefairy2024.mod.tool.ToolConfiguration
import miragefairy2024.mod.tool.ToolMaterialCard
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.mod.tool.toolMaterial
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.util.ModelData
import miragefairy2024.util.ModelDisplayData
import miragefairy2024.util.ModelDisplayEntryData
import miragefairy2024.util.ModelTexturesData
import miragefairy2024.util.identifierOf
import miragefairy2024.util.Translation
import miragefairy2024.util.get
import miragefairy2024.util.getLevel
import miragefairy2024.util.getRate
import miragefairy2024.util.invoke
import miragefairy2024.util.randomInt
import miragefairy2024.util.string
import miragefairy2024.util.text
import miragefairy2024.util.yellow
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.component.DataComponents
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.InteractionResultHolder
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.InteractionResult
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.world.item.TieredItem
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.world.item.TooltipFlag
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.component.Weapon
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Consumer

open class FairyShootingStaffConfiguration(
    override val toolMaterialCard: ToolMaterialCard,
    var basePower: Float,
    var baseMaxDistance: Float,
) : ToolConfiguration() {
    override fun createItem(properties: Item.Properties) = FairyShootingStaffItem(this, properties)

    init {
        this.tags += MAGIC_WEAPON_ITEM_TAG
        this.tags += ConventionalItemTags.RANGED_WEAPON_TOOLS
        this.tags += ItemTags.DURABILITY_ENCHANTABLE
        this.miningDamage = 2
        this.modelDataCreatorOverride = ::createShootingStaffModel
    }
}

class FairyShootingStaffItem(override val configuration: FairyShootingStaffConfiguration, settings: Properties) :
    ShootingStaffItem(configuration.toolMaterialCard, configuration.basePower, configuration.baseMaxDistance, settings),
    FairyToolItem,
    ModifyItemEnchantmentsHandler {

    override fun mineBlock(stack: ItemStack, level: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        super.mineBlock(stack, level, state, pos, miner)
        postMineImpl(stack, level, state, pos, miner)
        return true
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        super.hurtEnemy(stack, target, attacker)
        postHitImpl(stack, target, attacker)
        // MIGRATION2612_0 ----- DELETE START ----- //
        return true
        // MIGRATION2612_0 ----- DELETE END ----- //
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slot: Int, selected: Boolean) {
        super.inventoryTick(stack, level, entity, slot, selected)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun inventoryTick(stack: ItemStack, level: ServerLevel, entity: Entity, slot: EquipmentSlot?) {
        super.inventoryTick(stack, level, entity, slot)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        inventoryTickImpl(stack, level, entity)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun modifyItemEnchantments(itemStack: ItemStack, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) = modifyItemEnchantmentsImpl(itemStack, mutableItemEnchantments, enchantmentLookup)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun modifyItemEnchantments(itemInstance: ItemInstance, mutableItemEnchantments: ItemEnchantments.Mutable, enchantmentLookup: HolderLookup.RegistryLookup<Enchantment>) = modifyItemEnchantmentsImpl(itemInstance, mutableItemEnchantments, enchantmentLookup)
    // MIGRATION2612_0 +++++ ADD END +++++ */

    override fun isFoil(stack: ItemStack) = super.isFoil(stack) || hasGlintImpl(stack)

}

// MIGRATION2612_0 ----- DELETE START ----- //
open class ShootingStaffItem(toolMaterialCard: ToolMaterialCard, private val basePower: Float, private val baseMaxDistance: Float, settings: Properties) : TieredItem(toolMaterialCard.tier, settings) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
open class ShootingStaffItem(toolMaterialCard: ToolMaterialCard, private val basePower: Float, private val baseMaxDistance: Float, settings: Properties) : Item(settings.toolMaterial(toolMaterialCard.toolMaterial).component(DataComponents.WEAPON, Weapon(2))) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val NOT_ENOUGH_EXPERIENCE_TRANSLATION = Translation({ "item.${MirageFairy2024.identifier("fairy_tool_item").toLanguageKey()}.not_enough_experience" }, "Not enough experience", "経験値が足りません")
        val DESCRIPTION_TRANSLATION = Translation({ "item.${MirageFairy2024.identifier("shooting_staff").toLanguageKey()}.description" }, "Perform a ranged attack when used", "使用時、射撃攻撃")
        const val BASE_EXPERIENCE_COST = 2
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val builder = Consumer<Component> { tooltipComponents += it }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun appendHoverText(itemStack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag)
    // MIGRATION2612_0 +++++ ADD END +++++ */
        builder.accept(text { DESCRIPTION_TRANSLATION().yellow })
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun use(level: Level, user: Player, hand: InteractionHand): InteractionResult {
    // MIGRATION2612_0 +++++ ADD END +++++ */
        val itemStack = user.getItemInHand(hand)
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (level.isClientSide()) return InteractionResultHolder.success(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        if (level.isClientSide()) return InteractionResult.SUCCESS
        // MIGRATION2612_0 +++++ ADD END +++++ */

        val damage = basePower + 0.5F * level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.MAGIC_POWER.key].getLevel(itemStack).toFloat()
        val maxDistance = baseMaxDistance + 3F * level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.MAGIC_REACH.key].getLevel(itemStack)
        val speed = 2.0F + 2.0F * level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.MAGIC_REACH.key].getRate(itemStack).toFloat()
        val frequency = 0.5 + 0.5 * level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.MAGIC_ACCELERATION.key].getRate(itemStack)
        val experienceCost = BASE_EXPERIENCE_COST + 1 * level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.MAGIC_POWER.key].getLevel(itemStack)

        if (!user.isCreative) {
            if (user.totalExperience < experienceCost) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                user.displayClientMessage(text { NOT_ENOUGH_EXPERIENCE_TRANSLATION() }, true)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                user.sendOverlayMessage(text { NOT_ENOUGH_EXPERIENCE_TRANSLATION() })
                // MIGRATION2612_0 +++++ ADD END +++++ */
                // MIGRATION2612_0 ----- DELETE START ----- //
                return InteractionResultHolder.consume(itemStack)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                return InteractionResult.CONSUME
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        }

        // 生成
        val entity = AntimatterBoltEntity(AntimatterBoltCard.entityType(), level)
        entity.setPos(user.x, user.eyeY - 0.3, user.z)
        entity.shootFromRotation(user, user.xRot, user.yRot, 0.0F, speed, 1.0F)
        entity.setOwner(user)
        entity.damage = damage
        entity.maxDistance = maxDistance
        level.addFreshEntity(entity)

        // 消費
        // MIGRATION2612_0 ----- DELETE START ----- //
        itemStack.hurtAndBreak(1, user, LivingEntity.getSlotForHand(hand))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        itemStack.hurtAndBreak(1, user, hand.asEquipmentSlot())
        // MIGRATION2612_0 +++++ ADD END +++++ */
        if (!user.isCreative) user.giveExperiencePoints(-experienceCost)

        // MIGRATION2612_0 ----- DELETE START ----- //
        user.cooldowns.addCooldown(this, level.random.randomInt(10.0 / frequency))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        user.cooldowns.addCooldown(itemStack, level.random.randomInt(10.0 / frequency))
        // MIGRATION2612_0 +++++ ADD END +++++ */

        // 統計
        user.awardStat(Stats.ITEM_USED.get(this))

        // エフェクト
        level.playSound(null, user.x, user.y, user.z, SoundEventCard.MAGIC2.soundEvent, SoundSource.PLAYERS, 0.6F, 0.90F + (level.random.nextFloat() - 0.5F) * 0.3F)

        // MIGRATION2612_0 ----- DELETE START ----- //
        return InteractionResultHolder.consume(itemStack)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        return InteractionResult.CONSUME
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }
    // MIGRATION2612_0 ----- DELETE START ----- //

    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
        return true
    }

    override fun postHurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        stack.hurtAndBreak(2, attacker, EquipmentSlot.MAINHAND)
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
}

/**
 * 杖を立てて構えた姿勢で持つためのアイテムモデルなのだ～🌱
 *
 * 柄が鉛直から 17.2 度だけ前に倒れて、全長が 1.5 ブロックになり、柄の下端から 3 分の 1 の点が手に来る値なのだ～🌱
 * 左手用の値は、[net.minecraft.client.renderer.block.model.ItemTransform] が左手のときだけ [net.minecraft.client.renderer.block.model.ItemTransform.rotation] の Y と Z を反転するから、それを打ち消してあるのだ～🌱
 */
private fun createShootingStaffModel(texture: Identifier): ModelData {
    return ModelData(
        parent = identifierOf("item/handheld"),
        textures = ModelTexturesData(
            "layer0" to texture.string,
        ),
        display = ModelDisplayData(
            thirdPersonRightHand = ModelDisplayEntryData(rotation = listOf(0, -90, -30), translation = listOf(0, 1, 4), scale = listOf(1.2F, 1.2F, 1.2F)),
            thirdPersonLeftHand = ModelDisplayEntryData(rotation = listOf(0, 90, 30), translation = listOf(0, 1, 4), scale = listOf(1.2F, 1.2F, 1.2F)),
            firstPersonRightHand = ModelDisplayEntryData(rotation = listOf(0, -90, 60), translation = listOf(1.5F, 4.33F, -1.2F), scale = listOf(0.9F, 0.9F, 0.9F)),
            firstPersonLeftHand = ModelDisplayEntryData(rotation = listOf(0, 90, -60), translation = listOf(1.5F, 4.33F, -1.2F), scale = listOf(0.9F, 0.9F, 0.9F)),
        ),
    )
}
