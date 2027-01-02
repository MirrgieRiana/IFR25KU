package miragefairy2024.client.util
/* MIGRATION2612_0 +++++ ADD START +++++ //

import com.mojang.serialization.MapCodec
import miragefairy2024.MirageFairy2024
import miragefairy2024.mod.ItemTint
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.data.models.model.ItemModelUtils
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.resources.Identifier
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

fun registerItemTintSources(register: (Identifier, MapCodec<out ItemTintSource>) -> Unit) {
    register(MirageFairy2024.identifier("fairy"), FairyTintSource.MAP_CODEC)
    register(MirageFairy2024.identifier("fairy_quest"), FairyQuestTintSource.MAP_CODEC)
    register(MirageFairy2024.identifier("trait"), TraitTintSource.MAP_CODEC)
}

fun ItemTint.toItemTintSource(): ItemTintSource {
    return when (this) {
        is ItemTint.Constant -> ItemModelUtils.constantTint(this.color)
        is ItemTint.Fairy -> FairyTintSource(this)
        ItemTint.FairyQuest -> FairyQuestTintSource
        ItemTint.Trait -> TraitTintSource
    }
}

private class FairyTintSource(private val part: ItemTint.Fairy) : ItemTintSource {
    companion object {
        val MAP_CODEC: MapCodec<FairyTintSource> = StringRepresentable.fromEnum { ItemTint.Fairy.entries.toTypedArray() }.fieldOf("part").xmap(::FairyTintSource, FairyTintSource::part)
    }

    override fun calculate(itemStack: ItemStack, level: ClientLevel?, owner: LivingEntity?) = part.getColor(itemStack)

    override fun type() = MAP_CODEC
}

private object FairyQuestTintSource : ItemTintSource {
    val MAP_CODEC: MapCodec<FairyQuestTintSource> = MapCodec.unit(this)

    override fun calculate(itemStack: ItemStack, level: ClientLevel?, owner: LivingEntity?) = ItemTint.FairyQuest.getColor(itemStack)

    override fun type() = MAP_CODEC
}

private object TraitTintSource : ItemTintSource {
    val MAP_CODEC: MapCodec<TraitTintSource> = MapCodec.unit(this)

    override fun calculate(itemStack: ItemStack, level: ClientLevel?, owner: LivingEntity?) = ItemTint.Trait.getColor(itemStack)

    override fun type() = MAP_CODEC
}
// MIGRATION2612_0 +++++ ADD END +++++ */
