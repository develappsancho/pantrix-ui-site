package com.pantrixui.site

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import com.pantrixui.site.core.model.AssistantFiles
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.testing.hasPantrixTag
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The page for coding assistants: its clients, its files, its conversation played again, and the way to ask. */
class AiPageTest {
    @Test
    fun each_client_s_setup_is_shown_in_turn() = siteAt(Route.Ai) {
        (0..3).forEach { index ->
            val client = hasTestTag("Site_client_$index")
            press(client)
            until("client $index shown") { chosen(client) }
        }
    }

    @Test
    fun its_files_and_llms_txt_open_outside_the_site() = siteAt(Route.Ai) {
        press(hasPantrixTag("Button", "aiReadLlms"))
        until("llms.txt opened") { services.opened.any { it.endsWith("llms.txt") } }
        press(hasPantrixTag("Button", "file_0"))
        press(hasPantrixTag("Button", "file_2"))
        until("two files opened") { services.opened.size == 3 }
        assertTrue(services.opened.all { it.startsWith("http") }, "${services.opened}")
        assertTrue(address() == "/ai")
    }

    @Test
    fun the_conversation_is_played_again() = siteAt(Route.Ai) {
        val replay = hasPantrixTag("Button", "aiReplay")
        scrollTo(replay)
        val shown = words()
        press(replay)
        until("the conversation from its start") { words() != shown }
        until("the conversation to its end") { words() == shown }
    }

    @Test
    fun its_ways_to_ask_lead_to_the_page_that_asks_the_server() = siteAt(Route.Ai) {
        press(hasTestTag("Site_aiOwnQuestion"))
        untilAt("/ai/ask")
        back()
        untilAt("/ai")
        press(hasPantrixTag("Link", "aiAsk"))
        untilAt("/ai/ask")
    }

    @Test
    fun the_library_chosen_has_its_own_files_and_setup() = siteAt(Route.Ai) {
        chooseLibrary(Library.Android)
        val zip = AssistantFiles(Library.Android).skillZip
        until("its skill's zip") { has(hasText(zip, substring = true)) }
        assertTrue(words().none { "claude plugin" in it }, "it has no plugin")
        assertTrue(words().any { it == "pantrix-ui-android · get_component" }, "the conversation is with its server")
        press(hasPantrixTag("Button", "aiReadLlms"))
        until("its own llms.txt") { services.opened.singleOrNull()?.endsWith("/android/llms.txt") == true }
        assertEquals("/ai", address())
    }

    @Test
    fun it_speaks_swift_to_a_reader_of_the_library_for_swiftui() = siteAt(Route.Ai, library = Library.Ios) {
        until("its answer in Swift") { words().any { "String(localized:" in it } }
        assertEquals(emptyList(), kotlins() + words().filter { "jar" in it.split(' ') })
        press(hasPantrixTag("Button", "aiReadLlms"))
        until("its own llms.txt") { services.opened.singleOrNull()?.endsWith("/ios/llms.txt") == true }
    }
}
