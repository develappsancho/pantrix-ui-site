package com.pantrixui.site

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.testing.hasPantrixTag
import kotlin.test.Test
import kotlin.test.assertEquals

/** The start page of Pantrix UI iOS: its line, its form, its ways to its pages, the demo and its repository. */
class IosPageTest {
    @Test
    fun get_started_leads_to_its_own_installation() = siteAt(Route.Ios) {
        press(hasPantrixTag("Button", "iosGetStarted"))
        untilAt("/ios/docs/installation")
        until("the package's line") { has(hasText("pantrix-ui-ios\", from", substring = true)) }
        back()
        untilAt("/ios")
        press(hasPantrixTag("Card", "iosNext_guides"))
        untilAt("/ios/docs/guides")
    }

    @Test
    fun the_components_open_in_swift() = siteAt(Route.Ios) {
        until("the library of the page, whatever was chosen before") { library() == Library.Ios }
        press(hasPantrixTag("Button", "iosBrowse"))
        untilAt("/ios/components")
        back()
        untilAt("/ios")
        press(hasPantrixTag("Card", "iosNext_components"))
        untilAt("/ios/components")
    }

    @Test
    fun the_line_that_takes_the_package_is_copied() = siteAt(Route.Ios, SiteSize.Phone) {
        press(hasPantrixTag("IconButton", "iosCopyInstall"))
        until("the copy") { copied() != null }
        assertEquals(
            ".package(url: \"${LibraryFacts.IOS_REPOSITORY}\", from: \"${LibraryFacts.IOS_RELEASE}\")",
            copied()
        )
    }

    @Test
    fun the_demo_and_the_source_open_outside_the_site() = siteAt(Route.Ios, SiteSize.Tablet) {
        press(hasPantrixTag("Button", "iosDemo"))
        until("the demo") { services.opened.size == 1 }
        press(hasPantrixTag("Card", "iosNext_source"))
        until("the source") { services.opened.size == 2 }
        assertEquals(
            listOf(
                "${LibraryFacts.IOS_REPOSITORY}/tree/${LibraryFacts.IOS_RELEASE}/Demo",
                LibraryFacts.IOS_REPOSITORY
            ),
            services.opened
        )
        assertEquals("/ios", address())
    }

    @Test
    fun its_form_is_a_live_one() = siteAt(Route.Ios) {
        val named = hasPantrixTag("SwitchButton", "iosNamed")
        until("the name on the review") { on(named) }
        press(named)
        until("the name off it") { !on(named) }
    }

    /** The page is a start page: a library chosen on it opens that library's own, and coming back chooses SwiftUI. */
    @Test
    fun a_library_chosen_on_it_opens_that_library_s_start_page() = siteAt(Route.Ios, SiteSize.Phone) {
        chooseLibrary(Library.Android)
        untilAt("/android")
        back()
        untilAt("/ios")
        until("SwiftUI chosen again") { library() == Library.Ios }
        press(hasTestTag("Site_home"))
        untilAt("/ios")
    }

    @Test
    fun no_word_of_it_is_squeezed_at_any_width() {
        SiteSize.entries.forEach { size ->
            siteAt(Route.Ios, size) {
                until("its demo") { has(hasPantrixTag("Button", "iosDemo")) }
                assertEquals(emptyList(), squeezed(), "$size")
            }
        }
    }
}
