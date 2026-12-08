package miragefairy2024.client.mod.recipeviewer.vanilla

import miragefairy2024.mod.recipeviewer.vanilla.ScreenEventSource
import miragefairy2024.mod.recipeviewer.views.EmptyView
import miragefairy2024.util.empty
import miragefairy2024.util.text
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.Minecraft
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import org.junit.jupiter.api.AfterEach
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Assertions
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.junit.jupiter.api.BeforeEach
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.junit.jupiter.api.Test
import org.lwjgl.glfw.GLFW
/* MIGRATION2612_0 +++++ ADD START +++++ //
import org.mockito.MockedStatic
// MIGRATION2612_0 +++++ ADD END +++++ */
import org.mockito.Mockito

private fun Screen.pressKey(keyCode: Int) =
    // MIGRATION2612_0 ----- DELETE START ----- //
    this.keyPressed(keyCode, 0, 0)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    this.keyPressed(KeyEvent(keyCode, 0, 0))
    // MIGRATION2612_0 +++++ ADD END +++++ */

// MIGRATION2612_0 ----- DELETE START ----- //
private fun Screen.click(mouseX: Double, mouseY: Double, button: Int) = this.mouseClicked(mouseX, mouseY, button)
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
private fun Screen.click(mouseX: Double, mouseY: Double, button: Int) = this.mouseClicked(MouseButtonEvent(mouseX, mouseY, MouseButtonInfo(button, 0)), false)
// MIGRATION2612_0 +++++ ADD END +++++ */

private class KeyboardViewScreen : ViewScreen(text { empty() }) {
    override fun createRootView(screenEventSource: ScreenEventSource) = EmptyView()

    fun initialize() {
        width = 200
        height = 200
        init()
    }

    fun register(widget: AbstractWidget) {
        addRenderableWidget(widget)
    }
}

class ViewScreenTest {

    /* MIGRATION2612_0 +++++ ADD START +++++ //
    private lateinit var minecraftMock: MockedStatic<Minecraft>

    @BeforeEach
    fun mockMinecraft() {
        val minecraft: Minecraft = Mockito.mock(Minecraft::class.java)
        minecraftMock = Mockito.mockStatic(Minecraft::class.java)
        minecraftMock.`when`<Minecraft> { Minecraft.getInstance() }.thenReturn(minecraft)
    }

    @AfterEach
    fun closeMinecraftMock() {
        minecraftMock.close()
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */

    @Test
    fun `未消費の欄外クリックだけで入力欄のフォーカスを外すのだ`() {
        Mockito.mockStatic(Screen::class.java).use {
            val screen = KeyboardViewScreen()
            val font: Font = Mockito.mock(Font::class.java)
            val editBox: EditBox = EditBox(font, 80, 80, 40, 20, text { empty() })
            val consumingWidget: EditBox = object : EditBox(font, 140, 80, 40, 20, text { empty() }) {
                // MIGRATION2612_0 ----- DELETE START ----- //
                override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                override fun isMouseOver(mouseX: Double, mouseY: Double) = mouseX == 130.0 && mouseY == 90.0
                override fun shouldTakeFocusAfterInteraction() = false

                override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
                    val mouseX = event.x()
                    val mouseY = event.y()
                    val button = event.button()
                // MIGRATION2612_0 +++++ ADD END +++++ */
                    if (mouseX != 130.0 || mouseY != 90.0 || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false
                    // このテストの実行時は Mixin が適用されないため、子が消費したことを直接通知するのだ～🌱
                    screen.`mirageFairy2024$onChildMouseClickConsumed`()
                    return true
                }
            }
            screen.initialize()
            screen.register(editBox)
            screen.register(consumingWidget)
            try {
                screen.focused = editBox
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(screen.click(90.0, 90.0, GLFW.GLFW_MOUSE_BUTTON_RIGHT))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(screen.click(90.0, 90.0, GLFW.GLFW_MOUSE_BUTTON_RIGHT))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertSame(editBox, screen.focused)
                Assertions.assertFalse(screen.click(20.0, 20.0, GLFW.GLFW_MOUSE_BUTTON_LEFT))
                Assertions.assertNull(screen.focused)
                Assertions.assertFalse(editBox.isFocused)

                screen.focused = editBox
                Assertions.assertTrue(screen.click(130.0, 90.0, GLFW.GLFW_MOUSE_BUTTON_LEFT))
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertSame(consumingWidget, screen.focused)
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertSame(editBox, screen.focused)
                // MIGRATION2612_0 +++++ ADD END +++++ */

                screen.focused = editBox
                // MIGRATION2612_0 ----- DELETE START ----- //
                Assertions.assertFalse(screen.click(130.0, 90.0, GLFW.GLFW_MOUSE_BUTTON_RIGHT))
                // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(screen.click(130.0, 90.0, GLFW.GLFW_MOUSE_BUTTON_RIGHT))
                // MIGRATION2612_0 +++++ ADD END +++++ */
                Assertions.assertNull(screen.focused)
            } finally {
                screen.removed()
            }
            Assertions.assertEquals(listOf(editBox, consumingWidget), screen.children())
        }
    }

    @Test
    fun `画面のホイールを重なる子へ一度ずつ渡すのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        Mockito.mockStatic(Screen::class.java).use {
            val screen = KeyboardViewScreen()
            val background: AbstractWidget = Mockito.mock(AbstractWidget::class.java)
            val child: AbstractWidget = Mockito.mock(AbstractWidget::class.java)
            Mockito.`when`(background.isMouseOver(10.0, 20.0)).thenReturn(true)
            Mockito.`when`(child.isMouseOver(10.0, 20.0)).thenReturn(true)
            Mockito.`when`(child.mouseScrolled(10.0, 20.0, 0.0, -1.0)).thenReturn(true)
            screen.initialize()
            screen.register(background)
            screen.register(child)
            try {
                Assertions.assertTrue(screen.mouseScrolled(10.0, 20.0, 0.0, -1.0))
                Mockito.verify(background).mouseScrolled(10.0, 20.0, 0.0, -1.0)
                Mockito.verify(child).mouseScrolled(10.0, 20.0, 0.0, -1.0)
            } finally {
                screen.removed()
            }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val screen = KeyboardViewScreen()
        val background: AbstractWidget = Mockito.mock(AbstractWidget::class.java)
        val child: AbstractWidget = Mockito.mock(AbstractWidget::class.java)
        Mockito.`when`(background.isMouseOver(10.0, 20.0)).thenReturn(true)
        Mockito.`when`(child.isMouseOver(10.0, 20.0)).thenReturn(true)
        Mockito.`when`(child.mouseScrolled(10.0, 20.0, 0.0, -1.0)).thenReturn(true)
        screen.initialize()
        screen.register(background)
        screen.register(child)
        try {
            Assertions.assertTrue(screen.mouseScrolled(10.0, 20.0, 0.0, -1.0))
            Mockito.verify(background).mouseScrolled(10.0, 20.0, 0.0, -1.0)
            Mockito.verify(child).mouseScrolled(10.0, 20.0, 0.0, -1.0)
        } finally {
            screen.removed()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `入力欄の上下はフォーカスを移動し左右はカーソルを移動するのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        Mockito.mockStatic(Screen::class.java).use {
            val font: Font = Mockito.mock(Font::class.java)
            Mockito.`when`(font.plainSubstrByWidth(Mockito.anyString(), Mockito.anyInt())).thenAnswer { it.getArgument<String>(0) }
            Mockito.`when`(font.plainSubstrByWidth(Mockito.anyString(), Mockito.anyInt(), Mockito.anyBoolean())).thenAnswer { it.getArgument<String>(0) }
            val screen = KeyboardViewScreen()
            val keys = mutableListOf<Int>()
            val editBox: EditBox = object : EditBox(font, 80, 80, 40, 20, text { empty() }) {
                override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
                    keys += keyCode
                    return super.keyPressed(keyCode, scanCode, modifiers)
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val font: Font = Mockito.mock(Font::class.java)
        Mockito.`when`(font.plainSubstrByWidth(Mockito.anyString(), Mockito.anyInt())).thenAnswer { it.getArgument<String>(0) }
        Mockito.`when`(font.plainSubstrByWidth(Mockito.anyString(), Mockito.anyInt(), Mockito.anyBoolean())).thenAnswer { it.getArgument<String>(0) }
        val screen = KeyboardViewScreen()
        val keys = mutableListOf<Int>()
        val editBox: EditBox = object : EditBox(font, 80, 80, 40, 20, text { empty() }) {
            override fun keyPressed(event: KeyEvent): Boolean {
                val keyCode = event.key()
                val scanCode = event.scancode()
                val modifiers = event.modifiers()
                keys += keyCode
                return super.keyPressed(KeyEvent(keyCode, scanCode, modifiers))
            }
        }
        val buttons = mapOf(
            GLFW.GLFW_KEY_UP to Button.builder(text { empty() }) { }.bounds(80, 20, 40, 20).build(),
            GLFW.GLFW_KEY_DOWN to Button.builder(text { empty() }) { }.bounds(80, 140, 40, 20).build(),
            GLFW.GLFW_KEY_LEFT to Button.builder(text { empty() }) { }.bounds(20, 80, 40, 20).build(),
            GLFW.GLFW_KEY_RIGHT to Button.builder(text { empty() }) { }.bounds(140, 80, 40, 20).build(),
        )
        screen.initialize()
        screen.register(editBox)
        buttons.values.forEach {
            screen.register(it)
        }
        editBox.value = "abcd"
        try {
            buttons.forEach { (keyCode, button) ->
                screen.focused = editBox
                editBox.moveCursorTo(2, false)
                keys.clear()

                val handled = screen.keyPressed(KeyEvent(keyCode, 0, 0))

                Assertions.assertEquals(listOf(keyCode), keys)
                when (keyCode) {
                    GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                        Assertions.assertFalse(handled)
                        Assertions.assertSame(button, screen.focused)
                    }
                    GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                        Assertions.assertTrue(handled)
                        Assertions.assertSame(editBox, screen.focused)
                        Assertions.assertEquals(if (keyCode == GLFW.GLFW_KEY_LEFT) 1 else 3, editBox.cursorPosition)
                    }
        // MIGRATION2612_0 +++++ ADD END +++++ */
                }
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            val buttons = mapOf(
                GLFW.GLFW_KEY_UP to Button.builder(text { empty() }) { }.bounds(80, 20, 40, 20).build(),
                GLFW.GLFW_KEY_DOWN to Button.builder(text { empty() }) { }.bounds(80, 140, 40, 20).build(),
                GLFW.GLFW_KEY_LEFT to Button.builder(text { empty() }) { }.bounds(20, 80, 40, 20).build(),
                GLFW.GLFW_KEY_RIGHT to Button.builder(text { empty() }) { }.bounds(140, 80, 40, 20).build(),
            )
            screen.initialize()
            screen.register(editBox)
            buttons.values.forEach {
                screen.register(it)
            }
            editBox.value = "abcd"
            try {
                buttons.forEach { (keyCode, button) ->
                    screen.focused = editBox
                    editBox.moveCursorTo(2, false)
                    keys.clear()

                    val handled = screen.pressKey(keyCode)

                    Assertions.assertEquals(listOf(keyCode), keys)
                    when (keyCode) {
                        GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                            Assertions.assertFalse(handled)
                            Assertions.assertSame(button, screen.focused)
                        }
                        GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                            Assertions.assertTrue(handled)
                            Assertions.assertSame(editBox, screen.focused)
                            Assertions.assertEquals(if (keyCode == GLFW.GLFW_KEY_LEFT) 1 else 3, editBox.cursorPosition)
                        }
                    }
                }
            } finally {
                screen.removed()
            }
            // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        } finally {
            screen.removed()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

    @Test
    fun `入力欄が消費した上下キーではフォーカスを移動しないのだ`() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        Mockito.mockStatic(Screen::class.java).use {
            val screen = KeyboardViewScreen()
            val keys = mutableListOf<Int>()
            val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 80, 80, 40, 20, text { empty() }) {
                override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
                    keys += keyCode
                    return true
                }
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val screen = KeyboardViewScreen()
        val keys = mutableListOf<Int>()
        val editBox: EditBox = object : EditBox(Mockito.mock(Font::class.java), 80, 80, 40, 20, text { empty() }) {
            override fun keyPressed(event: KeyEvent): Boolean {
                val keyCode = event.key()
                val scanCode = event.scancode()
                val modifiers = event.modifiers()
                keys += keyCode
                return true
        // MIGRATION2612_0 +++++ ADD END +++++ */
            }
            // MIGRATION2612_0 ----- DELETE START ----- //
            screen.initialize()
            screen.register(editBox)
            screen.register(Button.builder(text { empty() }) { }.bounds(80, 20, 40, 20).build())
            screen.register(Button.builder(text { empty() }) { }.bounds(80, 140, 40, 20).build())
            screen.focused = editBox
            try {
                listOf(GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN).forEach { keyCode ->
                    keys.clear()
            // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        }
        screen.initialize()
        screen.register(editBox)
        screen.register(Button.builder(text { empty() }) { }.bounds(80, 20, 40, 20).build())
        screen.register(Button.builder(text { empty() }) { }.bounds(80, 140, 40, 20).build())
        screen.focused = editBox
        try {
            listOf(GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN).forEach { keyCode ->
                keys.clear()
        // MIGRATION2612_0 +++++ ADD END +++++ */

                    // MIGRATION2612_0 ----- DELETE START ----- //
                    Assertions.assertTrue(screen.pressKey(keyCode))
                    // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertTrue(screen.keyPressed(KeyEvent(keyCode, 0, 0)))
                // MIGRATION2612_0 +++++ ADD END +++++ */

            // MIGRATION2612_0 ----- DELETE START ----- //
                    Assertions.assertSame(editBox, screen.focused)
                    Assertions.assertEquals(listOf(keyCode), keys)
                }
            } finally {
                screen.removed()
            // MIGRATION2612_0 ----- DELETE END ----- //
                /* MIGRATION2612_0 +++++ ADD START +++++ //
                Assertions.assertSame(editBox, screen.focused)
                Assertions.assertEquals(listOf(keyCode), keys)
                // MIGRATION2612_0 +++++ ADD END +++++ */
            }
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        } finally {
            screen.removed()
        // MIGRATION2612_0 +++++ ADD END +++++ */
        }
    }

}
