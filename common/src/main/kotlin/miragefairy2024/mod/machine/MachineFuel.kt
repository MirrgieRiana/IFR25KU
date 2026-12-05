package miragefairy2024.mod.machine

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder

data class MachineFuel(val fuelMax: Int, val fuel: Int) {
    companion object {
        val CODEC: MapCodec<MachineFuel> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                Codec.INT.fieldOf("FuelMax").orElse(0).forGetter { it.fuelMax },
                Codec.INT.fieldOf("Fuel").orElse(0).forGetter { it.fuel },
            ).apply(instance, ::MachineFuel)
        }
    }
}
