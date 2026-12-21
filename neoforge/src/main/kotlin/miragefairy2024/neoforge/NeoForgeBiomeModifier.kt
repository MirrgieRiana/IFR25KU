package miragefairy2024.neoforge

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.MobSpawnSettings
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.neoforged.neoforge.common.world.BiomeModifier
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo
import java.util.function.Predicate
import kotlin.jvm.optionals.getOrNull

class NeoForgeBiomeModifier(private val registration: Registration, private val features: HolderGetter<PlacedFeature>) : BiomeModifier {
    override fun modify(biome: Holder<Biome>, phase: BiomeModifier.Phase, builder: ModifiableBiomeInfo.BiomeInfo.Builder) {
        if (phase != BiomeModifier.Phase.ADD) return
        registration.modifiers.forEach {
            it(biome, features, builder)
        }
    }

    override fun codec(): MapCodec<out BiomeModifier> = registration.codec

    class Registration {
        val codec: MapCodec<NeoForgeBiomeModifier> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(RegistryOps.retrieveGetter(Registries.PLACED_FEATURE)).apply(instance) { features -> NeoForgeBiomeModifier(this, features) }
        }

        val modifiers = mutableListOf<(Holder<Biome>, HolderGetter<PlacedFeature>, ModifiableBiomeInfo.BiomeInfo.Builder) -> Unit>()

        fun addFeature(predicate: Predicate<Holder<Biome>>, step: GenerationStep.Decoration, feature: ResourceKey<PlacedFeature>) {
            modifiers += { biome, features, builder ->
                if (predicate.test(biome)) {
                    val holder = features.get(feature).getOrNull()
                    if (holder != null) builder.generationSettings.addFeature(step, holder)
                }
            }
        }

        fun addSpawn(predicate: Predicate<Holder<Biome>>, category: MobCategory, type: EntityType<*>, weight: Int, minCount: Int, maxCount: Int) {
            modifiers += { biome, _, builder ->
                if (predicate.test(biome)) {
                    // MIGRATION2612_0 ----- DELETE START ----- //
                    builder.mobSpawnSettings.addSpawn(category, MobSpawnSettings.SpawnerData(type, weight, minCount, maxCount))
                    // MIGRATION2612_0 ----- DELETE END ----- //
                    /* MIGRATION2612_0 +++++ ADD START +++++ //
                    builder.mobSpawnSettings.addSpawn(category, weight, MobSpawnSettings.SpawnerData(type, minCount, maxCount))
                    // MIGRATION2612_0 +++++ ADD END +++++ */
                }
            }
        }
    }
}
