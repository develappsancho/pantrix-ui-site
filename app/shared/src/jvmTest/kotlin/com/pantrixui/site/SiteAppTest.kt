package com.pantrixui.site

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.testing.hasPantrixTag
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The site's frame as a visitor uses it, at a phone's size, a tablet's and a desktop's: the menu, the header's links
 * and its tools, the language, the theme and the search. Each page's own behaviour is in its own test, `…PageTest`.
 * Each test finds what it presses by the tag Pantrix UI gives a component, as the flows in `app/maestro` do on a
 * device; these run in every `jvmTest`.
 */
class SiteAppTest {
    @Test
    fun the_menu_leads_to_a_page_and_its_own_button_closes_it() = siteAt(Route.Home, SiteSize.Phone) {
        onPantrixNode("IconButton", "openMenu").performClick()
        untilShown("the menu's Installation", INSTALLATION_ITEM)
        press(INSTALLATION_ITEM)
        until("the Installation page, the menu closed behind it") { !has(MENU) }
        untilAt("/docs/installation")
        onPantrixNode("IconButton", "openMenu").performClick()
        untilShown("the menu's own button", hasPantrixTag("SheetClose", "menu"))
        press(hasPantrixTag("SheetClose", "menu"))
        until("the menu closed on the same page") { !has(MENU) }
        assertEquals("/docs/installation", address())
    }

    @Test
    fun the_brand_leads_home() = siteAt(Route.Components, SiteSize.Phone) {
        press(hasTestTag("Site_home"))
        untilAt("/")
    }

    @Test
    fun the_language_menu_turns_the_words_and_the_address_into_turkish_and_back() =
        siteAt(Route.Doc("installation"), SiteSize.Phone) {
            chooseLanguage("tr")
            untilAt("/tr/docs/installation")
            onPantrixNode("IconButton", "search").assertContentDescriptionEquals("Belgelerde ara")
            onPantrixNode("IconButton", "openMenu").assertContentDescriptionEquals("Menüyü aç")
            chooseLanguage("en")
            untilAt("/docs/installation")
            onPantrixNode("IconButton", "search").assertContentDescriptionEquals("Search the docs")
        }

    @Test
    fun the_theme_button_turns_the_dark_theme_on_and_off_and_names_the_next() = siteAt(Route.Home, SiteSize.Phone) {
        val theme = onPantrixNode("IconButton", "theme")
        val light = brightness()
        theme.assertContentDescriptionEquals("Switch to the dark theme")
        theme.performClick()
        until("the dark theme") { brightness() < light / 2 }
        theme.assertContentDescriptionEquals("Switch to the light theme")
        theme.performClick()
        until("the light theme again") { brightness() == light }
        theme.assertContentDescriptionEquals("Switch to the dark theme")
    }

    @Test
    fun the_search_finds_a_component_keeps_the_components_and_opens_its_page() = siteAt(Route.Home, SiteSize.Phone) {
        onPantrixNode("IconButton", "search").performClick()
        untilShown("the search", SEARCH_FIELD)
        type(SEARCH_FIELD, "date picker")
        until("the results") { has(result(0)) && has(result(3)) }
        press(hasTestTag("Site_searchFilter_component"))
        until("the three components alone") { has(result(2)) && !has(result(3)) }
        press(result(0))
        until("the search closed") { !has(SEARCH) }
        untilAt("/components/date-picker")
        // Cancel closes the search where it stands.
        onPantrixNode("IconButton", "search").performClick()
        untilShown("the search's Cancel", hasTestTag("Site_searchCancel"))
        press(hasTestTag("Site_searchCancel"))
        until("the search closed on the same page") { !has(SEARCH) }
        assertEquals("/components/date-picker", address())
    }

    @Test
    fun the_search_finds_the_pages_in_the_language_it_is_told() = siteAt(Route.Home, SiteSize.Phone) {
        onPantrixNode("IconButton", "search").performClick()
        untilShown("the search", SEARCH_FIELD)
        press(hasTestTag("Site_searchLanguage_tr"))
        type(SEARCH_FIELD, "kurulum")
        until("a Turkish page") { has(result(0)) }
        press(result(0))
        until("the search closed") { !has(SEARCH) }
        until("a Turkish address") { address().startsWith("/tr/") }
    }

    @Test
    fun a_tablet_s_header_opens_the_search_from_its_box() = siteAt(Route.Home, SiteSize.Tablet) {
        press(hasTestTag("Site_search"))
        untilShown("the search", SEARCH_FIELD)
        type(SEARCH_FIELD, "button")
        until("the results") { has(result(0)) }
    }

    @Test
    fun the_header_s_links_lead_to_their_parts_on_a_desktop() = siteAt(Route.Home, SiteSize.Desktop) {
        mapOf(
            "docs" to "/docs/introduction",
            "components" to "/components",
            "foundations" to "/foundations",
            "adaptive" to "/adaptive",
            "theme" to "/theme",
            "ai" to "/ai",
            "roadmap" to "/roadmap",
            "download" to "/download",
            "references" to "/references"
        ).forEach { (key, path) ->
            press(hasPantrixTag("Button", "nav_$key"))
            untilAt(path)
        }
        press(hasTestTag("Site_home"))
        untilAt("/")
        until("the home page") { has(hasPantrixTag("Button", "homeBrowse")) }
    }

    @Test
    fun the_switch_of_the_libraries_changes_a_component_s_code_and_its_address() =
        siteAt(Route.Component("button")) {
            until("Compose Multiplatform's import") { has(importOf("com.pantrixui.components")) }
            chooseLibrary(Library.Android)
            untilAt("/android/components/button")
            until("Jetpack Compose's import") { has(importOf("com.pantrixui.android.components")) }
            chooseLanguage("tr")
            untilAt("/tr/android/components/button")
            press(hasTestTag("Site_nav_component_icon-button"))
            untilAt("/tr/android/components/icon-button")
            chooseLibrary(Library.Multiplatform)
            untilAt("/tr/components/icon-button")
        }

    @Test
    fun the_switch_leads_from_the_landing_page_to_the_library_s_own_and_back() = siteAt(Route.Home, SiteSize.Phone) {
        chooseLibrary(Library.Android)
        untilAt("/android")
        chooseLibrary(Library.Multiplatform)
        untilAt("/")
    }

    @Test
    fun the_site_s_name_leads_to_the_start_page_of_the_library_chosen() = siteAt(Route.Component("button")) {
        chooseLibrary(Library.Android)
        untilAt("/android/components/button")
        press(hasTestTag("Site_home"))
        untilAt("/android")
        until("the page of Pantrix UI Android") { has(hasPantrixTag("Button", "androidBrowse")) }
        press(hasPantrixTag("Button", "androidBrowse"))
        untilAt("/android/components")
        chooseLibrary(Library.Multiplatform)
        untilAt("/components")
        press(hasTestTag("Site_home"))
        untilAt("/")
        until("the home page") { has(hasPantrixTag("Button", "homeBrowse")) }
        assertEquals(Library.Multiplatform, library())
    }

    @Test
    fun the_site_s_name_leads_there_from_a_page_that_is_one_for_both_libraries() =
        siteAt(Route.Roadmap, SiteSize.Phone, language = Language.Turkish) {
            chooseLibrary(Library.Android)
            until("Jetpack Compose chosen") { library() == Library.Android }
            assertEquals("/tr/roadmap", address())
            press(hasTestTag("Site_home"))
            untilAt("/tr/android")
            // Pressed again on the start page, the name leaves the reader there.
            press(hasTestTag("Site_home"))
            untilAt("/tr/android")
            assertEquals(Library.Android, library())
        }

    @Test
    fun the_site_opens_at_the_start_page_of_the_library_last_chosen() =
        siteAt(Route.Home, SiteSize.Phone, library = Library.Android) {
            untilAt("/android")
            until("the page of Pantrix UI Android") { has(hasPantrixTag("Button", "androidBrowse")) }
            chooseLibrary(Library.Multiplatform)
            untilAt("/")
        }

    @Test
    fun a_page_with_no_text_for_the_library_says_so_and_keeps_its_address() =
        siteAt(Route.Doc("detekt-settings"), SiteSize.Tablet) {
            val line = hasText("This page is Compose Multiplatform", substring = true)
            until("the page") { has(hasPantrixTag("Button", "copyPage")) }
            assertFalse(has(line))
            chooseLibrary(Library.Android)
            until("the line") { has(line) }
            assertEquals("/docs/detekt-settings", address())
        }

    @Test
    fun the_library_for_swiftui_shows_a_component_in_swift_at_an_address_of_its_own() =
        siteAt(Route.Component("button"), language = Language.Turkish) {
            chooseLibrary(Library.Ios)
            untilAt("/tr/ios/components/button")
            until("Swift's import") { has(hasText("import PantrixComponents", substring = true)) }
            chooseLibrary(Library.Android)
            untilAt("/tr/android/components/button")
            until("Jetpack Compose's import") { has(importOf("com.pantrixui.android.components")) }
        }

    /** The mark says at a glance whose pages these are; an example is in the Pantrix preset for each. */
    @Test
    fun the_site_wears_the_colour_of_the_library_chosen_and_an_example_does_not() = siteAt(Route.Component("button")) {
        val marks = mapOf(
            Library.Multiplatform to Color(0xFF2264FF),
            Library.Android to Color(0xFF0F7B7D),
            Library.Ios to Color(0xFF6D4AFF)
        )
        marks.forEach { (library, mark) ->
            if (library != Library.Multiplatform) chooseLibrary(library)
            until("the mark of $library") { colourOf(hasTestTag("Site_home"), inside = 4) == mark }
            until("its example") { has(hasText("Solid")) }
            assertEquals(marks[Library.Multiplatform], colourOf(hasText("Solid"), inside = 0), "$library")
        }
    }

    /** The colour of the first node [matcher] finds, [inside] its start edge, halfway down. */
    private fun SiteScreen.colourOf(
        matcher: SemanticsMatcher,
        inside: Int
    ): Color {
        val image = onAllNodes(matcher, useUnmergedTree = true).onFirst().captureToImage().toPixelMap()
        return image[inside, image.height / 2]
    }

    /** Every page of the header keeps the choice of SwiftUI, and none of them says it is another library's. */
    @Test
    fun the_header_s_pages_speak_swift_once_it_is_chosen() = siteAt(Route.Components) {
        chooseLibrary(Library.Ios)
        untilAt("/ios/components")
        listOf(
            Triple("docs", "/ios/docs/introduction", "import PantrixComponents"),
            Triple("foundations", "/foundations", "Dynamic Type"),
            Triple("ai", "/ai", "pantrix-ui-ios · get_component"),
            Triple("roadmap", "/roadmap", "SwiftUI")
        ).forEach { (key, path, said) ->
            press(hasPantrixTag("Button", "nav_$key"))
            untilAt(path)
            until("$said on $path") { has(hasText(said, substring = true)) }
            assertEquals(Library.Ios, library(), path)
        }
        press(hasTestTag("Site_home"))
        untilAt("/ios")
    }

    @Test
    fun a_desktop_too_narrow_for_the_search_s_box_keeps_the_links_and_shows_its_icon() {
        val box = hasTestTag("Site_search")
        val icon = hasPantrixTag("IconButton", "search")
        siteAt(Route.Home) { assertTrue(placed(box) && !placed(icon) && placed(LINK), "the box beside the links") }
        siteAt(Route.Home, SiteSize.Laptop) {
            assertTrue(!placed(box) && placed(icon) && placed(LINK), "the icon beside the links")
        }
        siteAt(Route.Home, SiteSize.NarrowDesktop) {
            assertTrue(placed(box) && !placed(LINK), "the box beside the menu's button")
        }
    }

    @Test
    fun the_header_s_parts_stand_apart_and_inside_the_window_at_every_width() {
        SiteSize.entries.forEach { size ->
            siteAt(Route.Home, size, language = Language.Turkish) {
                val parts = HEADER.filter(::placed).map(::place).sortedBy { it.left }
                assertTrue(parts.size >= HEADER_LEAST, "${parts.size} parts at $size")
                assertTrue(parts.first().left >= 0 && parts.last().right <= size.width, "$size: $parts")
                parts.zipWithNext().forEach { (one, next) ->
                    assertTrue(one.right <= next.left + 1, "$one runs into $next at $size")
                }
            }
        }
    }

    /** What a component's page says it is imported by, from [packageName]. */
    private fun importOf(packageName: String) = hasText("import $packageName.", substring = true)

    /** Chooses the language [code] in the header's menu, and waits until the header's button names it. */
    private fun SiteScreen.chooseLanguage(code: String) {
        press(hasPantrixTag("Button", "language"))
        val item = hasPantrixTag("MenuItem", "language_$code", scope = "Menu_language")
        untilShown("the language menu", item)
        press(item)
        val chosen = hasPantrixTag("Button", "language") and
            hasContentDescription(": ${code.uppercase()}, ", substring = true)
        until("the header in $code") { has(chosen) && !has(item) }
    }

    private companion object {
        val MENU = hasPantrixTag("Sheet", "menu")
        val INSTALLATION_ITEM = hasTestTag("Site_nav_installation")
        val SEARCH = hasPantrixTag("Modal", "search")

        /** The header's parts, whichever of them a width has room for. */
        val HEADER = listOf(
            hasPantrixTag("IconButton", "openMenu"),
            hasTestTag("Site_home"),
            hasPantrixTag("Button", "library"),
            hasPantrixTag("Button", "nav_docs"),
            hasPantrixTag("Button", "nav_references"),
            hasTestTag("Site_search"),
            hasPantrixTag("IconButton", "search"),
            hasPantrixTag("Button", "language"),
            hasPantrixTag("IconButton", "repository"),
            hasPantrixTag("IconButton", "theme")
        )

        /** How many every width has: the mark, the switch, the search, the language, the theme, and a way on. */
        const val HEADER_LEAST = 6

        /** One of the header's links. */
        val LINK = hasPantrixTag("Button", "nav_components")
        val SEARCH_FIELD = hasPantrixTag("TextField", "search")

        /** The search's result at [index], in the order it lists them. */
        fun result(index: Int) = hasPantrixTag("ListItem", "searchresult_$index")
    }
}
