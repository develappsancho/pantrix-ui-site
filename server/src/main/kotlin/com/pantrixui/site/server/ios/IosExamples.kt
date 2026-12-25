package com.pantrixui.site.server.ios

import com.pantrixui.site.server.ios.IosSearch.letters

/** The answers that give the examples of Pantrix UI iOS's demo, which it compiles and draws. */
internal class IosExamples(
    private val documents: IosDocuments,
    private val components: IosComponents
) {
    /** The examples of a [component] or of a [page], or without either the pages and how many each has. */
    fun list(
        component: String?,
        page: String?,
        language: DocumentLanguage
    ): IosAnswer {
        val said = documents.spoken(language).pages
        val pages = documents.library.pages.map { said[it.key] ?: it }
        val named = component?.let(components::named)
        return when {
            component != null && named == null -> components.none(component)
            else -> (named?.page ?: page)?.let { listOf(it, pages) } ?: listOf(pages)
        }
    }

    /** The examples of the one of [pages] whose key is [wanted]. */
    private fun listOf(
        wanted: String,
        pages: List<IosLibrary.Page>
    ): IosAnswer {
        val found = pages.firstOrNull { letters(it.key) == letters(wanted) }
            ?: return IosAnswer.mistake("No page has the key “$wanted”. `list_examples` without one lists the pages.")
        val examples = found.examples.map { it to IosMarkdown.firstSentence(it.description.orEmpty()) }
        val lines = examples.map { (example, first) -> "- `${example.name}`: ${example.title}. $first" }
        return IosAnswer(
            "The examples of ${found.title} (`${found.key}`):\n\n${lines.joinToString("\n")}\n\n" +
                "`get_example` gives one's code with its imports.",
            dataOf(
                "page" to found.key,
                "examples" to examples.map { (example, first) ->
                    dataOf("name" to example.name, "title" to example.title, "description" to first)
                }
            )
        )
    }

    private fun listOf(pages: List<IosLibrary.Page>) = IosAnswer(
        pages.joinToString("\n") { "- `${it.key}` (${it.title}): ${it.examples.size}" },
        dataOf(
            "pages" to pages.map { dataOf("key" to it.key, "title" to it.title, "examples" to it.examples.size) }
        )
    )

    /** The example called [name], with or without its `Sample`, whole and with its imports. */
    fun example(
        name: String,
        language: DocumentLanguage
    ): IosAnswer {
        val wanted = name.split('/').lastOrNull { it.isNotEmpty() } ?: name
        val names = setOf(letters(wanted), letters("${wanted}Sample"))
        val said = documents.spoken(language)
        val found = documents.library.pages.firstNotNullOfOrNull { page ->
            val place = page.examples.indexOfFirst { letters(it.name) in names }
            (said.pages[page.key] ?: page).examples.getOrNull(place)?.let { page.key to it }
        }
        if (found == null) {
            val all = documents.library.pages.flatMap { page -> page.examples.map { it.name } }
            val near = IosAnswer.didYouMean(IosSearch.nearest(wanted, all))
            return IosAnswer.mistake("No example is called “$name”.$near `list_examples` lists a page's.")
        }
        val (page, example) = found
        return IosAnswer(
            IosMarkdown.text(example, language) + "\n\nPage: `$page`.",
            dataOf("page" to page, "example" to said.written(IosDocuments.EXAMPLES, example.name))
        )
    }
}
