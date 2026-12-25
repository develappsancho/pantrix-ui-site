package com.pantrixui.site.core.content

import com.pantrixui.site.core.model.Language
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** What Pantrix UI iOS's server answers, as the page shows it: read on every target, the browser's two among them. */
class SwiftAnswersTest {
    @Test
    fun the_marks_of_markdown_are_taken_off_the_words_of_a_card() {
        assertEquals("Its text and the guide.", plain("Its `text` and [the guide](guides/text.md)."))
        assertEquals("A list, bold.", plain("- A list, **bold**."))
    }

    @Test
    fun a_declaration_s_code_comes_out_of_its_documentation() = runTest {
        val site = SwiftAskRepository(McpClient(address = "/mcp/ios") { _, _, _ -> CARD })
        val card = site.component("PantrixBadge", Language.English)
        assertEquals("Badge", card.name)
        assertEquals("A mark.", card.description)
        assertEquals("PantrixBadge(\"3\")", card.snippets.single().code)
    }

    private companion object {
        const val CARD =
            """{"jsonrpc":"2.0","id":1,"result":{"content":[],"structuredContent":{"component":{""" +
                """"name":"PantrixBadge","module":"PantrixComponents","category":"display","page":"badge",""" +
                """"description":"A `mark`.","keywords":[],"tags":[]},"declaration":{"name":"PantrixBadge",""" +
                """"kind":"struct","module":"PantrixComponents","description":"A mark:\n\n```swift\n""" +
                """PantrixBadge(\"3\")\n```"},"related":[]}}}"""
    }
}
