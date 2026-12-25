package com.pantrixui.site.server.ios

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * A tool of the server: what a client lists of it, and the question it asks the answers.
 *
 * @property parameters what a call takes, each a JSON Schema by its name.
 * @property needs the parameter a call has to give, or null where it can leave every one out.
 */
internal class IosTool(
    val name: String,
    private val title: String,
    private val description: String,
    private val parameters: Map<String, JsonObject>,
    val needs: String? = null,
    val answer: IosAnswers.(Call) -> IosAnswer
) {
    /** What a call gives. A text that is empty is one that was not given. */
    class Call(private val values: JsonObject) {
        fun text(name: String): String? = (values[name] as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.contentOrNull
            ?.takeIf { it.isNotBlank() }

        /** The parameter [name], which the call has to give. */
        fun needed(name: String): String = text(name).orEmpty()

        fun limit(standard: Int): Int =
            ((values["limit"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull ?: standard).coerceIn(1, MOST)

        val language: DocumentLanguage get() = DocumentLanguage.of(text("language"))
    }

    /** The tool as `tools/list` gives it. */
    val listed: JsonObject = buildJsonObject {
        put("name", name)
        put("title", title)
        put("description", description)
        putJsonObject("inputSchema") {
            put("type", "object")
            putJsonObject("properties") { parameters.forEach { (name, schema) -> put(name, schema) } }
            putJsonArray("required") { needs?.let { add(JsonPrimitive(it)) } }
            put("additionalProperties", false)
        }
        putJsonObject("annotations") {
            put("readOnlyHint", true)
            put("idempotentHint", true)
        }
    }

    companion object {
        /** The most a call is given of a list. */
        private const val MOST = 500
    }
}

private val searches: List<IosTool>
    get() = listOf(
        IosTool(
            "search_components",
            "Search components",
            "Finds Pantrix UI's components by what they are for, in English or in Turkish: words of a use case, the " +
                "name another library gives one (toast, dropdown, bottom sheet, DatePicker), or a part of its own. " +
                "Without a query it lists them all. Each comes with the module it is imported from, its page and its " +
                "automation tags.",
            spoken(
                "query" to text("What the component is for: \"toast\", \"pick a range of dates\", \"bildirim\"."),
                "category" to text(
                    "The components of one group of pages alone: elements, form, date, containers, navigation, " +
                        "overlays, data, charts or adaptive."
                ),
                "limit" to number(SHOWN)
            )
        ) { components.search(it.text("query"), it.text("category"), it.limit(SHOWN), it.language) },
        IosTool(
            "search_api",
            "Search the API",
            "Finds what the library declares by its name or by what it does, in English or in Turkish: types, " +
                "functions, modifiers, and the members of types (PantrixSnackbarState.show).",
            spoken(
                "query" to text("Words of the declaration's name or of what it does."),
                "module" to text("One module's alone.", among = MODULES),
                "kind" to text("One kind's alone.", among = KINDS),
                "limit" to number(SHOWN)
            ),
            needs = "query"
        ) { api.search(it.needed("query"), it.text("module"), it.text("kind"), it.limit(SHOWN), it.language) },
        IosTool(
            "search_icons",
            "Search icons",
            "Finds the library's icons by their names or by what they show, in English or in Turkish. Without a " +
                "query it lists them all.",
            spoken("query" to text("What the icon shows: \"close\", \"takvim\"."), "limit" to number(ICONS))
        ) { components.icons(it.text("query"), it.limit(ICONS), it.language) },
        IosTool(
            "search_documentation",
            "Search the documentation",
            "Searches every page (components, colors, adaptive-window, clipboard), the guides on how a part of an " +
                "app is done (guide/date-time, guide/testing) and the skill's references on how the parts fit " +
                "together (skill/forms). Gives each with its key and the line that holds the most of the query.",
            spoken("query" to text("Words to look for."), "limit" to number(DOCUMENTS)),
            needs = "query"
        ) { pages.search(it.needed("query"), it.limit(DOCUMENTS), it.language) }
    )

private val lookups: List<IosTool>
    get() = listOf(
        IosTool(
            "get_component",
            "Get a component's page",
            "A component's page in Markdown: what it is for, its features, examples that compile with their imports, " +
                "and its API with every parameter. Read it before calling the component.",
            spoken("name" to text(COMPONENT)),
            needs = "name"
        ) { components.page(it.needed("name"), it.language) },
        IosTool(
            "get_component_metadata",
            "Get a component as data",
            "A component as JSON: its module, its words, its automation tags, each way to make it with its " +
                "parameters in their order (name, type, default, description), and the names of the types its page " +
                "documents beside it. Shorter than its page.",
            spoken("name" to text(COMPONENT)),
            needs = "name"
        ) { components.metadata(it.needed("name"), it.language) },
        IosTool(
            "get_api",
            "Get a declaration",
            "A declaration in full: how it is written, what it does, each parameter in its order with its default, " +
                "its values and its members, the module it is imported from and the file it stands in.",
            spoken(
                "name" to text(
                    "The declaration: PantrixButtonVariant, View.pantrixMenu, or a member, PantrixSnackbarState.show."
                )
            ),
            needs = "name"
        ) { api.declaration(it.needed("name"), it.language) },
        IosTool(
            "list_examples",
            "List examples",
            "The examples of a component or of a page, each with what it shows and the name get_example takes. " +
                "Without either, the pages and how many examples each has.",
            spoken("component" to text(COMPONENT), "page" to text("The key of a page: date-picker."))
        ) { examples.list(it.text("component"), it.text("page"), it.language) },
        IosTool(
            "get_example",
            "Get an example",
            "An example's whole code with its imports. The library's demo compiles it and draws it.",
            spoken("name" to text("The name list_examples gives.")),
            needs = "name"
        ) { examples.example(it.needed("name"), it.language) }
    )

private val reading: List<IosTool>
    get() = listOf(
        IosTool(
            "get_documentation_page",
            "Get a document",
            "A document in Markdown by its key or its title: a page (colors, date-picker), a guide (guide/testing), " +
                "a reference of the skill (skill/setup, skill/theming, skill/layout, skill/forms, skill/overlays, " +
                "skill/charts, skill/platform, skill/accessibility, skill/testing), or skill for the skill itself.",
            spoken("key" to text("Its key or its title.")),
            needs = "key"
        ) { pages.document(it.needed("key"), it.language) },
        IosTool(
            "get_changelog",
            "Get the changelog",
            "What changed in the library, all of it or in one version.",
            spoken("version" to text("A version, \"1.0.0\", or \"Unreleased\"."))
        ) { pages.changelog(it.text("version"), it.language) },
        // The skill is in English alone, and its tool takes no language.
        IosTool(
            "get_rules",
            "Get the rules",
            "The skill pantrix-ui-ios: the rules that code with the library keeps to, SwiftUI's names beside " +
                "Pantrix's, and the steps of building a screen and of reviewing one. Read it before writing code " +
                "with the library.",
            emptyMap()
        ) { IosAnswer(pages.skill) }
    )

private const val COMPONENT = "The component: PantrixDatePicker, DatePicker or the key of its page, date-picker."
private val MODULES = listOf("PantrixFoundation", "PantrixComponents", "PantrixCharts", "PantrixTesting")
private val KINDS = listOf("struct", "enum", "class", "protocol", "func", "var", "let", "typealias", "member")

/** How many of each a search gives unless told. */
private const val SHOWN = 20
private const val ICONS = 60
private const val DOCUMENTS = 10

/** [parameters], and the language of the answer, which every tool takes that says something. */
private fun spoken(vararg parameters: Pair<String, JsonObject>): Map<String, JsonObject> = parameters.toMap() +
    (
        "language" to text(
            "The language the answer says things in, en unless given. A search reads both.",
            among = DocumentLanguage.entries.map { it.code }
        )
    )

private fun text(
    description: String,
    among: List<String> = emptyList()
): JsonObject = buildJsonObject {
    put("type", "string")
    put("description", description)
    if (among.isNotEmpty()) putJsonArray("enum") { among.forEach { add(JsonPrimitive(it)) } }
}

private fun number(standard: Int): JsonObject = buildJsonObject {
    put("type", "integer")
    put("description", "How many to give at most.")
    put("minimum", 1)
    put("default", standard)
}

/** The server's tools, those of Pantrix UI iOS's own server, by the same names and in the same words. */
internal val IosTools: List<IosTool> = searches + lookups + reading
