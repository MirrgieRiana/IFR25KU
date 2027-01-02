package miragefairy2024.client
/* MIGRATION2612_0 +++++ ADD START +++++ //

import com.google.gson.JsonParser
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import com.mojang.serialization.MapCodec
import miragefairy2024.client.util.registerItemTintSources
import miragefairy2024.client.util.toItemTintSource
import miragefairy2024.mod.ItemTint
import net.minecraft.client.color.item.Constant
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.resources.Identifier
import net.minecraft.util.ExtraCodecs
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class ItemTintSourceTest {
    @Test
    fun roundTripsReorderedTintsWithConstantColor() {
        val mapper = ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out ItemTintSource>>()
        mapper.put(Identifier.withDefaultNamespace("constant"), Constant.MAP_CODEC)
        registerItemTintSources { identifier, codec ->
            mapper.put(identifier, codec)
        }
        val codec: Codec<List<ItemTintSource>> = mapper.codec(Identifier.CODEC).dispatch<ItemTintSource>({ it.type() }, { it }).listOf()
        val tints = listOf(ItemTint.Fairy.HAIR, ItemTint.Constant(0xFF123456.toInt()), ItemTint.Fairy.SKIN, ItemTint.Fairy.DRESS, ItemTint.Fairy.BACK, ItemTint.Fairy.FRONT, ItemTint.FairyQuest, ItemTint.Trait)
        val json = codec.encodeStart(JsonOps.INSTANCE, tints.map { it.toItemTintSource() }).getOrThrow()
        val expected = JsonParser.parseString(
            """
            [
              {"type":"miragefairy2024:fairy","part":"hair"},
              {"type":"minecraft:constant","value":-15584170},
              {"type":"miragefairy2024:fairy","part":"skin"},
              {"type":"miragefairy2024:fairy","part":"dress"},
              {"type":"miragefairy2024:fairy","part":"back"},
              {"type":"miragefairy2024:fairy","part":"front"},
              {"type":"miragefairy2024:fairy_quest"},
              {"type":"miragefairy2024:trait"}
            ]
            """.trimIndent(),
        )
        Assertions.assertEquals(expected, json)
        val decoded = codec.parse(JsonOps.INSTANCE, expected).getOrThrow()
        Assertions.assertEquals(expected, codec.encodeStart(JsonOps.INSTANCE, decoded).getOrThrow())
    }
}
// MIGRATION2612_0 +++++ ADD END +++++ */
