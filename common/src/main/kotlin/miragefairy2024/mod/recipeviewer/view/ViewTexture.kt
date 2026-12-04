package miragefairy2024.mod.recipeviewer.view

// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.resources.ResourceLocation as Identifier
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.resources.Identifier
// MIGRATION2612_0 +++++ ADD END +++++ */

data class ViewTexture(val id: Identifier, val size: IntPoint, val bounds: IntRectangle)

fun ViewTexture(id: Identifier, size: IntPoint) = ViewTexture(id, size, IntPoint.ZERO.sized(size))
