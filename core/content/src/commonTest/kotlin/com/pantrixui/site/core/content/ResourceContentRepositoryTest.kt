package com.pantrixui.site.core.content

import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ResourceContentRepositoryTest {
    private val repository = ResourceContentRepository()

    @Test
    fun a_page_is_read_from_what_the_content_tool_wrote_in_each_language() = runTest {
        val english = repository.page(Language.English, Route.Doc("installation"))
        val turkish = repository.page(Language.Turkish, Route.Doc("installation"))
        assertEquals("Installation", english?.title)
        assertEquals("Kurulum", turkish?.title)
        assertTrue(english?.blocks.orEmpty().any { it is Block.Steps })
    }

    @Test
    fun a_page_the_site_does_not_have_is_null() = runTest {
        assertNull(repository.page(Language.English, Route.Doc("no-such-page")))
    }

    @Test
    fun a_page_read_once_is_kept() = runTest {
        val first = repository.page(Language.English, Route.Doc("installation"))
        assertSame(first, repository.page(Language.English, Route.Doc("installation")))
    }

    @Test
    fun the_changelog_and_the_guides_minutes_are_read_as_the_content_tool_wrote_them() = runTest {
        val english = repository.changelog(Language.English)
        val turkish = repository.changelog(Language.Turkish)
        // The version of the library the site is built on, without -SNAPSHOT: it rises with the catalogue's.
        assertEquals("1.0.0", english.upcoming)
        assertEquals(english.releases.size, turkish.releases.size)
        assertTrue(english.releases.first().sections.isNotEmpty())
        assertTrue("keyboard-dismissal" in repository.guideMinutes())
    }

    @Test
    fun each_library_has_its_own_guides_changelog_and_search() = runTest {
        val route = Route.Guide("sharing")
        val android = repository.page(Language.English, route, Library.Android)
        assertEquals("/android/docs/guides/sharing", android?.path)
        assertNotEquals(repository.page(Language.English, route)?.description, android?.description)
        // A page of no library is the same one for both.
        val settings = Route.Doc("detekt-settings")
        assertSame(
            repository.page(Language.English, settings),
            repository.page(Language.English, settings, Library.Android)
        )
        val installation = repository.page(Language.Turkish, Route.Doc("installation"), Library.Android)
        assertTrue("com.pantrixui.android:components" in installation?.markdown.orEmpty())
        assertEquals("1.0.0", repository.changelog(Language.Turkish, Library.Android).releases.last().version)
        assertFalse("web-fonts" in repository.guideMinutes(Library.Android))
        val found = repository.searchIndex(Language.English, Library.Android).entries
        assertTrue(found.none { it.path == "/docs/guides/web-fonts" || it.path.startsWith("/android") })
        assertTrue(found.any { it.path == "/docs/guides/sharing" })
        assertTrue(found.any { it.sub.endsWith("com.pantrixui.android.foundation.theme") })
    }

    @Test
    fun the_library_for_swiftui_has_every_component_its_documentation_and_its_guides_in_swift() = runTest {
        val every = repository.componentIndex(Language.Turkish)
        val own = repository.componentIndex(Language.Turkish, Library.Ios)
        assertEquals(every.components.map { it.key }, own.components.map { it.key }, "the same, in the same order")
        val button = repository.component(Language.Turkish, "button", Library.Ios)
        assertEquals("import PantrixComponents", button?.importLine)
        assertTrue(button?.examples.orEmpty().all { it.code.language == "swift" })
        val installation = repository.page(Language.Turkish, Route.Doc("installation"), Library.Ios)
        assertEquals("/ios/docs/installation", installation?.path)
        assertTrue("https://github.com/develappsancho/pantrix-ui-ios" in installation?.markdown.orEmpty())
        val minutes = repository.guideMinutes(Library.Ios)
        assertTrue("lint" in minutes && "detekt" !in minutes, "${minutes.keys}")
        assertEquals("/ios/docs/guides/lint", repository.page(Language.English, Route.Guide("lint"), Library.Ios)?.path)
        assertEquals("1.0.0", repository.changelog(Language.Turkish, Library.Ios).releases.last().version)
        val found = repository.searchIndex(Language.English, Library.Ios).entries
        assertTrue(found.any { it.sub == "View · PantrixComponents" && it.path == "/components/button" })
        assertTrue(found.any { it.path == "/docs/guides/accessibility-tree" })
        assertTrue(found.none { it.path == "/docs/guides/semantics-tree" })
    }
}
