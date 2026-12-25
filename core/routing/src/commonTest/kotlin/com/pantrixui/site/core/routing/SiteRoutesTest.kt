package com.pantrixui.site.core.routing

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SiteRoutesTest {
    private val routes = listOf(
        Route.Home,
        Route.Android,
        Route.Ios,
        Route.Doc("installation"),
        Route.Guides,
        Route.Guide("keyboard-dismissal"),
        Route.Components,
        Route.Component("text-area"),
        Route.Foundations,
        Route.Adaptive,
        Route.Theme,
        Route.Ai,
        Route.Ask,
        Route.Roadmap,
        Route.Download,
        Route.Changelog,
        Route.References
    )

    @Test
    fun every_route_is_the_route_of_its_own_path() {
        routes.forEach { assertEquals(it, SiteRoutes.routeOf(SiteRoutes.pathOf(it))) }
    }

    @Test
    fun every_address_is_the_location_it_was_made_from_in_both_languages_and_libraries() {
        Language.entries.forEach { language ->
            Library.entries.forEach { library ->
                routes.forEach { route ->
                    val named = when {
                        route == Route.Android -> Library.Android
                        route == Route.Ios -> Library.Ios
                        SiteRoutes.hasPageOf(route, library) -> library
                        SiteRoutes.hasLibraries(route) -> Library.Multiplatform
                        else -> null
                    }
                    assertEquals(
                        SiteLocation(language, route, named),
                        SiteRoutes.locationOf(SiteRoutes.addressOf(route, language, library))
                    )
                }
            }
        }
    }

    @Test
    fun each_library_has_a_start_page_of_its_own() {
        assertEquals(Route.Home, Library.Multiplatform.startPage)
        assertEquals(Route.Android, Library.Android.startPage)
        assertEquals(Route.Ios, Library.Ios.startPage)
        // The page of Pantrix UI Android, opened by its address, chooses the library it is the start of.
        val address = SiteRoutes.addressOf(Library.Android.startPage, Language.Turkish, Library.Android)
        assertEquals(SiteLocation(Language.Turkish, Route.Android, Library.Android), SiteRoutes.locationOf(address))
    }

    @Test
    fun the_library_for_swiftui_has_a_page_of_its_own_but_where_a_page_is_one_for_all() {
        fun ios(
            route: Route,
            language: Language = Language.English
        ) = SiteRoutes.addressOf(route, language, Library.Ios)
        assertEquals("/tr/ios/components/button", ios(Route.Component("button"), Language.Turkish))
        assertEquals("/ios/changelog", ios(Route.Changelog))
        assertEquals("/ios/docs/installation", ios(Route.Doc("installation")))
        assertEquals("/tr/ios/docs/guides/lint", ios(Route.Guide("lint"), Language.Turkish))
        assertEquals("/docs/guides/material3", ios(Route.Guide("material3")), "a guide it has none of")
        assertEquals("/foundations", ios(Route.Foundations))
        assertEquals(
            SiteLocation(Language.Turkish, Route.Component("button"), Library.Ios),
            SiteRoutes.locationOf("/tr/ios/components/button")
        )
        assertEquals(SiteLocation(Language.Turkish, Route.Ios, Library.Ios), SiteRoutes.locationOf("/tr/ios"))
        val none = SiteRoutes.locationOf("/ios/docs/guides/material3")
        assertEquals(Route.NotFound("/ios/docs/guides/material3"), none.route, "a guide it has none of")
        assertEquals(Library.Ios, Library.Ios.shownAt(Route.Doc("installation")))
        assertEquals(Library.Multiplatform, Library.Ios.shownAt(Route.Foundations))
        assertEquals(Library.Ios, Library.Ios.shownAt(Route.Component("button")))
        assertEquals(Library.Ios, Library.Ios.shownAt(Route.Roadmap))
        assertEquals(Library.Android, Library.Android.shownAt(Route.Foundations))
    }

    @Test
    fun a_guide_opens_as_the_one_a_library_answers_it_with() {
        assertEquals(Route.Guide("lint"), Route.Guide("detekt").answeredIn(Library.Ios))
        assertEquals(Route.Guide("detekt"), Route.Guide("lint").answeredIn(Library.Multiplatform))
        assertEquals(Route.Guide("web-fonts"), Route.Guide("web-fonts").answeredIn(Library.Ios), "none of its own")
        assertEquals(Route.Doc("forms"), Route.Doc("forms").answeredIn(Library.Ios))
    }

    @Test
    fun only_a_page_of_each_library_names_the_library_in_its_address() {
        fun android(
            route: Route,
            language: Language = Language.English
        ) = SiteRoutes.addressOf(route, language, Library.Android)
        assertEquals("/android/components/button", android(Route.Component("button")))
        assertEquals("/tr/android/components", android(Route.Components, Language.Turkish))
        assertEquals("/tr/android", android(Route.Android, Language.Turkish))
        assertEquals("/android/docs/guides", android(Route.Guides))
        assertEquals("/tr/android/docs/guides/sharing", android(Route.Guide("sharing"), Language.Turkish))
        assertEquals("/android/changelog", android(Route.Changelog))
        // Pantrix UI Android has no guide about a browser's fonts: the page is one page, whatever the choice.
        assertEquals("/docs/guides/web-fonts", android(Route.Guide("web-fonts")))
        assertEquals("/tr/android/docs/installation", android(Route.Doc("installation"), Language.Turkish))
        // detekt's settings are files of the one library's repository.
        assertEquals("/docs/detekt-settings", android(Route.Doc("detekt-settings")))
        assertEquals("/", android(Route.Home))
        assertEquals("/components/button", SiteRoutes.addressOf(Route.Component("button"), Language.English))
    }

    @Test
    fun a_page_that_is_of_no_library_has_no_address_under_one() {
        listOf(
            "/android/docs/detekt-settings",
            "/android/docs/guides/web-fonts",
            "/android/roadmap",
            "/android/android",
            "/android/components/a/b"
        ).forEach {
            assertEquals(SiteLocation(Language.English, Route.NotFound(it)), SiteRoutes.locationOf(it))
        }
    }

    @Test
    fun english_has_no_prefix_and_turkish_has_its_code() {
        assertEquals("/docs/installation", SiteRoutes.addressOf(Route.Doc("installation"), Language.English))
        assertEquals("/tr/docs/installation", SiteRoutes.addressOf(Route.Doc("installation"), Language.Turkish))
        assertEquals("/", SiteRoutes.addressOf(Route.Home, Language.English))
        assertEquals("/tr", SiteRoutes.addressOf(Route.Home, Language.Turkish))
    }

    @Test
    fun a_query_a_fragment_and_a_closing_slash_do_not_change_the_page() {
        assertEquals(Route.Doc("installation"), SiteRoutes.routeOf("/docs/installation/"))
        assertEquals(Route.Doc("installation"), SiteRoutes.routeOf("/docs/installation?ref=home"))
        assertEquals(Route.Component("text-area"), SiteRoutes.routeOf("/components/text-area#api"))
        assertEquals(SiteLocation(Language.Turkish, Route.Home), SiteRoutes.locationOf("/tr/"))
    }

    @Test
    fun an_address_the_site_has_no_page_for_is_not_found_with_what_was_asked() {
        assertEquals(Route.NotFound("/components/date-pickr/x"), SiteRoutes.routeOf("/components/date-pickr/x"))
        assertEquals(Route.NotFound("/pricing"), SiteRoutes.routeOf("/pricing"))
        assertEquals(Route.NotFound("/docs/Installation"), SiteRoutes.routeOf("/docs/Installation"))
        assertEquals(
            SiteLocation(Language.Turkish, Route.NotFound("/pricing")),
            SiteRoutes.locationOf("/tr/pricing")
        )
    }

    @Test
    fun a_link_names_a_library_only_where_it_leads_to_the_other_s_page() {
        assertEquals(Library.Android, SiteRoutes.libraryNamedBy("/android/docs/installation#requirements"))
        assertEquals(Library.Android, SiteRoutes.libraryNamedBy("/android"))
        listOf("/docs/installation", "/components/button", "/theme").forEach {
            assertNull(SiteRoutes.libraryNamedBy(it), "$it opens in the reader's library")
        }
    }
}
