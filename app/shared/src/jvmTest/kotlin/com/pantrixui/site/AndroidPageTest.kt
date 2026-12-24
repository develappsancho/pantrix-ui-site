package com.pantrixui.site

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.testing.hasPantrixTag
import kotlin.test.Test
import kotlin.test.assertEquals

/** The start page of Pantrix UI Android: its ways in, its line in Gradle, its form, its demo and its source. */
class AndroidPageTest {
    @Test
    fun its_ways_in_lead_to_their_pages_in_the_library_s_own_code() = siteAt(Route.Android) {
        until("the library of the page, whatever was chosen before") { library() == Library.Android }
        mapOf(
            hasPantrixTag("Button", "androidGetStarted") to "/android/docs/installation",
            hasPantrixTag("Button", "androidBrowse") to "/android/components",
            hasPantrixTag("Card", "androidNext_installation") to "/android/docs/installation",
            hasPantrixTag("Card", "androidNext_components") to "/android/components",
            hasPantrixTag("Card", "androidNext_material3") to "/android/docs/guides/material3"
        ).forEach { (way, path) ->
            press(way)
            untilAt(path)
            back()
            untilAt("/android")
        }
    }

    @Test
    fun the_line_that_installs_it_is_copied() = siteAt(Route.Android, SiteSize.Phone) {
        press(hasPantrixTag("IconButton", "androidCopyInstall"))
        until("the copy") { copied() != null }
        assertEquals(
            "implementation(\"com.pantrixui.android:components:${LibraryFacts.ANDROID_RELEASE}\")",
            copied()
        )
    }

    @Test
    fun the_demo_and_the_source_open_outside_the_site() = siteAt(Route.Android, SiteSize.Tablet) {
        press(hasPantrixTag("Button", "androidDemo"))
        until("the demo") { services.opened.size == 1 }
        press(hasPantrixTag("Card", "androidNext_source"))
        until("the source") { services.opened.size == 2 }
        assertEquals(listOf(LibraryFacts.ANDROID_APK, LibraryFacts.ANDROID_REPOSITORY), services.opened)
        assertEquals("/android", address())
    }

    @Test
    fun its_form_is_a_live_one() = siteAt(Route.Android) {
        val named = hasPantrixTag("SwitchButton", "androidNamed")
        until("the name on the review") { on(named) }
        press(named)
        until("the name off it") { !on(named) }
    }

    @Test
    fun the_installation_opens_at_the_library_s_own_lines() = siteAt(Route.Android) {
        press(hasPantrixTag("Button", "androidGetStarted"))
        untilAt("/android/docs/installation")
        until("Jetpack Compose's dependency") {
            has(hasText("com.pantrixui.android:components", substring = true))
        }
    }

    @Test
    fun no_word_of_it_is_squeezed_at_any_width() {
        SiteSize.entries.forEach { size ->
            siteAt(Route.Android, size) {
                until("its demo") { has(hasPantrixTag("Button", "androidDemo")) }
                assertEquals(emptyList(), squeezed(), "$size")
            }
        }
    }

    @Test
    fun its_mark_leads_home_where_the_library_stays_chosen() = siteAt(Route.Android, SiteSize.Phone) {
        press(hasTestTag("Site_home"))
        untilAt("/")
        assertEquals(Library.Android, library())
    }
}
