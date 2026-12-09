package miragefairy2024.mod.magicplant

import com.mojang.serialization.Codec
import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.util.en
import miragefairy2024.util.ja
import miragefairy2024.util.text
import miragefairy2024.util.times
import miragefairy2024.util.translate
import mirrg.kotlin.helium.cmp
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.fabricmc.fabric.api.event.registry.RegistryAttribute
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.level.Level

// api

val traitRegistryKey: ResourceKey<Registry<Trait>> = ResourceKey.createRegistryKey(MirageFairy2024.identifier("trait"))
// MIGRATION2612_0 ----- DELETE START ----- //
val traitRegistry: Registry<Trait> = FabricRegistryBuilder.createSimple(traitRegistryKey).attribute(RegistryAttribute.SYNCED).buildAndRegister()
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
val traitRegistry: Registry<Trait> = FabricRegistryBuilder.create(traitRegistryKey).attribute(RegistryAttribute.SYNCED).buildAndRegister()
// MIGRATION2612_0 +++++ ADD END +++++ */

abstract class Trait(val style: Style, val text: Component) : Comparable<Trait> {
    companion object {
        val CODEC: Codec<Trait> = traitRegistry.byNameCodec()
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Trait> = ByteBufCodecs.registry(traitRegistryKey)
    }

    abstract val conditions: List<TraitCondition>
    abstract val primaryEffect: TraitEffectKey<*>
    abstract val traitEffectKeyEntries: List<TraitEffectKeyEntry>

    /** 呼び出された時点でそこにブロックの実体が存在しない場合があります。 */
    abstract fun getTraitEffects(level: Level, blockPos: BlockPos, blockEntity: MagicPlantBlockEntity?, traitLevel: Int): MutableTraitEffects?

    override fun compareTo(other: Trait): Int {
        (this.primaryEffect.sortValue cmp other.primaryEffect.sortValue).let { if (it != 0) return it }
        (this.getIdentifier() cmp other.getIdentifier()).let { if (it != 0) return it }
        return 0
    }
}

data class TraitEffectKeyEntry(val traitEffectKey: TraitEffectKey<*>, val factor: Double)


// init

context(_: ModContext)
fun Trait.enJa(enName: String, jaName: String) {
    en { this.getTranslationKey() to enName }
    ja { this.getTranslationKey() to jaName }
}


// util

fun Trait.getIdentifier() = traitRegistry.getKey(this)!!
// MIGRATION2612_0 ----- DELETE START ----- //
fun Identifier.toTrait() = traitRegistry.get(this)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
fun Identifier.toTrait() = traitRegistry.getValue(this)
// MIGRATION2612_0 +++++ ADD END +++++ */

fun Trait.getTranslationKey(): String = this.getIdentifier().toLanguageKey("${MirageFairy2024.MOD_ID}.trait")
fun Trait.getName() = run { text { translate(this@run.getTranslationKey()) } }

val Trait.texture get() = "textures/gui/traits/" * this.getIdentifier() * ".png"
