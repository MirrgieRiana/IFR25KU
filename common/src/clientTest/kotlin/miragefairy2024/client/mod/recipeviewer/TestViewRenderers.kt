package miragefairy2024.client.mod.recipeviewer

import miragefairy2024.client.mod.recipeviewer.common.ItemViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.MultiLineTextViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.NinePatchImageViewRenderer
import miragefairy2024.client.mod.recipeviewer.common.TooltipBackgroundViewRenderer
import miragefairy2024.mod.recipeviewer.views.ItemView
import miragefairy2024.mod.recipeviewer.views.MultiLineTextView
import miragefairy2024.mod.recipeviewer.views.NinePatchImageView
import miragefairy2024.mod.recipeviewer.views.TooltipBackgroundView

// 配置時に各レジストリが凍結されるため、どのテストを先に実行しても初回の配置前に共通の描画処理を登録するのだ～🌱
private val testViewRenderers by lazy {
    ViewRendererRegistry.register(NinePatchImageView::class.java, NinePatchImageViewRenderer)
    ViewRendererRegistry.register(TooltipBackgroundView::class.java, TooltipBackgroundViewRenderer)
    ViewRendererRegistry.register(ItemView::class.java, ItemViewRenderer)
    ViewRendererRegistry.register(MultiLineTextView::class.java, MultiLineTextViewRenderer)
}

internal fun initTestViewRenderers() = testViewRenderers
