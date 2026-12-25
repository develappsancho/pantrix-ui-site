package com.pantrixui.site.server.ios

import com.pantrixui.site.server.ios.IosSearch.Text
import com.pantrixui.site.server.ios.IosSearch.letters

/** The answers that give Pantrix UI iOS's documents to read: its pages, its guides, its skill and its changelog. */
internal class IosPages(private val documents: IosDocuments) {
    /** What a document is, by the word its data calls it. */
    private enum class Kind(val word: String) { Page("page"), Guide("guide"), Reference("reference") }

    /** A document by the [key] it is asked for with, in English, and what it says of itself in Turkish. */
    private class Entry(
        val key: String,
        val kind: Kind,
        val path: String,
        val heading: IosDocuments.Heading,
        val turkish: IosDocuments.Heading?
    ) {
        fun heading(language: DocumentLanguage) = turkish.takeIf { language == DocumentLanguage.Turkish } ?: heading
    }

    private val shelf = IosSearch.Shelf(pages() + guides() + references()) { entry ->
        listOf(
            Text(listOf(entry.heading.title, entry.turkish?.title.orEmpty()), IosComponents.NAME),
            Text(listOf(entry.heading.summary, entry.turkish?.summary.orEmpty()), SUMMARY),
            Text(documents.text(entry.path), BODY, whole = true),
            Text(documents.text(DocumentLanguage.Turkish.folder + entry.path), BODY, whole = true)
        )
    }

    private fun pages(): List<Entry> = documents.library.pages.map { page ->
        val turkish = documents.spoken(DocumentLanguage.Turkish).pages[page.key]
        Entry(
            page.key,
            Kind.Page,
            page.path,
            IosDocuments.Heading(page.title, page.summary),
            turkish?.let({ IosDocuments.Heading(it.title, it.summary) })
        )
    }

    private fun guides(): List<Entry> {
        val turkish = documents.guides(DocumentLanguage.Turkish)
        return documents.guides(DocumentLanguage.English).map { (key, heading) ->
            val path = IosDocuments.GUIDES + key + IosDocuments.MARKDOWN
            Entry(GUIDE + key, Kind.Guide, path, heading, turkish[key])
        }
    }

    private fun references(): List<Entry> = documents.references.map { (key, heading) ->
        Entry(SKILL + key, Kind.Reference, IosDocuments.REFERENCES + key + IosDocuments.MARKDOWN, heading, null)
    }

    /** The documents [question] finds, each with the line of it that holds the most of the question. */
    fun search(
        question: String,
        limit: Int,
        language: DocumentLanguage
    ): IosAnswer {
        val found = shelf.find(question)
        val asked = IosSearch.words(question).toSet()
        val shown = found.take(limit).map { it to lineOf(it, asked, language) }
        val items = shown.map { (entry, line) ->
            dataOf(
                "key" to entry.key,
                "kind" to entry.kind.word,
                "title" to entry.heading(language).title,
                "summary" to IosMarkdown.firstSentence(entry.heading(language).summary),
                "line" to line
            )
        }
        val data = dataOf("total" to found.size, "documents" to items)
        if (found.isEmpty()) return IosAnswer("No document is found by “$question”.", data)
        val lines = shown.map { (entry, line) ->
            val heading = entry.heading(language)
            "- **${heading.title}** (`${entry.key}`): ${IosMarkdown.firstSentence(heading.summary)}" +
                line?.let { "\n  > $it" }.orEmpty()
        }
        return IosAnswer.list(
            found = found.size,
            what = "documents",
            lines = lines,
            next = "`get_documentation_page` gives one by its key.",
            data = data
        )
    }

    /** The line of [entry] that holds the most of the [asked] words: in the answer's language, or in either. */
    private fun lineOf(
        entry: Entry,
        asked: Set<String>,
        language: DocumentLanguage
    ): String? = listOf(language, DocumentLanguage.Turkish, DocumentLanguage.English).firstNotNullOfOrNull {
        lineWith(asked, documents.text(entry.path, it))
    }

    /** The line of [text] that holds the most of the [asked] words, outside its code. */
    private fun lineWith(
        asked: Set<String>,
        text: String
    ): String? {
        val held = { line: String -> asked.intersect(IosSearch.words(line).toSet()).size }
        var inCode = false
        val best = text.lines().filter { line ->
            val fence = line.startsWith(IosMarkdown.FENCE)
            if (fence) inCode = !inCode
            !inCode && !fence && line.isNotEmpty() && !line.startsWith("#")
        }.maxByOrNull(held)?.takeIf { held(it) > 0 }
        return best?.let { if (it.length > LINE) it.take(LINE) + "…" else it }
    }

    /** A page by its [key] or its title, `guide/<key>`, `skill/<key>` or the skill itself. */
    fun document(
        key: String,
        language: DocumentLanguage
    ): IosAnswer {
        val wanted = key.trim()
        val found = entryOf(wanted)
        return when {
            wanted == "skill" || wanted == IosDocuments.SKILL_NAME -> IosAnswer(skill)
            found != null -> IosAnswer(documents.text(found.path, language))
            else -> none(key)
        }
    }

    /** The document [wanted] names, by its key, the end of it or its title. */
    private fun entryOf(wanted: String): Entry? {
        // The skill's own links: references/forms.md.
        val plain = wanted.replace("references/", SKILL).replace(IosDocuments.MARKDOWN, "")
        val all = shelf.items
        return all.firstOrNull { it.key == plain }
            ?: all.firstOrNull { it.key.endsWith("/$plain") }
            ?: all.firstOrNull { entry ->
                val names = listOfNotNull(entry.key, entry.heading.title, entry.turkish?.title)
                names.any { letters(it) == letters(plain) }
            }
    }

    /** What is answered where no document is called [key]: every key there is. */
    private fun none(key: String): IosAnswer {
        val keys = Kind.entries.associateWith { kind ->
            shelf.items.filter { it.kind == kind }.joinToString { "`${it.key}`" }
        }
        return IosAnswer.mistake(
            "No document is called “$key”. The pages: ${keys[Kind.Page]}. The guides: ${keys[Kind.Guide]}. The " +
                "skill's references: ${keys[Kind.Reference]}, and `skill` for the skill itself."
        )
    }

    /** The skill without what stands before its title, which is for whoever chooses among skills. */
    val skill: String
        get() = documents.text(IosDocuments.SKILL).replace(FRONT_MATTER, "")

    /** The rules of the skill, which code that uses the library keeps to. */
    val rules: String
        get() = IosMarkdown.section("## Core rules", skill).orEmpty()

    /** What changed in the library, all of it or in one [version]. */
    fun changelog(
        version: String?,
        language: DocumentLanguage
    ): IosAnswer {
        val text = documents.text(IosDocuments.CHANGELOG, language)
        val of = documents.library.library.let { "The documents are of ${it.name} ${it.version}." }
        val titles = text.lines().filter { it.startsWith(IosMarkdown.HEADING) }
        val title = version?.let { titles.firstOrNull { title -> it.lowercase() in title.lowercase() } }
        return when {
            version == null -> IosAnswer("$of\n\n$text")

            title != null -> IosAnswer("$of\n\n${IosMarkdown.section(title, text).orEmpty()}")

            else -> IosAnswer.mistake(
                "The changelog has no “$version”. It has: " +
                    "${titles.joinToString { it.removePrefix(IosMarkdown.HEADING) }}."
            )
        }
    }

    private companion object {
        const val GUIDE = "guide/"
        const val SKILL = "skill/"

        /** How much a word of a document's first paragraph weighs, and one of the rest of it. */
        const val SUMMARY = 6
        const val BODY = 1

        /** The longest a line is given. */
        const val LINE = 220
        val FRONT_MATTER = Regex("""\A---\n[\s\S]*?\n---\n+""")
    }
}
