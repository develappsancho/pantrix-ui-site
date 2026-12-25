package com.pantrixui.site.server.ios

/** The library's data as Markdown, as its documents write it: a declaration in full, and an example with its code. */
internal object IosMarkdown {
    /** The documents' own words, which are neither the demo's nor the library's. */
    private class Words(
        val returns: String,
        val standard: String,
        val demoNames: String
    )

    private val Said = mapOf(
        DocumentLanguage.English to
            Words("Returns", "default", "Names in this code that are the demo's and not the library's:"),
        DocumentLanguage.Turkish to
            Words("Döndürdüğü", "varsayılan", "Bu kodda kütüphanenin değil demonun olan adlar:")
    )

    /** [example]: its title, what it says, its code with its imports as a file has it, and the demo's names in it. */
    fun text(
        example: IosLibrary.Example,
        language: DocumentLanguage
    ): String = listOfNotNull(
        "# ${example.title}",
        example.description,
        code(example.imports.joinToString("") { "import $it\n" } + "\n${example.code}"),
        example.ownNames.takeIf { it.isNotEmpty() }?.let { own ->
            (listOf(Said.getValue(language).demoNames, "") + own.map { "- `${it.name}`: ${it.description}" })
                .joinToString("\n")
        }
    ).joinToString(BLANK)

    /** [declaration]: what it is, how it is written, each way to make it with its parameters, and what it has. */
    fun text(
        declaration: IosLibrary.Declaration,
        language: DocumentLanguage
    ): String {
        val words = Said.getValue(language)
        val own = listOfNotNull(
            "## `${declaration.name}`",
            declaration.description,
            declaration.signature?.let(::code)
        )
        val members = declaration.members.joinToString("\n", transform = ::line)
        return (own + declaration.calls.flatMap { text(it, words) } + members)
            .filter { it.isNotEmpty() }
            .joinToString(BLANK)
    }

    private fun text(
        call: IosLibrary.Call,
        words: Words
    ): List<String> = listOfNotNull(
        call.description,
        code(call.signature),
        call.parameters.joinToString("\n") { parameter ->
            val standard = parameter.standard?.let { ", ${words.standard} `$it`" }.orEmpty()
            val said = if (parameter.description.isEmpty()) "" else ": ${parameter.description}"
            "- `${parameter.name}` (`${parameter.type}`$standard)$said"
        },
        call.returns?.let { "${words.returns}: $it" }
    )

    /** A member on a line. Its own code is in the API of its module, not in a list. */
    private fun line(member: IosLibrary.Member): String {
        val type = member.type?.let { " (`$it`)" }.orEmpty()
        val said = member.description.split(BLANK).filterNot { it.startsWith(FENCE) }.joinToString(" ")
        return "- `${member.name}`$type: ${said.replace('\n', ' ')}"
    }

    /** The first sentence of [text]: what a list has room for. */
    fun firstSentence(text: String): String {
        val paragraph = text.substringBefore(BLANK)
        return SENTENCE_END.find(paragraph)?.let { paragraph.substring(0, it.range.first) + "." } ?: paragraph
    }

    /** The part of [text] under [title], a heading of the second level, up to the next one, or null for none. */
    fun section(
        title: String,
        text: String
    ): String? {
        val start = text.indexOf("$title\n")
        if (start < 0) return null
        return "$title\n${text.substring(start + title.length + 1).substringBefore("\n$HEADING")}".trim()
    }

    private fun code(text: String) = "${FENCE}swift\n$text\n$FENCE"

    const val FENCE = "```"
    const val HEADING = "## "
    private const val BLANK = "\n\n"
    private val SENTENCE_END = Regex("""[.!?:](?=\s|\z)""")
}
