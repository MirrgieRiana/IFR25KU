package miragefairy2024.mod.enchantment.contents

import miragefairy2024.ModContext
import miragefairy2024.mixins.api.BlockCallback
import miragefairy2024.mod.enchantment.EnchantmentCard
import miragefairy2024.util.get
import mirrg.kotlin.java.hydrogen.orNull
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.item.enchantment.EnchantmentHelper

context(_: ModContext)
fun initSmelting() {
    BlockCallback.GET_DROPS_BY_ENTITY.register { state, level, _, _, _, tool, drops ->
        val smeltingLevel = EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess()[Registries.ENCHANTMENT, EnchantmentCard.SMELTING.key], tool)
        if (smeltingLevel == 0) return@register drops
        val isCorrectToolForDrops = when (tool) {
            is ItemStack -> tool.isCorrectToolForDrops(state)
            is ItemStackTemplate -> tool.create().isCorrectToolForDrops(state)
            else -> tool.get(DataComponents.TOOL)?.isCorrectForDrops(state) ?: false
        }
        if (!isCorrectToolForDrops) return@register drops
        drops.map {
            val input = SingleRecipeInput(it)
            val recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level).orNull ?: return@map it
            val result: ItemStack = recipe.value.assemble(input)
            if (result.isEmpty) return@map it
            result.copyWithCount(it.count)
        }
    }
}
