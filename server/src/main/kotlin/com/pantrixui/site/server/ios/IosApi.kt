package com.pantrixui.site.server.ios

import com.pantrixui.site.server.ios.IosSearch.Text
import com.pantrixui.site.server.ios.IosSearch.letters

/** The answers about what Pantrix UI iOS declares: its types and their members, its functions and its modifiers. */
internal class IosApi(private val documents: IosDocuments) {
    /** A declaration as a search finds it: a type, or a [member] of one by the type's name and its own. */
    private class Named(
        val declaration: IosLibrary.Declaration,
        val member: String?
    ) {
        val name = listOfNotNull(declaration.name, member).joinToString(".")
        val kind = if (member == null) declaration.kind else MEMBER

        /** The first paragraph [declaration] says of it, the same one or its Turkish. */
        fun description(declaration: IosLibrary.Declaration): String {
            val said = if (member == null) {
                declaration.description ?: declaration.calls.firstOrNull()?.description
            } else {
                declaration.members.firstOrNull { it.name == member }?.description
            }
            return said.orEmpty().substringBefore("\n\n")
        }
    }

    private val all = documents.library.declarations
    private val named = all.flatMap { declaration ->
        listOf(Named(declaration, null)) + declaration.members.map { Named(declaration, it.name) }
    }
    private val shelf = IosSearch.Shelf(named) { item ->
        val turkish = documents.spoken(DocumentLanguage.Turkish).declarations[item.declaration.name]
        listOf(
            Text(item.member ?: short(item.name), IosComponents.NAME),
            Text(short(item.name), OWNER),
            Text(item.description(item.declaration), IosComponents.DESCRIPTION),
            Text(turkish?.let(item::description).orEmpty(), IosComponents.DESCRIPTION)
        )
    }

    /** What [question] finds, of one [module] or of one [kind] alone where they are given. */
    fun search(
        question: String,
        module: String?,
        kind: String?,
        limit: Int,
        language: DocumentLanguage
    ): IosAnswer {
        val found = shelf.find(question) { item ->
            (module == null || item.declaration.module == module) && (kind == null || item.kind == kind)
        }
        val shown = found.take(limit).map { item ->
            val declaration = documents.spoken(language).declarations[item.declaration.name] ?: item.declaration
            item to IosMarkdown.firstSentence(item.description(declaration))
        }
        val items = shown.map { (item, said) ->
            dataOf(
                "name" to item.name,
                "kind" to item.kind,
                "module" to item.declaration.module,
                "description" to said
            )
        }
        val data = dataOf("total" to found.size, "declarations" to items)
        if (found.isEmpty()) return IosAnswer("Nothing the library declares is found by “$question”.", data)
        return IosAnswer.list(
            found = found.size,
            what = "declarations",
            lines = shown.map { (item, said) ->
                "- `${item.name}` (${item.kind}, `${item.declaration.module}`): $said"
            },
            next = "`get_api` gives a declaration in full: its parameters, its values and what it has.",
            data = data
        )
    }

    /** The declarations called [name], in full; the type of a member for `PantrixSnackbarState.show`. */
    fun declaration(
        name: String,
        language: DocumentLanguage
    ): IosAnswer {
        val wanted = name.trim()
        val found = called(wanted)
        if (found.isEmpty()) {
            val near = IosSearch.nearest(short(wanted), all.map { short(it.name) })
                .mapNotNull { near -> all.firstOrNull { short(it.name) == near }?.name }
                .ifEmpty { shelf.find(wanted).take(IosComponents.NEAR).map { it.name } }
            return IosAnswer.mistake("The library declares nothing called “$wanted”.${IosAnswer.didYouMean(near)}")
        }
        val said = documents.spoken(language)
        val parts = found.map { own ->
            val declaration = said.declarations[own.name] ?: own
            IosMarkdown.text(declaration, language) + "\n\n`import ${own.module}` · `${own.source}`"
        }
        val written = found.mapNotNull { said.written(IosDocuments.DECLARATIONS, it.name) }
        return IosAnswer(parts.joinToString("\n\n"), dataOf("declarations" to written))
    }

    /** By its whole name or the end of it, then by its letters, then by the member a type of it has. */
    private fun called(wanted: String): List<IosLibrary.Declaration> =
        all.filter { it.name == wanted || it.name.endsWith(".$wanted") }
            .ifEmpty { all.filter { letters(short(it.name)) == letters(short(wanted)) } }
            .ifEmpty { if ('.' in wanted) ownersOf(wanted) else emptyList() }

    private fun ownersOf(wanted: String): List<IosLibrary.Declaration> {
        val owner = letters(short(wanted.substringBeforeLast('.')))
        val member = wanted.substringAfterLast('.')
        return all.filter { declaration ->
            letters(short(declaration.name)) == owner &&
                declaration.members.any { it.name.substringBefore('(') == member }
        }
    }

    private companion object {
        /** How much a word of the type weighs, for what the type has. */
        const val OWNER = 8
        const val MEMBER = "member"
    }
}
