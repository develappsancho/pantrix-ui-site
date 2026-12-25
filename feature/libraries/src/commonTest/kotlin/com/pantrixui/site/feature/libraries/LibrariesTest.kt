package com.pantrixui.site.feature.libraries

import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LibrariesTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun the_line_is_copied_and_the_button_says_so_for_a_while() = runTest(dispatcher) {
        val model = LibraryViewModel(AndroidSay.Page.hero.install)
        model.onAction(LibraryAction.CopyInstall)
        assertEquals(LibraryEffect.Copy(AndroidSay.Page.hero.install), model.effects.first())
        model.onAction(LibraryAction.Copied(done = false))
        assertFalse(model.state.value.copied)
        model.onAction(LibraryAction.Copied(done = true))
        assertTrue(model.state.value.copied)
        advanceTimeBy(3_000)
        runCurrent()
        assertFalse(model.state.value.copied)
    }

    @Test
    fun a_page_of_the_site_opens_in_it_and_an_address_outside() = runTest(dispatcher) {
        val model = LibraryViewModel(AndroidSay.Page.hero.install)
        model.onAction(LibraryAction.OpenLink("/android/components"))
        assertEquals(LibraryEffect.Navigate("/android/components"), model.effects.first())
        model.onAction(LibraryAction.OpenLink(LibraryFacts.ANDROID_APK))
        assertEquals(LibraryEffect.OpenUrl(LibraryFacts.ANDROID_APK), model.effects.first())
    }

    @Test
    fun the_same_screen_differs_in_its_import_and_its_resource_alone() {
        val before = LibrarySay.Before.lines()
        val after = AndroidSay.Page.moving.after.lines()
        assertEquals(before.size, after.size)
        val changed = before.zip(after).filter { (old, new) -> old != new }
        assertEquals(
            listOf(
                "import com.pantrixui.foundation.theme.PantrixTheme" to
                    "import com.pantrixui.android.foundation.theme.PantrixTheme",
                "        text = stringResource(Res.string.save)," to "        text = stringResource(R.string.save),"
            ),
            changed
        )
    }

    @Test
    fun the_demo_says_its_size_as_each_language_writes_it() {
        assertEquals(
            Words("Version 1.0.0 · 7.1\u00A0MB", "Sürüm 1.0.0 · 7,1\u00A0MB"),
            AndroidSay.Page.demo.facts
        )
    }

    @Test
    fun the_line_of_each_library_is_its_own_release_s() {
        assertEquals(
            "implementation(\"com.pantrixui.android:components:${LibraryFacts.ANDROID_RELEASE}\")",
            AndroidSay.Page.hero.install
        )
        assertEquals(
            ".package(url: \"https://github.com/develappsancho/pantrix-ui-ios\", " +
                "from: \"${LibraryFacts.IOS_RELEASE}\")",
            IosSay.Page.hero.install
        )
    }

    /** The site has an Installation for Jetpack Compose alone: the page of SwiftUI's says how an app starts itself. */
    @Test
    fun get_started_leads_to_the_library_s_steps() {
        assertEquals(Route.Doc("installation"), assertIs<Way.Page>(AndroidSay.Page.hero.getStarted).route)
        assertNull(AndroidSay.Page.setup)
        assertEquals(SETUP, assertIs<Way.Section>(IosSay.Page.hero.getStarted).anchor)
        assertEquals(2, IosSay.Page.setup?.size)
    }

    @Test
    fun a_link_to_the_ios_library_s_files_opens_them_as_they_were_in_its_release() {
        val ways = IosSay.Page.next.map { it.way } + IosSay.Page.demo.way
        val files = ways.filterIsInstance<Way.Address>().map { it.url.english } - LibraryFacts.IOS_REPOSITORY
        assertEquals(3, files.size)
        files.forEach { assertTrue("/${LibraryFacts.IOS_RELEASE}/" in it, it) }
    }

    @Test
    fun each_page_says_everything_in_both_languages() {
        listOf(AndroidSay.Page, IosSay.Page).forEach { page ->
            val words = listOf(page.hero.title, page.hero.lead, page.hero.repository, page.stage.conventions) +
                page.numbers.map { it.second } + page.setup.orEmpty().flatMap { listOf(it.title, it.text) } +
                page.rows.flatMap { listOf(it.name, it.own, it.multiplatform) } +
                page.moving.changes.flatMap { it.toList() } + listOf(page.moving.title, page.moving.lead) +
                listOf(page.demo.title, page.demo.text, page.demo.button, page.demo.facts, page.assistant.text) +
                page.next.flatMap { listOf(it.title, it.text) }
            words.forEach { assertTrue(it.english.isNotBlank() && it.turkish.isNotBlank(), it.english) }
        }
    }
}
