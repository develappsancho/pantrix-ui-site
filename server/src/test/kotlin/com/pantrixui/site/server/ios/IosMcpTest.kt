package com.pantrixui.site.server.ios

import com.pantrixui.site.server.McpFault
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The answers about Pantrix UI iOS, out of its real documents. They are the ones its own server gives, which is written
 * in Swift: with a new version of the library the two are asked the same questions again.
 */
class IosMcpTest {
    private val server = IosMcp { Answers }

    @Test
    fun a_question_in_either_language_finds_a_component() {
        listOf(
            "toast" to "PantrixSnackbarHost",
            "tarih seçici" to "PantrixDatePicker",
            "UISwitch" to "PantrixSwitchButton"
        )
            .forEach { (asked, name) -> assertEquals(name, components(asked).first(), asked) }
        assertEquals(emptyList(), components("zzzz"))
    }

    @Test
    fun a_component_is_given_as_data_in_the_language_asked_for() {
        val data = call("get_component_metadata", "name" to "Button", "language" to "tr").data()
        assertEquals("PantrixButton", data.getValue("component").jsonObject.text("name"))
        val calls = data.getValue("declaration").jsonObject.getValue("calls").jsonArray
        assertTrue(calls.first().jsonObject.getValue("parameters").jsonArray.isNotEmpty())
        val inEnglish = call("get_component_metadata", "name" to "date-picker").data()
        assertEquals("PantrixDatePicker", inEnglish.getValue("component").jsonObject.text("name"), "by its page's key")
    }

    @Test
    fun a_name_nobody_has_is_answered_with_the_nearest() {
        val button = call("get_component", "name" to "PantrixButon")
        assertTrue(button.isMistake() && "`PantrixButton`" in button.said(), button.said())
        assertTrue("needs `name`" in call("get_component").said())
        assertTrue("`PantrixButton`" in call("get_api", "name" to "PantrixButon").said())
        assertTrue("`list_examples`" in call("get_example", "name" to "Nothing").said())
        assertTrue("The groups: " in call("search_components", "category" to "nothing").said())
    }

    @Test
    fun a_declaration_is_found_by_its_type_and_by_what_it_has() {
        val show = call("get_api", "name" to "PantrixSnackbarState.show").data().getValue("declarations").jsonArray
        assertEquals("PantrixSnackbarState", show.single().jsonObject.text("name"))
        val found = call("search_api", "query" to "snackbar state", "kind" to "struct").data()
        found.getValue("declarations").jsonArray.forEach { assertEquals("struct", it.jsonObject.text("kind")) }
    }

    @Test
    fun a_document_is_read_by_its_key_its_title_or_a_link_of_the_skill() {
        val forms = call("get_documentation_page", "key" to "references/forms.md").said()
        assertTrue(forms.startsWith("# Forms and inputs"), forms.take(80))
        assertEquals(forms, call("get_documentation_page", "key" to "skill/forms").said())
        val rules = call("get_rules").said()
        assertTrue(rules.startsWith("# Pantrix UI iOS"), "without what is for whoever chooses among skills")
        val hits = call("search_documentation", "query" to "VoiceOver", "limit" to "3").data()
        assertTrue(hits.getValue("documents").jsonArray.all { "line" in it.jsonObject })
        assertTrue("1.0.0" in call("get_changelog", "version" to "1.0.0", "language" to "tr").said())
    }

    @Test
    fun an_example_is_given_whole_with_its_imports() {
        val names = call("list_examples", "component" to "Button").data().getValue("examples").jsonArray
        val code = call("get_example", "name" to names.first().jsonObject.text("name")).said()
        assertTrue("```swift\nimport " in code && "Page: `button`." in code, code.take(200))
        assertTrue(call("list_examples").data().getValue("pages").jsonArray.size > 100)
    }

    @Test
    fun what_there_is_not_is_a_fault_of_the_protocol() {
        assertFailsWith<McpFault> { server.answer("tools/call", params("name" to "nothing")) }
        assertFailsWith<McpFault> { server.answer("resources/read", params("uri" to "pantrix://documents/nothing")) }
        assertFailsWith<McpFault> { server.answer("prompts/get", params("name" to "nothing")) }
        assertEquals(McpFault.NO_METHOD, assertFailsWith<McpFault> { server.answer("nothing", params()) }.code)
    }

    @Test
    fun a_prompt_starts_from_the_library_s_own_words() {
        val given = JsonObject(
            mapOf("name" to JsonPrimitive("write_ui_test"), "arguments" to params("component" to "Select"))
        )
        val message = server.answer("prompts/get", given).getValue("messages").jsonArray.single().jsonObject
        val text = message.getValue("content").jsonObject.text("text")
        assertTrue("`Select_<tagKey>`" in text && "## Core rules" in text, text.take(300))
    }

    private fun components(asked: String): List<String> = call("search_components", "query" to asked).data()
        .getValue("components").jsonArray.map { it.jsonObject.text("name") }

    private fun call(
        tool: String,
        vararg given: Pair<String, String>
    ): JsonObject = server.answer(
        "tools/call",
        JsonObject(mapOf("name" to JsonPrimitive(tool), "arguments" to params(*given)))
    )

    private companion object {
        /** The documents, read once for all the tests. */
        val Answers by lazy { IosAnswers() }

        fun params(vararg given: Pair<String, String>) = JsonObject(given.toMap().mapValues { JsonPrimitive(it.value) })

        fun JsonObject.text(name: String): String = getValue(name).jsonPrimitive.content

        fun JsonObject.said(): String = getValue("content").jsonArray.single().jsonObject.text("text")

        fun JsonObject.isMistake(): Boolean = this["isError"]?.jsonPrimitive?.boolean == true

        fun JsonObject.data(): JsonObject {
            assertFalse(isMistake(), said())
            return getValue("structuredContent").jsonObject
        }
    }
}
