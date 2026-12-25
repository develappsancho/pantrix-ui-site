package com.pantrixui.site.server.ios

import com.pantrixui.site.core.content.McpClient
import com.pantrixui.site.core.content.SwiftAskRepository
import com.pantrixui.site.core.model.ComponentGroups
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.server.McpHttp
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The site's page that asks the server, `/ai/ask`, reads what this server answers about Pantrix UI iOS: its calls are
 * made here to the server itself, and what the page is drawn from is looked at.
 */
class IosAskedByTheSiteTest {
    private val http = McpHttp(emptySet(), IosMcp { Answers })
    private val site = SwiftAskRepository(
        McpClient(address = "/mcp/ios") { _, body, headers ->
            http.answer("POST", headers + ("Content-Type" to "application/json"), body).takeIf { it.status == OK }?.body
        }
    )

    @Test
    fun a_component_is_named_as_the_site_names_it_and_called_as_swift_calls_it() = runBlocking {
        val found = site.searchComponents("a comment box with several lines", Language.English, 5)
        val area = found.components.first()
        assertEquals(listOf("TextArea", "PantrixTextArea", "text-area"), listOf(area.name, area.function, area.page))
        assertEquals("PantrixComponents", area.import)
        assertTrue(found.total > found.components.size)
        val sheet = site.searchComponents("sheet", Language.Turkish, 5).components.first { it.page == "sheet" }
        assertEquals(listOf("Sheet", "View.pantrixSheet"), listOf(sheet.name, sheet.function))
        assertTrue("`" !in sheet.description, sheet.description)
        listOf("dialog", "chart", "text field", "two panes", "card", "tabs", "date", "table").forEach { asked ->
            val groups = site.searchComponents(asked, Language.English, 5).components.map { it.category }
            assertTrue(groups.isNotEmpty() && groups.all { it in ComponentGroups.keys }, "$asked: $groups")
        }
        val toast = site.searchComponents("toast", Language.English, 1).components.single()
        assertEquals(listOf("Snackbar", "PantrixSnackbarHost"), listOf(toast.name, toast.function))
    }

    @Test
    fun a_component_s_card_shows_it_in_swift_and_its_page_its_examples() = runBlocking {
        listOf("PantrixTextArea", "View.pantrixSheet", "PantrixDivider").forEach { name ->
            val code = site.component(name, Language.English).snippets.single().code
            assertTrue(name.removePrefix("View.") in code, "$name: $code")
        }
        val examples = site.examples("PantrixTextArea", Language.Turkish)
        assertEquals("text-area", examples.page?.key)
        assertTrue(examples.examples.isNotEmpty())
    }

    @Test
    fun the_api_the_icons_and_the_documents_are_read() = runBlocking {
        val api = site.searchApi("snackbar", Language.English, 5)
        assertTrue(
            api.declarations.any { it.title == "PantrixSnackbarData" && it.kind == "class" },
            api.declarations.toString()
        )
        val button = site.declaration("PantrixButton", Language.English).single()
        assertTrue(button.signature.isNotBlank() && button.parameters.any { it.name == "tagKey" }, button.toString())
        val icon = site.searchIcons("kapat", Language.Turkish, 5).icons.first()
        assertEquals(listOf("close", ".close"), listOf(icon.name, icon.reference))
        assertNull(icon.mirrored)
        val documents = site.searchDocumentation("tagKey", Language.English, 5).documents
        assertTrue(documents.isNotEmpty() && documents.none { "`" in it.summary || "`" in it.line.orEmpty() })
    }

    private companion object {
        const val OK = 200

        /** The documents, read once for all the tests. */
        val Answers by lazy { IosAnswers() }
    }
}
