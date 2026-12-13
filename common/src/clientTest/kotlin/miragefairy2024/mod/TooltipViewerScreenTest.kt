package miragefairy2024.mod

import miragefairy2024.ClientProxy
import miragefairy2024.MessageViewScreenDefinition
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.bootstrapMinecraftTestRegistries
// MIGRATION2612_0 +++++ ADD END +++++ */
import miragefairy2024.clientProxy
import miragefairy2024.mod.common.KeyMappingType
import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.view.IntPoint
import miragefairy2024.mod.recipeviewer.view.RenderingProxy
import miragefairy2024.mod.recipeviewer.view.ViewController
import miragefairy2024.mod.recipeviewer.views.TextFieldView
import miragefairy2024.mod.recipeviewer.views.YScrollContainerView
import miragefairy2024.util.invoke
import miragefairy2024.util.text
import mirrg.kotlin.helium.atLeast
import net.minecraft.SharedConstants
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.server.Bootstrap
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.util.FormattedCharSequence
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mockito.Mockito

private val TOOLTIP_VIEWER_RENDERING_PROXY: RenderingProxy = object : RenderingProxy {
    override fun calculateTextWidth(text: FormattedText) = text.string.length * 6
    override fun calculateTextWidth(text: FormattedCharSequence) = throw UnsupportedOperationException()
    override fun getTextHeight() = 9

    override fun wrapText(text: FormattedText, maxWidth: Int): List<FormattedCharSequence> {
        return text.string.chunked(maxWidth / 6 atLeast 1).map { FormattedCharSequence.forward(it, Style.EMPTY) }
    }
}

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TooltipViewerScreenTest {

    @BeforeAll
    fun initMinecraft() {
        SharedConstants.tryDetectVersion()
        // MIGRATION2612_0 ----- DELETE START ----- //
        Bootstrap.bootStrap()
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        bootstrapMinecraftTestRegistries()
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    @Test
    fun `画面を開くと検索欄が空でスクロール位置は先頭になるのだ`() {
        fun <T> withViews(definition: MessageViewScreenDefinition<T>, block: (TextFieldView, YScrollContainerView) -> Unit) {
            val view = definition.rootViewFactory(ScreenEventSource(), definition.createScreenState())
            view.initSizeCalculation(TOOLTIP_VIEWER_RENDERING_PROXY, { 400 }, { 240 })
            val textFields = mutableListOf<TextFieldView>()
            val scrollViews = mutableListOf<YScrollContainerView>()
            val controller = view.attachTo(IntPoint.ZERO) { child, _ ->
                if (child is TextFieldView) textFields += child
                if (child is YScrollContainerView) scrollViews += child
                ViewController.NONE
            }
            try {
                block(textFields.single(), scrollViews.single())
            } finally {
                controller.dispose()
                controller.detach()
            }
        }

        val oldProxy = clientProxy
        @Suppress("UNCHECKED_CAST")
        val delegate: ClientProxy<Any> = Mockito.mock(ClientProxy::class.java) as ClientProxy<Any>
        val screen = Any()
        val definitions = mutableListOf<MessageViewScreenDefinition<*>>()
        val proxy: ClientProxy<Any> = object : ClientProxy<Any> by delegate {
            override fun <T> createMessageViewScreen(parent: Any?, definition: MessageViewScreenDefinition<T>): Any {
                Assertions.assertNull(parent)
                definitions += definition
                return screen
            }
        }
        clientProxy = proxy
        try {
            openTooltipViewerScreen()
            val definition = definitions.single()
            Assertions.assertEquals(text { TOOLTIP_VIEWER_KEY_TRANSLATION() }, definition.title)
            Assertions.assertTrue(definition.transparentBackground)
            Assertions.assertTrue(definition.closeOnInventoryKey)
            Assertions.assertEquals(KeyMappingType.OPEN_TOOLTIP_VIEWER, definition.additionalCloseKey)
            Assertions.assertFalse(definition.closeOnOutsideClick)
            withViews(definition) { field, scrollView ->
                Assertions.assertEquals("", field.text.value)
                Assertions.assertEquals(0.0, scrollView.scrollOffsetY.value)
                field.text.value = "0,2"
                scrollView.scrollOffsetY.value = 125.5
            }

            openTooltipViewerScreen()
            withViews(definitions.last()) { field, scrollView ->
                Assertions.assertEquals("", field.text.value)
                Assertions.assertEquals(0.0, scrollView.scrollOffsetY.value)
            }
            Mockito.verify(delegate, Mockito.times(2)).setCurrentScreen(screen)
        } finally {
            clientProxy = oldProxy
        }
    }

}
