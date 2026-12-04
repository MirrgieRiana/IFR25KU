package miragefairy2024.client.migration

import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.resources.Identifier

fun TextureMapping.put__MIGRATION2612_989_ReplaceMethod(slot: TextureSlot, texture: Identifier): TextureMapping {
    return this.put(slot, Material(texture))
}
