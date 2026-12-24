package com.pantrixui.site.feature.android

import com.pantrixui.site.core.model.LibraryFacts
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AndroidTest {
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
        val model = AndroidViewModel()
        model.onAction(AndroidAction.CopyInstall)
        assertEquals(AndroidEffect.Copy(AndroidSay.INSTALL), model.effects.first())
        model.onAction(AndroidAction.Copied(done = false))
        assertFalse(model.state.value.copied)
        model.onAction(AndroidAction.Copied(done = true))
        assertTrue(model.state.value.copied)
        advanceTimeBy(3_000)
        runCurrent()
        assertFalse(model.state.value.copied)
    }

    @Test
    fun a_page_of_the_site_opens_in_it_and_an_address_outside() = runTest(dispatcher) {
        val model = AndroidViewModel()
        model.onAction(AndroidAction.OpenLink("/android/components"))
        assertEquals(AndroidEffect.Navigate("/android/components"), model.effects.first())
        model.onAction(AndroidAction.OpenLink(LibraryFacts.ANDROID_APK))
        assertEquals(AndroidEffect.OpenUrl(LibraryFacts.ANDROID_APK), model.effects.first())
    }

    @Test
    fun the_same_screen_differs_in_its_import_and_its_resource_alone() {
        val before = AndroidSay.Before.lines()
        val after = AndroidSay.After.lines()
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
            AndroidSay.DemoFacts
        )
    }
}
