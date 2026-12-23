/* MIGRATION2612_0 +++++ ADD START +++++ //
package miragefairy2024.client

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.resources.Identifier

private val additionalBlockModelGetters = mutableMapOf<Identifier, () -> BlockStateModelPart>()

fun registerAdditionalBlockModelGetter(identifier: Identifier, getter: () -> BlockStateModelPart) {
    additionalBlockModelGetters[identifier] = getter
}

fun getAdditionalBlockModel(identifier: Identifier) = additionalBlockModelGetters.getValue(identifier)()
// MIGRATION2612_0 +++++ ADD END +++++ */
