package com.pantrixui.site.server.ios

import com.pantrixui.site.server.ios.IosComponents.Companion.pretty
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** A document a client reads whole, where a tool answers one question. */
internal class IosResource(
    path: String,
    private val name: String,
    private val description: String,
    val mimeType: String,
    val text: IosAnswers.() -> String
) {
    val uri = "pantrix://$path"

    /** The resource as `resources/list` gives it. */
    val listed: JsonObject = buildJsonObject {
        put("uri", uri)
        put("name", name)
        put("description", description)
        put("mimeType", mimeType)
    }

    companion object {
        const val JSON = "application/json"
        const val MARKDOWN = "text/markdown"

        /** What the address of any other document starts with: `pantrix://documents/guide/testing`. */
        const val DOCUMENTS = "pantrix://documents/"

        /** Those documents as `resources/templates/list` gives them. */
        val Template: JsonObject = buildJsonObject {
            put("uriTemplate", "$DOCUMENTS{+key}")
            put("name", "A document")
            put(
                "description",
                "A page (date-picker), a guide (guide/testing) or a reference of the skill (skill/forms), by its key."
            )
            put("mimeType", MARKDOWN)
        }
    }
}

/** The server's resources, those of Pantrix UI iOS's own. */
internal val IosResources: List<IosResource> = listOf(
    IosResource(
        "components",
        "Components",
        "Every component: its module, what it is for, its words, its page and its tags.",
        IosResource.JSON
    ) { written(IosDocuments.COMPONENTS) },
    IosResource("icons", "Icons", "Every icon of the library and what it shows.", IosResource.JSON) {
        written(IosDocuments.ICONS)
    },
    IosResource(
        "library",
        IosDocuments.DATA,
        "The library as data: pages, examples, components and declarations.",
        IosResource.JSON
    ) { documents.text(IosDocuments.DATA) },
    IosResource("schema", IosDocuments.SCHEMA, "The JSON Schema of the library as data.", IosResource.JSON) {
        documents.text(IosDocuments.SCHEMA)
    },
    IosResource(
        "llms.txt",
        IosDocuments.INDEX,
        "The index of the documents, in the format of llmstxt.org.",
        IosResource.MARKDOWN
    ) { documents.text(IosDocuments.INDEX) },
    IosResource(
        "llms-full.txt",
        IosDocuments.FULL,
        "Every document in one file. It is long.",
        IosResource.MARKDOWN
    ) { documents.text(IosDocuments.FULL) },
    IosResource(
        "skill",
        "The skill pantrix-ui-ios",
        "The rules, SwiftUI's names beside Pantrix's, the steps of building a screen, and every reference.",
        IosResource.MARKDOWN
    ) {
        val references = documents.references.keys.map {
            documents.text(IosDocuments.REFERENCES + it + IosDocuments.MARKDOWN)
        }
        (listOf(pages.skill) + references).joinToString("\n\n")
    }
)

private fun IosAnswers.written(what: String): String =
    pretty(JsonArray(documents.spoken(DocumentLanguage.English).written(what)))
