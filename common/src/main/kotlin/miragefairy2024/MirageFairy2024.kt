package miragefairy2024

import miragefairy2024.util.Identifier
import net.minecraft.world.level.block.Block

object ModEvents {
    val onConstruction = InitializationEventRegistry<() -> Unit>()
    val onInitialize = InitializationEventRegistry<() -> Unit>()
    val onClientInit = InitializationEventRegistry<() -> Unit>()
    val onTerraBlenderInitialized = InitializationEventRegistry<() -> Unit>()
}

object MirageFairy2024 {
    const val MOD_ID = "miragefairy2024"
    fun identifier(path: String) = Identifier(MOD_ID, path)
}
