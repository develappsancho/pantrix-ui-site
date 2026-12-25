package com.pantrixui.site.server.ios

import com.pantrixui.site.server.ios.IosSearch.Text
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * The answers about Pantrix UI iOS's components and icons: which one a use case takes, its page, and its parameters.
 * A search reads both languages, so that a question in Turkish finds what one in English does; the language of a call
 * is the one its answer says things in.
 */
internal class IosComponents(private val documents: IosDocuments) {
    private val library = documents.library
    private val turkish = documents.spoken(DocumentLanguage.Turkish)
    private val titles = library.pages.associate { it.key to it.title }

    // Of two that a question finds alike, the plain one comes before the ones named for what they add to it.
    private val shelf = IosSearch.Shelf(library.components.sortedBy { it.name.length }) { component ->
        val other = turkish.components[component.name]
        val pages = listOf(titles[component.page].orEmpty(), turkish.pages[component.page]?.title.orEmpty())
        listOf(
            Text(short(component.name), NAME),
            Text(component.keywords, KEYWORDS),
            Text(other?.keywords.orEmpty(), KEYWORDS),
            Text(pages, PAGE),
            Text(component.description, DESCRIPTION),
            Text(other?.description.orEmpty(), DESCRIPTION)
        )
    }
    private val icons = IosSearch.Shelf(library.icons) { icon ->
        listOf(
            Text(icon.name, NAME),
            Text(listOf(icon.description, turkish.icons[icon.name]?.description.orEmpty()), DESCRIPTION)
        )
    }

    /** The components that [question] finds, or all of them without one, of [category] alone where it is given. */
    fun search(
        question: String?,
        category: String?,
        limit: Int,
        language: DocumentLanguage
    ): IosAnswer {
        val categories =
            library.categories.map { it.key }.filter { key -> library.components.any { it.category == key } }
        return if (category != null && category !in categories) {
            IosAnswer.mistake("No component is in “$category”. The groups: ${categories.joinToString()}.")
        } else {
            found(question, category, limit, language)
        }
    }

    private fun found(
        question: String?,
        category: String?,
        limit: Int,
        language: DocumentLanguage
    ): IosAnswer {
        val isWanted = { component: IosLibrary.Component -> category == null || component.category == category }
        val found = question?.let { shelf.find(it, isWanted) } ?: library.components.filter(isWanted)
        val shown = found.take(limit).map { documents.spoken(language).components[it.name] ?: it }
        val data = dataOf("total" to found.size, "components" to shown.map(::dataOf))
        if (found.isEmpty()) {
            val said =
                "No component is found by “${question.orEmpty()}”. `search_api` looks in all the library declares."
            return IosAnswer(said, data)
        }
        return IosAnswer.list(
            found = found.size,
            what = "components",
            lines = shown.map {
                "- **${it.name}** (`import ${it.module}`, page `${it.page}`): ${it.description}" +
                    " Also: ${it.keywords.joinToString()}."
            },
            next = "`get_component` gives a component's page with its examples, `get_component_metadata` its " +
                "parameters.",
            data = data
        )
    }

    private fun dataOf(component: IosLibrary.Component) = dataOf(
        "name" to component.name,
        "module" to component.module,
        "category" to component.category,
        "page" to component.page,
        "description" to component.description,
        "keywords" to component.keywords,
        "tags" to component.tags
    )

    /** The component [name] stands for: `PantrixButton`, `Button`, or the key of its page. */
    fun named(name: String): IosLibrary.Component? {
        val wanted = IosSearch.letters(short(name))
        return library.components.firstOrNull { IosSearch.letters(short(it.name)) == wanted }
            ?: library.components.firstOrNull { IosSearch.letters(it.page) == IosSearch.letters(name) }
    }

    fun page(
        name: String,
        language: DocumentLanguage
    ): IosAnswer {
        val component = named(name) ?: return none(name)
        return IosAnswer(documents.text("pages/${component.page}.md", language))
    }

    /** A component as data: what its page says of it, its declaration, and the types its page documents beside it. */
    fun metadata(
        name: String,
        language: DocumentLanguage
    ): IosAnswer {
        val component = named(name) ?: return none(name)
        val said = documents.spoken(language)
        val data = dataOf(
            "component" to said.written(IosDocuments.COMPONENTS, component.name),
            "declaration" to said.written(IosDocuments.DECLARATIONS, component.name),
            "related" to said.pages[component.page]?.api.orEmpty().filter { it != component.name }
        )
        return IosAnswer(pretty(data), data)
    }

    /** What is answered where no component is called [name]: the ones nearest to it. */
    fun none(name: String): IosAnswer {
        val near = IosSearch.nearest(short(name), library.components.map { short(it.name) })
            .mapNotNull { near -> library.components.firstOrNull { short(it.name) == near }?.name }
            .ifEmpty { shelf.find(name).take(NEAR).map { it.name } }
        return IosAnswer.mistake(
            "No component is called “$name”.${IosAnswer.didYouMean(near)} `search_components` finds one by what it " +
                "is for."
        )
    }

    fun icons(
        question: String?,
        limit: Int,
        language: DocumentLanguage
    ): IosAnswer {
        val found = question?.let { icons.find(it) } ?: library.icons
        val shown = found.take(limit).map { documents.spoken(language).icons[it.name] ?: it }
        val items = shown.map { dataOf("name" to it.name, "description" to it.description) }
        val data = dataOf("total" to found.size, "icons" to items)
        if (found.isEmpty()) {
            val said =
                "No icon is found by “${question.orEmpty()}”. `search_icons` without a query lists them all. An " +
                    "app's own is a `PantrixVector`."
            return IosAnswer(said, data)
        }
        val lines = shown.map { "- `.${it.name}`: ${it.description}" }
        return IosAnswer.list(found.size, "icons", lines, "`PantrixIcon(.check)` draws one.", data)
    }

    companion object {
        /** How much a word weighs by where it is found. */
        const val NAME = 12
        private const val KEYWORDS = 8
        private const val PAGE = 6
        const val DESCRIPTION = 3
        const val NEAR = 5

        private val PRETTY = Json { prettyPrint = true }

        /** [data] as text an assistant reads. */
        fun pretty(data: JsonElement): String = PRETTY.encodeToString(JsonElement.serializer(), data)
    }
}
