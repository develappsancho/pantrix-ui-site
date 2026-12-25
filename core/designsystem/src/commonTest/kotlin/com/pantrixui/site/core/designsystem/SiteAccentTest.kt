package com.pantrixui.site.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.pantrixui.site.core.model.Library
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The colour the site wears for each library: it is read as well as the blue is, and no two are alike. */
class SiteAccentTest {
    @Test
    fun what_is_written_in_an_accent_or_on_it_is_read_in_both_themes() = everyAccent { name, dark, accent ->
        val preset = PantrixPreset.colors(dark)
        val primary = accent.primary
        listOf(
            "on the fill" to (primary.onColor to primary.color),
            "on the tint" to (primary.onContainer to primary.container),
            "a link on the page" to (primary.onContainer to preset.background),
            "a link on a card" to (primary.onContainer to preset.surface),
            "a button without a fill" to (primary.color to preset.background),
            "the mark's letter" to (Color.White to accent.mark)
        ).forEach { (what, pair) ->
            val ratio = contrast(pair.first, pair.second)
            assertTrue(ratio >= AA, "$name, $what: $ratio")
        }
    }

    @Test
    fun each_library_has_a_colour_of_its_own_and_none_is_a_status_s() {
        listOf(false, true).forEach { dark ->
            val preset = PantrixPreset.colors(dark)
            val accents = Library.entries.map { SiteAccent.of(it, dark).primary.color }
            assertEquals(accents.size, accents.toSet().size)
            val statuses = listOf(preset.success, preset.warning, preset.danger, preset.neutral).map { it.color }
            assertTrue(accents.none { it in statuses })
        }
    }

    @Test
    fun compose_multiplatform_s_is_the_preset_s_own() {
        listOf(false, true).forEach { dark ->
            val preset = PantrixPreset.colors(dark)
            assertEquals(preset, preset.wearing(SiteAccent.of(Library.Multiplatform, dark)))
            assertEquals(dark, SiteColors.of(dark, Library.Android).dark)
        }
    }

    private fun everyAccent(check: (String, Boolean, SiteAccent) -> Unit) = Library.entries.forEach { library ->
        listOf(false, true).forEach { dark -> check("$library, dark $dark", dark, SiteAccent.of(library, dark)) }
    }

    /** How far apart two colours are to the eye, as WCAG counts it: 1 for one colour, 21 for black on white. */
    private fun contrast(
        one: Color,
        other: Color
    ): Float {
        val (dark, light) = listOf(one.luminance(), other.luminance()).sorted()
        return (light + ROOM) / (dark + ROOM)
    }

    private companion object {
        /** What WCAG asks of a text at level AA. */
        const val AA = 4.5f
        const val ROOM = 0.05f
    }
}
