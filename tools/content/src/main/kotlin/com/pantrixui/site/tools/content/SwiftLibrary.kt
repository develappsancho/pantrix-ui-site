package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Language
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Pantrix UI iOS as the site reads it, from `pantrix-ui-ios.json` in both languages: its components, and its demo's
 * pages in the form the other libraries' are read in ([LibraryPage]), with Swift's declarations. The library's data
 * holds all of it, so its Markdown pages are not taken apart.
 *
 * Its components are Pantrix UI's under the same names, `PantrixButton` for `Button`: the site shows them in the order
 * and the groups of the library for every platform, at the same keys. What it draws beside them, a chip that is one
 * choice of several or a menu's item, stands on the page of the component it belongs to.
 *
 * @param documents the documents of its release.
 */
internal class SwiftLibrary(documents: LibraryDocuments) {
    private val written: Map<Language, JsonObject> = Language.entries.associateWith { language ->
        Json.parseToJsonElement(documents.library(language)).jsonObject
    }

    private val english: JsonObject = written.getValue(Language.English)

    /** Its components in the order and the groups of [every], the library for every platform's. */
    fun components(every: ComponentList): ComponentList {
        val own = english.getValue("components").jsonArray.map { it.jsonObject }.associateBy { it.string("name") }
        val listed = every.listed.map { component ->
            val (name, swift) = namesOf(component).firstNotNullOfOrNull { name -> own[name]?.let { name to it } }
                ?: error("Pantrix UI iOS has no ${component.name}")
            component.copy(
                function = shortNameOf(name),
                description = swift.string("description"),
                packageName = swift.string("module"),
                page = swift.string("page"),
                tags = swift.strings("tags")
            )
        }
        return ComponentList(listed, ComponentList.pageTitlesOf(english))
    }

    /** Its demo's pages in each language, by their keys. */
    val pages: Map<Language, Map<String, LibraryPage>> = written.mapValues { (_, library) ->
        val declarations = library.getValue("declarations").jsonArray.map { it.jsonObject }
            .associateBy { it.string("name") }
        library.getValue("pages").jsonArray.map { it.jsonObject }.associate { page ->
            page.string("key") to LibraryPage(
                title = page.string("title"),
                summary = page.string("summary"),
                features = page.strings("features"),
                examples = page.getValue("examples").jsonArray.map { exampleOf(it.jsonObject) },
                declarations = page.strings("api").flatMap { name ->
                    declarations[name]?.let(::declarationsOf).orEmpty()
                }
            )
        }
    }

    private fun exampleOf(example: JsonObject): LibraryExample = LibraryExample(
        title = example.string("title"),
        description = example.text("description").orEmpty(),
        imports = example.strings("imports"),
        code = example.string("code")
    )

    /**
     * The forms of [declaration]: one for each way it is called, or itself where it is not. A form says what the call
     * does, and its lead what the declaration is; a call's parameter with no words of its own takes those of the
     * property it sets.
     */
    private fun declarationsOf(declaration: JsonObject): List<LibraryDeclaration> {
        val name = shortNameOf(declaration.string("name"))
        val said = declaration.text("description").orEmpty()
        val properties = declaration["members"]?.jsonArray.orEmpty().map { it.jsonObject }
            .associate { it.string("name") to it.text("description").orEmpty() }
        val calls = declaration["calls"]?.jsonArray.orEmpty().map { it.jsonObject }
        if (calls.isEmpty()) {
            return listOf(LibraryDeclaration(name, declaration.text("signature").orEmpty(), said, emptyList()))
        }
        return calls.map { call ->
            val does = call.text("description").orEmpty()
            LibraryDeclaration(
                name = name,
                signature = call.text("signature").orEmpty(),
                description = does.ifEmpty { said },
                parameters = call["parameters"]?.jsonArray.orEmpty().map { it.jsonObject }.map { parameter ->
                    val parameterName = parameter.string("name")
                    LibraryParameter(
                        name = parameterName,
                        type = parameter.string("type"),
                        description = parameter.text("description").orEmpty()
                            .ifEmpty { properties[parameterName].orEmpty() },
                        default = parameter.text("default")
                    )
                },
                lead = leadOf(said.ifEmpty { does })
            )
        }
    }

    /**
     * What [description] opens with: its first paragraph, with the second after it where the first is a few words
     * alone, as "A button." is.
     */
    private fun leadOf(description: String): String {
        val paragraphs = description.split(BLANK_LINE)
        val first = paragraphs.first()
        val second = paragraphs.getOrNull(1)?.takeUnless { it.startsWith(FENCE) }
        return if (first.length < SHORT_LEAD && second != null) "$first $second" else first
    }

    companion object {
        /** What Pantrix UI iOS may call [component]: a view, or a modifier of any view, as an overlay is. */
        private fun namesOf(component: ListedComponent): List<String> = listOf(
            component.function,
            "View.${component.function.replaceFirstChar { it.lowercase() }}",
            // A message is shown by the host a screen's scaffold holds.
            "${component.function}Host"
        )

        /** What [name] is called by in code: `pantrixSheet` for `View.pantrixSheet`. */
        private fun shortNameOf(name: String): String = name.removePrefix("View.")

        private fun JsonObject.text(name: String): String? = get(name)?.jsonPrimitive?.contentOrNull

        private const val FENCE = "```"
        private const val BLANK_LINE = "\n\n"

        /** A first paragraph shorter than this names the component and no more. */
        private const val SHORT_LEAD = 30
    }
}
