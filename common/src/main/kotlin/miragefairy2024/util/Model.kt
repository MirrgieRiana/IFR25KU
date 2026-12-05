package miragefairy2024.util

import com.google.gson.JsonElement
import miragefairy2024.DataGenerationEvents
import miragefairy2024.ModContext
import mirrg.kotlin.gson.hydrogen.jsonArray
import mirrg.kotlin.gson.hydrogen.jsonElement
import mirrg.kotlin.gson.hydrogen.jsonObject
import mirrg.kotlin.gson.hydrogen.jsonObjectNotNull
import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.model.TextureSlot
import net.minecraft.data.models.model.TexturedModel
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import java.util.Optional
import java.util.function.BiConsumer
import java.util.function.Supplier


// Model Builder

fun Model(creator: (TextureMapping) -> ModelData): ModelTemplate = object : ModelTemplate(Optional.empty(), Optional.empty()) {
    override fun create(id: Identifier, textures: TextureMapping, modelCollector: BiConsumer<Identifier, Supplier<JsonElement>>): Identifier {
        modelCollector.accept(id) { creator(textures).toJsonElement() }
        return id
    }
}

fun Model(parent: Identifier, vararg textureKeys: TextureSlot) = ModelTemplate(Optional.of(parent), Optional.empty(), *textureKeys)

fun Model(parent: Identifier, variant: String, vararg textureKeys: TextureSlot) = ModelTemplate(Optional.of(parent), Optional.of(variant), *textureKeys)

class ModelData(
    val parent: Identifier? = null,
    val ambientOcclusion: Boolean? = null,
    val textures: ModelTexturesData? = null,
    val elements: ModelElementsData? = null,
    val display: ModelDisplayData? = null,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        "parent" to parent?.string?.jsonElement,
        "ambientocclusion" to ambientOcclusion?.jsonElement,
        "textures" to textures?.toJsonElement(),
        "elements" to elements?.toJsonElement(),
        "display" to display?.toJsonElement(),
    )
}

class ModelTexturesData(val textures: List<Pair<String, String>>) {
    fun toJsonElement(): JsonElement = textures.map { it.first to it.second.jsonElement }.jsonObject
}

fun ModelTexturesData(vararg textures: Pair<String, String>) = ModelTexturesData(textures.toList())

class ModelElementsData(val elements: List<ModelElementData>) {
    fun toJsonElement(): JsonElement = elements.map { it.toJsonElement() }.jsonArray
}

fun ModelElementsData(vararg elements: ModelElementData) = ModelElementsData(elements.toList())

class ModelElementData(
    val from: List<Number>,
    val to: List<Number>,
    val faces: ModelFacesData,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        "from" to from.map { it.jsonElement }.jsonArray,
        "to" to to.map { it.jsonElement }.jsonArray,
        "faces" to faces.toJsonElement(),
    )
}

class ModelFacesData(
    val down: ModelFaceData? = null,
    val up: ModelFaceData? = null,
    val north: ModelFaceData? = null,
    val south: ModelFaceData? = null,
    val west: ModelFaceData? = null,
    val east: ModelFaceData? = null,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        "down" to down?.toJsonElement(),
        "up" to up?.toJsonElement(),
        "north" to north?.toJsonElement(),
        "south" to south?.toJsonElement(),
        "west" to west?.toJsonElement(),
        "east" to east?.toJsonElement(),
    )
}

class ModelDisplayData(
    val thirdPersonRightHand: ModelDisplayEntryData? = null,
    val thirdPersonLeftHand: ModelDisplayEntryData? = null,
    val firstPersonRightHand: ModelDisplayEntryData? = null,
    val firstPersonLeftHand: ModelDisplayEntryData? = null,
    val head: ModelDisplayEntryData? = null,
    val gui: ModelDisplayEntryData? = null,
    val ground: ModelDisplayEntryData? = null,
    val fixed: ModelDisplayEntryData? = null,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND.serializedName to thirdPersonRightHand?.toJsonElement(),
        ItemDisplayContext.THIRD_PERSON_LEFT_HAND.serializedName to thirdPersonLeftHand?.toJsonElement(),
        ItemDisplayContext.FIRST_PERSON_RIGHT_HAND.serializedName to firstPersonRightHand?.toJsonElement(),
        ItemDisplayContext.FIRST_PERSON_LEFT_HAND.serializedName to firstPersonLeftHand?.toJsonElement(),
        ItemDisplayContext.HEAD.serializedName to head?.toJsonElement(),
        ItemDisplayContext.GUI.serializedName to gui?.toJsonElement(),
        ItemDisplayContext.GROUND.serializedName to ground?.toJsonElement(),
        ItemDisplayContext.FIXED.serializedName to fixed?.toJsonElement(),
    )
}

class ModelDisplayEntryData(
    val rotation: List<Number>? = null,
    val translation: List<Number>? = null,
    val scale: List<Number>? = null,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        "rotation" to rotation?.map { it.jsonElement }?.jsonArray,
        "translation" to translation?.map { it.jsonElement }?.jsonArray,
        "scale" to scale?.map { it.jsonElement }?.jsonArray,
    )
}

class ModelFaceData(
    val uv: List<Number>? = null,
    val rotation: Int? = null,
    val texture: String,
    val tintindex: Int? = null,
    val cullface: String? = null,
) {
    fun toJsonElement(): JsonElement = jsonObjectNotNull(
        "uv" to uv?.map { it.jsonElement }?.jsonArray,
        "rotation" to rotation?.jsonElement,
        "texture" to texture.jsonElement,
        "tintindex" to tintindex?.jsonElement,
        "cullface" to cullface?.jsonElement,
    )
}


// Util

fun TextureMapping(vararg entries: Pair<TextureSlot, Identifier>, initializer: TextureMapping.() -> Unit = {}): TextureMapping {
    val textureMapping = TextureMapping()
    entries.forEach {
        textureMapping.put(it.first, it.second)
    }
    initializer(textureMapping)
    return textureMapping
}

val TextureSlot.string get() = this.toString()

infix fun ModelTemplate.with(textureMapping: TextureMapping): TexturedModel = TexturedModel.createDefault({ textureMapping }, this).get(Blocks.AIR)
fun ModelTemplate.with(vararg textureEntries: Pair<TextureSlot, Identifier>) = this with TextureMapping(*textureEntries)

fun createEmptyModel(particleTexture: Identifier): ModelData {
    return ModelData(
        parent = ResourceLocation("block/block"),
        textures = ModelTexturesData("particle" to particleTexture.string),
        elements = ModelElementsData(),
    )
}


// registerModelGeneration

context(_: ModContext)
fun registerModelGeneration(identifierGetter: () -> Identifier, texturedModelCreator: () -> TexturedModel) = DataGenerationEvents.onGenerateBlockModel {
    val texturedModel = texturedModelCreator()
    texturedModel.template.create(identifierGetter(), texturedModel.mapping, it.modelOutput)
}

context(_: ModContext)
@JvmName("registerItemModelGeneration")
fun (() -> Item).registerModelGeneration(texturedModelCreator: () -> TexturedModel) = registerModelGeneration({ "item/" * this().getIdentifier() }) { texturedModelCreator() }

context(_: ModContext)
@JvmName("registerItemModelGeneration")
fun (() -> Item).registerModelGeneration(model: ModelTemplate, textureMappingCreator: () -> TextureMapping = { TextureMapping.layer0(this()) }) = this.registerModelGeneration { model with textureMappingCreator() }

context(_: ModContext)
@JvmName("registerItemGeneratedModelGeneration")
fun (() -> Item).registerGeneratedModelGeneration(textureIdentifierGetter: (Item) -> Identifier) = DataGenerationEvents.onGenerateFlatItemModel {
    val item = this()
    Pair(item, textureIdentifierGetter(item))
}

context(_: ModContext)
@JvmName("registerItemGeneratedModelGeneration")
fun (() -> Item).registerGeneratedModelGeneration() = this.registerGeneratedModelGeneration { "item/" * it.getIdentifier() }

context(_: ModContext)
@JvmName("registerItemBlockGeneratedModelGeneration")
fun (() -> Item).registerBlockGeneratedModelGeneration(block: () -> Block) = this.registerGeneratedModelGeneration { "block/" * block().getIdentifier() }

context(_: ModContext)
@JvmName("registerBlockModelGeneration")
fun (() -> Block).registerModelGeneration(texturedModelFactory: TexturedModel.Provider) = registerModelGeneration({ "block/" * this().getIdentifier() }) { texturedModelFactory.get(this()) }

context(_: ModContext)
fun registerModelDataModelGeneration(identifierGetter: () -> Identifier, modelDataCreator: () -> ModelData) = DataGenerationEvents.onGenerateBlockModel2 {
    Pair(identifierGetter(), { modelDataCreator().toJsonElement() })
}

context(_: ModContext)
@JvmName("registerItemModelDataModelGeneration")
fun (() -> Item).registerModelDataModelGeneration(modelDataCreator: () -> ModelData) = registerModelDataModelGeneration({ "item/" * this().getIdentifier() }, modelDataCreator)

context(_: ModContext)
@JvmName("registerBlockModelDataModelGeneration")
fun (() -> Block).registerModelDataModelGeneration(modelDataCreator: () -> ModelData) = registerModelDataModelGeneration({ "block/" * this().getIdentifier() }, modelDataCreator)

context(_: ModContext)
fun (() -> Block).registerCrossBlockModelGeneration() = DataGenerationEvents.onGenerateCrossBlockModel {
    val identifier = "block/" * this().getIdentifier()
    Pair(identifier, identifier)
}
