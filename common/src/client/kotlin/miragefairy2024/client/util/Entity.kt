package miragefairy2024.client.util

import dev.architectury.registry.client.level.entity.EntityRendererRegistry
import miragefairy2024.ModContext
import miragefairy2024.ModEvents
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

context(_: ModContext)
fun <E : Entity> (() -> EntityType<E>).registerEntityRenderer(entityRendererFactory: EntityRendererProvider<E>) {
    ModEvents.onClientInit {
        EntityRendererRegistry.register(this, entityRendererFactory)
    }
}
