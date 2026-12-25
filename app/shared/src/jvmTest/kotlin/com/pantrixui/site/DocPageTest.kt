package com.pantrixui.site

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.text.font.FontFamily
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteType
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.testing.hasPantrixTag
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A page of the docs, Installation's, and a guide, Testing's: their code in tabs, their contents, their copy for an
 * assistant, the cards that lead on, the breadcrumb, and a guide's live sketch.
 */
class DocPageTest {
    @Test
    fun its_code_tabs_show_each_way_of_getting_the_library() = siteAt(Route.Doc("installation")) {
        press(hasPantrixTag("Button", "codetab1"))
        until("the local Maven repository") { has(hasText("mavenLocal()", substring = true)) }
        press(hasPantrixTag("Button", "codetab0"))
        until("GitHub Packages again") { !has(hasText("mavenLocal()", substring = true)) }
    }

    @Test
    fun its_contents_bring_a_section_into_view() = siteAt(Route.Doc("installation")) {
        press(hasTestTag("Site_toc_preset"))
        untilShown("the section in view", hasText("4. Your brand") and !hasAnyAncestor(hasTestTag("Site_toc_preset")))
    }

    @Test
    fun an_optional_step_s_word_stands_on_one_line_after_its_title_on_a_phone() =
        siteAt(Route.Doc("ai-assistants"), SiteSize.Phone, Language.Turkish) {
            // Beside a title that wraps, the word was once given no room and stood one letter to a line.
            val title = hasText("Ya da sunucuyu kendi makinende çalıştır")
            val word = hasText("isteğe bağlı")
            scrollTo(title)
            untilShown("the step's title", title)
            val type = SiteType.of(SiteLayout.Phone, FontFamily.Default, FontFamily.Monospace)
            val line = with(density) { type.button.lineHeight.toPx() }
            assertEquals(2, count(word), "the page's two steps that may be left out")
            onAllNodes(word, useUnmergedTree = true).fetchSemanticsNodes().forEach {
                assertTrue(it.size.height < 2 * line && it.size.width > it.size.height, "the word is ${it.size}")
            }
            val words = onAllNodes(word, useUnmergedTree = true).fetchSemanticsNodes().map { it.positionInRoot }
            val after = words.single { it.y >= place(title).top }
            assertTrue(after.y < place(title).bottom + line, "the word stands under the title's last line, at $after")
            assertTrue(place(title).right <= window().right, "the title runs past the window")
        }

    @Test
    fun its_title_its_sections_and_its_steps_are_headings_for_a_screen_reader() =
        siteAt(Route.Doc("installation")) {
            val titles = listOf("Installation", "What it needs", "Add the repository", "Give it your brand")
            until("the page's headings") { headings().containsAll(titles) }
        }

    @Test
    fun the_page_is_copied_for_an_assistant() = siteAt(Route.Doc("installation")) {
        press(hasPantrixTag("Button", "copyPage"))
        until("the copy") { copied() != null }
        assertTrue("com.pantrixui:components" in copied().orEmpty(), copied())
    }

    @Test
    fun its_cards_and_its_breadcrumb_lead_on() = siteAt(Route.Doc("installation")) {
        press(hasPantrixTag("Card", "next0"))
        until("another page") { address() != "/docs/installation" }
        back()
        untilAt("/docs/installation")
        press(hasPantrixTag("Item", "0", scope = "Breadcrumb_page"))
        until("the section's first page") { address() != "/docs/installation" }
    }

    @Test
    fun it_leads_an_android_reader_to_the_other_library_s_page() = siteAt(Route.Doc("installation")) {
        until("the page") { has(hasText("GitHubPackagesUsername", substring = true)) }
        val said = hasText("An app for one platform alone", substring = true)
        val callout = onAllNodes(said, useUnmergedTree = true).onFirst()
        callout.performFirstLinkClick()
        untilAt("/android/docs/installation")
        until("its own lines") { has(hasText("com.pantrixui.android:components", substring = true)) }
        assertEquals(Library.Android, library(), "the link chose the library it leads to")
        chooseLibrary(Library.Multiplatform)
        untilAt("/docs/installation")
    }

    @Test
    fun a_guide_leads_to_the_next_and_the_one_before() = siteAt(Route.Guide("testing")) {
        press(hasPantrixTag("Card", "next"))
        until("the next guide") { address().startsWith("/docs/guides/") && address() != "/docs/guides/testing" }
        back()
        untilAt("/docs/guides/testing")
        press(hasPantrixTag("Card", "previous"))
        until("the guide before") { address().startsWith("/docs/guides/") && address() != "/docs/guides/testing" }
        back()
        untilAt("/docs/guides/testing")
        press(hasPantrixTag("Item", "1", scope = "Breadcrumb_page"))
        untilAt("/docs/guides")
    }

    @Test
    fun a_guide_s_sketch_runs_live() = siteAt(Route.Guide("testing")) {
        val tags = hasTestTag("Site_sketch_tags")
        scrollTo(tags)
        val shown = on(tags)
        press(tags)
        until("the tags turned") { on(tags) != shown }
        val turkish = hasPantrixTag("Segment", "1", scope = "SegmentButton_sketch_language")
        press(turkish)
        until("the sketch in its other language") { chosen(turkish) }
    }

    @Test
    fun a_guide_follows_the_library_and_one_it_has_none_of_says_whose_it_is() = siteAt(Route.Guide("previews")) {
        until("the platforms of the preview") { has(hasTestTag(PREVIEW_PLATFORM)) }
        chooseLibrary(Library.Android)
        untilAt("/android/docs/guides/previews")
        until("the sketch of an Android app") {
            has(hasTestTag("Site_sketch_preview_clock")) && !has(hasTestTag(PREVIEW_PLATFORM))
        }
        assertTrue(words().any { it == "Every Jetpack Compose app" }, "${words()}")
        press(hasPantrixTag("Link", "editPage"))
        until("its source") { services.opened.isNotEmpty() }
        assertTrue("/pantrix-ui-android/blob/main/docs/guide/previews/" in services.opened.single())
    }

    @Test
    fun the_field_of_an_android_app_s_sketch_takes_digits_alone_until_its_check_is_off() =
        siteAt(Route.Guide("number-keyboard"), library = Library.Android) {
            val quantity = hasPantrixTag("TextField", "sketch_quantity")
            val check = hasTestTag("Site_sketch_digitsOnly")
            type(quantity, "-")
            type(quantity, "5")
            until("the digit alone") { said(quantity) == "125" }
            press(check)
            until("the check off") { !on(check) }
            type(quantity, "-")
            until("the sign too") { said(quantity) == "125-" }
        }

    /** A guide that a library calls otherwise is the one it answers with, whichever way the reader goes. */
    @Test
    fun a_guide_that_swiftui_s_library_calls_otherwise_opens_as_its_own() = siteAt(Route.Guide("detekt")) {
        until("the rules of detekt") { has(hasTestTag("Site_sketch_detekt")) }
        chooseLibrary(Library.Ios)
        untilAt("/ios/docs/guides/lint")
        until("the rules of pantrix-lint") { has(hasTestTag("Site_sketch_lint")) }
        press(hasPantrixTag("Link", "editPage"))
        until("its source") { services.opened.isNotEmpty() }
        assertEquals(
            "https://github.com/develappsancho/pantrix-ui-ios/blob/main/docs/guides/lint.md",
            services.opened.single()
        )
        chooseLibrary(Library.Android)
        untilAt("/android/docs/guides/detekt")
    }

    @Test
    fun a_guide_of_material_says_so_to_a_reader_of_swiftui() =
        siteAt(Route.Guide("material3"), library = Library.Ios) {
            until("whose guide it is") { words().any { "an app in SwiftUI does not meet it" in it } }
            assertEquals("/docs/guides/material3", address())
        }

    @Test
    fun the_sketches_of_an_iphone_app_run_live() {
        siteAt(Route.Guide("scroll-padding"), library = Library.Ios) {
            val inset = hasTestTag("Site_sketch_safeAreaInset")
            press(inset)
            until("the bar in the safe area") { on(inset) }
            press(hasPantrixTag("Button", "sketch_toEnd"))
            until("the last order") { has(hasText("Order 20 / 20")) }
        }
        siteAt(Route.Guide("clipboard"), library = Library.Ios) {
            press(hasPantrixTag("Button", "sketch_copy"))
            until("the button says so") { has(hasText("Copied")) }
        }
        siteAt(Route.Guide("sharing"), library = Library.Ios) {
            press(hasPantrixTag("Button", "sketch_share"))
            press(hasText("Cancel"))
            until("how it ended") { words().any { it == "The app is told: .cancelled" } }
            assertFalse(has(hasTestTag("SegmentButton_sketch_platform")), "one platform, and nothing to choose")
        }
        siteAt(Route.Guide("accessibility-tree"), library = Library.Ios) {
            until("the row in pieces") { words().any { it == "1. “Order 1042”" } }
            press(hasTestTag("Site_sketch_listItem"))
            until("the row as one") { words().any { it.startsWith("1. “Order 1042, 2 items, On its way") } }
        }
    }

    @Test
    fun a_guide_of_the_web_says_so_to_an_android_reader() =
        siteAt(Route.Guide("web-fonts"), library = Library.Android) {
            until("whose guide it is") { words().any { "Compose Multiplatform’s" in it } }
            assertEquals("/docs/guides/web-fonts", address())
        }

    private companion object {
        /** The control that chooses the platform a preview is drawn on. */
        const val PREVIEW_PLATFORM = "SegmentButton_sketch_preview_platform"
    }
}
