package com.pantrixui.site.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class LibraryCodeTest {
    private val code =
        """
        import com.pantrixui.components.elements.button.PantrixButton
        import com.pantrixui.android.foundation.theme.PantrixTheme

        PantrixButton(text = stringResource(Res.string.save), onClick = onSave, tagKey = "Res.save")
        """.trimIndent()

    @Test
    fun an_android_app_s_code_has_its_own_packages_and_resources_and_nothing_else_changed() {
        assertEquals(code, code.inLibrary(Library.Multiplatform))
        assertEquals(
            """
            import com.pantrixui.android.components.elements.button.PantrixButton
            import com.pantrixui.android.foundation.theme.PantrixTheme

            PantrixButton(text = stringResource(R.string.save), onClick = onSave, tagKey = "Res.save")
            """.trimIndent(),
            code.inLibrary(Library.Android)
        )
    }

    @Test
    fun a_coloured_block_says_the_same_as_its_text() {
        val block = Block.Code("kotlin", lines = Highlighter.lines(code, "kotlin")).inLibrary(Library.Android)
        val text = block.lines.joinToString("\n") { line -> line.joinToString("") { it.text } }
        assertEquals(code.inLibrary(Library.Android), text)
    }
}
