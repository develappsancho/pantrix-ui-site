package com.pantrixui.site

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SiteViewModelTest {
    @Test
    fun the_theme_follows_the_system_until_the_reader_switches_it() {
        val model = SiteViewModel(Language.English)
        assertEquals(null, model.state.value.dark)
        model.onAction(SiteAction.ToggleTheme(systemDark = true))
        assertEquals(false, model.state.value.dark)
        // Once chosen, the system's theme no longer decides.
        model.onAction(SiteAction.ToggleTheme(systemDark = false))
        assertEquals(true, model.state.value.dark)
    }

    @Test
    fun the_language_and_the_menu_are_the_readers_choice() {
        val model = SiteViewModel(Language.Turkish)
        assertEquals(Language.Turkish, model.state.value.language)
        model.onAction(SiteAction.ChooseLanguage(Language.English))
        assertEquals(Language.English, model.state.value.language)
        model.onAction(SiteAction.OpenMenu)
        assertTrue(model.state.value.menuOpen)
        model.onAction(SiteAction.CloseMenu)
        assertFalse(model.state.value.menuOpen)
    }

    @Test
    fun the_library_is_the_address_s_or_the_one_last_chosen_and_only_a_choice_is_kept() {
        val memory = FakeLibraryMemory()
        assertEquals(Library.Multiplatform, SiteViewModel(Language.English, null, memory).state.value.library)
        val model = SiteViewModel(Language.English, Library.Multiplatform, memory)
        // A page of the library comes on show: the site shows it, and the reader has chosen nothing.
        model.onAction(SiteAction.ShowLibrary(Library.Android))
        assertEquals(Library.Android, model.state.value.library)
        assertEquals(null, memory.read())
        model.onAction(SiteAction.ChooseLibrary(Library.Android))
        assertEquals(Library.Android, memory.read())
        assertEquals(Library.Android, SiteViewModel(Language.English, null, memory).state.value.library)
        // An address that names a library opens in it, whatever was chosen before.
        assertEquals(
            Library.Multiplatform,
            SiteViewModel(Language.English, Library.Multiplatform, memory).state.value.library
        )
    }

    @Test
    fun a_site_that_keeps_no_choice_opens_in_compose_multiplatform_again() {
        // As in a browser: the choice lasts as long as the page, and the site's address opens the same page next time.
        val model = SiteViewModel(Language.English)
        model.onAction(SiteAction.ChooseLibrary(Library.Ios))
        assertEquals(Library.Ios, model.state.value.library)
        assertEquals(Library.Multiplatform, SiteViewModel(Language.English).state.value.library)
    }

    @Test
    fun a_kept_text_the_site_does_not_know_is_no_choice() {
        var kept: String? = "swiftui"
        val memory = TextLibraryMemory(read = { kept }, write = { kept = it })
        assertEquals(null, memory.read())
        memory.write(Library.Android)
        assertEquals("android", kept)
        assertEquals(Library.Android, memory.read())
    }

    private class FakeLibraryMemory : LibraryMemory {
        private var library: Library? = null

        override fun read(): Library? = library

        override fun write(library: Library) {
            this.library = library
        }
    }
}
