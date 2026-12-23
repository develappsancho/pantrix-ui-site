package com.pantrixui.site.feature.components

import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.foundation.token.style.PantrixStyleKey
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The page's styles against the library's own: every style of the components' jar is in [STYLE_KEYS], so that a
 * component whose style the library adds shows it. A style left out was shown by nothing, and said by no test.
 */
class StyleKeysTest {
    @Test
    fun the_page_knows_every_style_the_library_has() {
        val library = libraryStyles()
        assertTrue("ButtonStyle" in library, "the jar's styles were not read: $library")
        assertEquals(library, STYLE_KEYS.keys.sorted())
    }

    /** What the page writes of each field: no name of a class of the library is left in it. */
    @Test
    fun every_value_of_every_style_is_written_for_a_reader() {
        val raw = STYLE_KEYS.keys.flatMap { name ->
            val values = presetValues(name).orEmpty().values.flatMap { it.entries }
            values.filter { (_, value) -> "Spec." in value || "(" in value.removePrefix("Color(") }
                .map { (field, value) -> "$name.$field = $value" }
        }
        assertEquals(emptyList(), raw.distinct())
    }

    /** The names of the public styles in the jar the components come from, each a class whose companion is its key. */
    private fun libraryStyles(): List<String> {
        val jar = File(ButtonStyle::class.java.protectionDomain.codeSource.location.toURI())
        val names = ZipFile(jar).use { zip ->
            zip.entries().asSequence().map { it.name }.filter { it.endsWith("Style\$Companion.class") }.toList()
        }
        return names.map { it.removeSuffix("\$Companion.class").replace('/', '.') }
            .filter { PantrixStyleKey::class.java.isAssignableFrom(Class.forName("$it\$Companion")) }
            .map { it.substringAfterLast('.') }
            .sorted()
    }
}
