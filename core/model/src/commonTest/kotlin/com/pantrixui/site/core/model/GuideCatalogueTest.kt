package com.pantrixui.site.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GuideCatalogueTest {
    @Test
    fun a_guide_leads_to_the_guides_listed_beside_it() {
        assertEquals("modal", GuideCatalogue.previousOf("keyboard-dismissal")?.key)
        assertEquals("number-keyboard", GuideCatalogue.nextOf("keyboard-dismissal")?.key)
        assertNull(GuideCatalogue.previousOf(GuideCatalogue.entries.first().key))
        assertNull(GuideCatalogue.nextOf(GuideCatalogue.entries.last().key))
        assertNull(GuideCatalogue.previousOf("no-such-guide"))
        assertNull(GuideCatalogue.nextOf("no-such-guide"))
    }

    @Test
    fun a_guide_s_source_is_the_library_s_text_in_the_page_s_language() {
        val guide = GuideCatalogue.of("keyboard-dismissal")!!
        val folder = "https://github.com/develappsancho/pantrix-ui-cmp/blob/main/docs/guide/keyboard-dismissal"
        assertEquals("$folder/KEYBOARD_DISMISSAL_GUIDE.en.md", guide.source(Language.English))
        assertEquals("$folder/KEYBOARD_DISMISSAL_GUIDE.md", guide.source(Language.Turkish))
    }

    @Test
    fun the_catalogue_lists_each_guide_once_and_as_many_as_the_library_has() {
        assertEquals(LibraryFacts.GUIDES, GuideCatalogue.entries.map { it.key }.toSet().size)
    }

    @Test
    fun each_library_lists_its_own_guides_and_says_them_in_its_own_words() {
        val android = GuideCatalogue.of(Library.Android)
        assertEquals(LibraryFacts.ANDROID_GUIDES, android.map { it.key }.toSet().size)
        assertTrue(android.all { it.library == Library.Android && it.seenOn.isEmpty() })
        assertNull(GuideCatalogue.of("web-fonts", Library.Android))
        assertEquals("text-order", GuideCatalogue.nextOf("typography", Library.Android)?.key)
        assertEquals("typography", GuideCatalogue.previousOf("text-order", Library.Android)?.key)
        assertEquals("A small semantics tree", GuideCatalogue.of("semantics-tree", Library.Android)?.title?.english)
        // What it says of a guide names no platform but its own.
        val elsewhere = Regex("iPhone|iOS|browser|tarayıcı|every platform|her platform|common code|[Oo]rtak kod")
        android.forEach { guide ->
            Language.entries.forEach { language ->
                val said = "${guide.title.of(language)} ${guide.summary.of(language)}"
                assertFalse(elsewhere.containsMatchIn(said), said)
            }
        }
    }

    @Test
    fun a_guide_of_the_library_for_android_is_written_in_its_own_repository() {
        assertEquals(
            "https://github.com/develappsancho/pantrix-ui-android/blob/main/docs/guide/date-time/DATE_TIME_GUIDE.md",
            GuideCatalogue.of("date-time", Library.Android)?.source(Language.Turkish)
        )
    }

    @Test
    fun the_library_for_swiftui_says_its_guides_in_its_own_words_and_names_two_of_them_itself() {
        val ios = GuideCatalogue.of(Library.Ios)
        assertEquals(LibraryFacts.IOS_GUIDES, ios.map { it.key }.toSet().size)
        assertTrue(ios.all { it.library == Library.Ios && it.seenOn.isEmpty() && !it.withoutPantrix })
        val elsewhere =
            Regex("Android|browser|tarayıcı|every platform|her platform|common code|[Oo]rtak kod|detekt|Compose")
        ios.forEach { guide ->
            Language.entries.forEach { language ->
                val said = "${guide.title.of(language)} ${guide.summary.of(language)}"
                assertFalse(elsewhere.containsMatchIn(said), said)
            }
        }
        assertEquals(
            "https://github.com/develappsancho/pantrix-ui-ios/blob/main/docs/guides/lint.tr.md",
            GuideCatalogue.of("lint", Library.Ios)?.source(Language.Turkish)
        )
    }

    @Test
    fun a_guide_is_answered_by_the_one_of_the_same_subject_in_another_library() {
        assertEquals("lint", GuideCatalogue.answering("detekt", Library.Ios)?.key)
        assertEquals("detekt", GuideCatalogue.answering("lint", Library.Android)?.key)
        assertEquals("semantics-tree", GuideCatalogue.answering("accessibility-tree", Library.Multiplatform)?.key)
        assertEquals("sharing", GuideCatalogue.answering("sharing", Library.Ios)?.key)
        assertNull(GuideCatalogue.answering("material3", Library.Ios))
        assertNull(GuideCatalogue.answering("no-such-guide", Library.Ios))
    }
}
