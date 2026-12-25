package com.pantrixui.site

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.model.Language
import kotlin.test.Test
import kotlin.test.assertEquals

/** An `i` after an `f` keeps its dot in Turkish, where one without it is another letter, in both types. */
@OptIn(ExperimentalTestApi::class)
class TurkishTypeTest {
    @Test
    fun an_i_after_an_f_keeps_its_dot_in_turkish() {
        assertEquals(listOf(2, 2), partsOfTheI(Language.Turkish), "the dot and the stem")
        assertEquals(listOf(1, 1), partsOfTheI(Language.English), "the typeface's own letter for the two")
    }

    /** In how many parts the last letter of "fi" is drawn, in the site's running text and in Pantrix's body. */
    private fun partsOfTheI(language: Language): List<Int> {
        var parts = emptyList<Int>()
        runComposeUiTest {
            setContent {
                SiteTheme(dark = false, language = language) {
                    Column(Modifier.background(Color.White)) {
                        listOf(SiteTheme.type.body, PantrixTheme.typography.body).forEachIndexed { index, style ->
                            Box(Modifier.testTag("$index")) { Letters(style) }
                        }
                    }
                }
            }
            waitForIdle()
            parts = (0..1).map { onNodeWithTag("$it").captureToImage().toPixelMap().partsAtTheEnd() }
        }
        return parts
    }

    @Composable
    private fun Letters(style: TextStyle) =
        PantrixText("fi", style = style.copy(fontSize = 80.sp, lineHeight = 100.sp), color = Color.Black)

    /** How many runs of ink the column just inside the right edge of the drawing has. */
    private fun PixelMap.partsAtTheEnd(): Int {
        fun inked(
            x: Int,
            y: Int
        ) = this[x, y].luminance() < HALF
        val last = (width - 1 downTo 0).first { x -> (0 until height).any { inked(x, it) } }
        val column = (0 until height).map { inked(last - INSIDE, it) }
        return column.indices.count { column[it] && (it == 0 || !column[it - 1]) }
    }

    private companion object {
        /** Far enough from the edge to stand in the stem. */
        const val INSIDE = 4
        const val HALF = 0.5f
    }
}
