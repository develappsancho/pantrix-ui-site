package com.pantrixui.site.server.ios

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * A language Pantrix UI iOS's documents are written in, which a call's `language` picks the answer's by.
 *
 * @property code what a call names it by.
 * @property folder the folder its documents are in, which their paths start with.
 */
internal enum class DocumentLanguage(
    val code: String,
    val folder: String
) {
    English("en", ""),
    Turkish("tr", "tr/");

    companion object {
        /** The language [code] names, or English for none. */
        fun of(code: String?): DocumentLanguage = entries.firstOrNull { it.code == code } ?: English
    }
}

/**
 * The documents Pantrix UI iOS writes of itself for coding assistants, the zip attached to its release, which the build
 * unpacks into the server's resources under `pantrix-ui-ios/`.
 *
 * @param read the text of a document by its path among the documents, `pages/button.md`, or null for none.
 */
internal class IosDocuments(private val read: (String) -> String? = ::resource) {
    /** Every document's path, as `files.txt` lists them. */
    val files: List<String> = text(FILES).lines().filter { it.isNotBlank() }

    private val spoken = DocumentLanguage.entries.associateWith { Spoken(text(it.folder + DATA)) }

    /** The library as data in English, which a name is looked up in. */
    val library: IosLibrary get() = spoken(DocumentLanguage.English).library

    /** What the library's data says in [language]. */
    fun spoken(language: DocumentLanguage): Spoken = spoken.getValue(language)

    /** The text of the document at [path], or nothing where there is none. */
    fun text(path: String): String = read(path).orEmpty()

    /** The document at [path] in [language], or in English where it is in no other. */
    fun text(
        path: String,
        language: DocumentLanguage
    ): String = read(language.folder + path) ?: text(path)

    /** The guides in [language], by their keys, in the order of their paths. */
    fun guides(language: DocumentLanguage): Map<String, Heading> = headings(language.folder + GUIDES)

    /** The references of the skill, by their names, in the order of their paths. */
    val references: Map<String, Heading> get() = headings(REFERENCES)

    private fun headings(folder: String): Map<String, Heading> = files
        .filter { it.startsWith(folder) && it.endsWith(MARKDOWN) }
        .associate { it.removePrefix(folder).removeSuffix(MARKDOWN) to Heading.of(text(it)) }

    /**
     * The library's data in one language: as the server reads it, by what names a thing in both languages, and as it is
     * written, every field of it, for the answers that give it as data.
     */
    class Spoken(json: String) {
        val library: IosLibrary = JSON.decodeFromString(IosLibrary.serializer(), json)
        val components: Map<String, IosLibrary.Component> = library.components.associateBy { it.name }
        val pages: Map<String, IosLibrary.Page> = library.pages.associateBy { it.key }
        val declarations: Map<String, IosLibrary.Declaration> = library.declarations.associateBy { it.name }
        val icons: Map<String, IosLibrary.Note> = library.icons.associateBy { it.name }

        /** The library's things as they are written, by their kinds and names: kept as text, a third of a tree. */
        private val written: Map<String, Map<String, String>>

        init {
            val tree = JSON.parseToJsonElement(json).jsonObject
            val examples = tree.getValue("pages").jsonArray.flatMap { it.jsonObject[EXAMPLES]?.jsonArray.orEmpty() }
            written = listOf(COMPONENTS, ICONS, DECLARATIONS).associateWith { tree.getValue(it).jsonArray }
                .plus(EXAMPLES to examples)
                .mapValues { (_, items) ->
                    items.associate { it.jsonObject.getValue("name").jsonPrimitive.content to it.toString() }
                }
        }

        /** The one of [kind] called [name], every field of it, or null for none. */
        fun written(
            kind: String,
            name: String
        ): JsonObject? = written.getValue(kind)[name]?.let { JSON.parseToJsonElement(it).jsonObject }

        /** Every one of [kind], every field of it. */
        fun written(kind: String): List<JsonObject> =
            written.getValue(kind).values.map { JSON.parseToJsonElement(it).jsonObject }
    }

    /** A document's title and its first paragraph, which says what it is about. */
    class Heading(
        val title: String,
        val summary: String
    ) {
        companion object {
            fun of(text: String): Heading {
                val lines = text.lines()
                val summary = lines.drop(1).dropWhile { it.isBlank() }.takeWhile { it.isNotBlank() }
                return Heading(lines.first().trimStart('#', ' '), summary.joinToString(" ") { it.trim() })
            }
        }
    }

    companion object {
        const val DATA = "pantrix-ui-ios.json"
        const val SCHEMA = "pantrix-ui-ios.schema.json"
        const val INDEX = "llms.txt"
        const val FULL = "llms-full.txt"
        const val CHANGELOG = "CHANGELOG.md"
        const val SKILL_NAME = "pantrix-ui-ios"
        const val SKILL = "skills/$SKILL_NAME/SKILL.md"
        const val REFERENCES = "skills/$SKILL_NAME/references/"
        const val GUIDES = "guides/"
        const val COMPONENTS = "components"
        const val ICONS = "icons"
        const val DECLARATIONS = "declarations"
        const val EXAMPLES = "examples"
        const val MARKDOWN = ".md"
        private const val FILES = "files.txt"
        private val JSON = Json { ignoreUnknownKeys = true }

        /** The document at [path] among the server's resources, where the build puts them. */
        private fun resource(path: String): String? =
            IosDocuments::class.java.getResourceAsStream("/$SKILL_NAME/$path")?.use { it.readBytes().decodeToString() }
    }
}
