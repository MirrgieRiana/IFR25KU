package miragefairy2024.client.mod.entity

import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry
import miragefairy2024.ModContext
import miragefairy2024.client.util.registerEntityRenderer
import miragefairy2024.mod.entity.AntimatterBoltCard
import miragefairy2024.mod.entity.ChaosCubeCard
import miragefairy2024.mod.entity.EtheroballisticBoltCard
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import java.util.function.Supplier

context(_: ModContext)
fun initEntityClientModule() {
    EntityModelLayerRegistry.register(AntimatterBoltEntityRenderer.MAIN.entityModelLayer, AntimatterBoltEntityRenderer.MAIN.provider)
    AntimatterBoltCard.entityType.registerEntityRenderer(::AntimatterBoltEntityRenderer)
    EntityModelLayerRegistry.register(ChaosCubeEntityRenderer.ROOT.entityModelLayer, ChaosCubeEntityRenderer.ROOT.provider)
    ChaosCubeCard.entityType.registerEntityRenderer(::ChaosCubeEntityRenderer)
    EntityModelLayerRegistry.register(EtheroballisticBoltEntityRenderer.MAIN.entityModelLayer, EtheroballisticBoltEntityRenderer.MAIN.provider)
    EtheroballisticBoltCard.entityType.registerEntityRenderer(::EtheroballisticBoltEntityRenderer)
}

class EntityModelLayerCard(
    identifier: Identifier,
    layerName: String,
    private val textureWidth: Int,
    private val textureHeight: Int,
    private val configurator: (PartDefinition) -> Unit,
) {
    val entityModelLayer = ModelLayerLocation(identifier, layerName)
    val provider = Supplier {
        val modelData = MeshDefinition()
        configurator(modelData.root)
        LayerDefinition.create(modelData, textureWidth, textureHeight)
    }
}
