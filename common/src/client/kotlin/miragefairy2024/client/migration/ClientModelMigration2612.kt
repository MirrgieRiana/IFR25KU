package miragefairy2024.client.migration

// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.model.TextureSlot
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

fun TextureMapping.put__MIGRATION2612_989_ReplaceMethod(slot: TextureSlot, texture: Identifier): TextureMapping {
    // MIGRATION2612_0 ----- DELETE START ----- //
    return this.put(slot, texture)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    return this.put(slot, Material(texture))
    // MIGRATION2612_0 +++++ ADD END +++++ */
}
