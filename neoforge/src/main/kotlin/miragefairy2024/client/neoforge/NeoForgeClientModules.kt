package miragefairy2024.client.neoforge

import miragefairy2024.ModContext
import miragefairy2024.client.mod.particle.registerParticleProviders
import net.minecraft.core.registries.Registries
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.RegisterEvent

context(_: ModContext)
fun initNeoForgeClientModules(modEventBus: IEventBus) {
    // MOD の並列構築中に Architectury の登録待ちリストへの追加が競合しないように、パーティクル型の登録後に描画プロバイダーを登録するのだ～🌱
    modEventBus.addListener(EventPriority.LOW, RegisterEvent::class.java) { event ->
        if (event.registryKey == Registries.PARTICLE_TYPE) registerParticleProviders()
    }
}
