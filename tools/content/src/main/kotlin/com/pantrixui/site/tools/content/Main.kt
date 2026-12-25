package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Changelog
import com.pantrixui.site.core.model.ComponentGroups
import com.pantrixui.site.core.model.ComponentIndex
import com.pantrixui.site.core.model.ComponentPage
import com.pantrixui.site.core.model.ContentFiles
import com.pantrixui.site.core.model.GuideCatalogue
import com.pantrixui.site.core.model.GuideTopic
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Page
import com.pantrixui.site.core.model.References
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.SearchIndex
import com.pantrixui.site.core.routing.SiteRoutes
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import java.io.File
import kotlin.math.ceil

/**
 * Writes the site's content for the app under `--out`: each page of `--pages` (`<language>/<path>.md`), the guides
 * among them with how long each takes to read; and of each library, from its documents in `--docs`, the
 * `com.pantrixui:mcp` jar, in `--android-docs`, the `com.pantrixui.android:mcp` jar, and in `--ios-docs`, the zip of
 * Pantrix UI iOS's release, the changelog and the components, their list and each one's page, and what the site's
 * search finds, in both languages. A component the
 * site writes examples of its own for, under `--pages`' `examples` ([SiteExamples]), shows those. The apps built
 * with Pantrix UI come from `--pages`' `references.json` ([ReferencesReader]), one file a language. A page names the
 * site's own address as `{{site}}`, written as `--site` gives it, and how many components the library has as
 * `{{components}}` ([LibraryFacts.COMPONENTS], which the build counts in the same jar). What `--out` held before is
 * replaced, so that a page taken out of the site is gone from it too.
 */
fun main(args: Array<String>) {
    val options = args.toList().chunked(2).associate { it.first() to it.last() }
    val folder = File(options.getValue("--pages"))
    val documents = mapOf(
        Library.Multiplatform to LibraryDocuments(File(options.getValue("--docs"))),
        Library.Android to LibraryDocuments(File(options.getValue("--android-docs")), Library.Android),
        Library.Ios to LibraryDocuments(File(options.getValue("--ios-docs")), Library.Ios)
    )
    val out = File(options.getValue("--out"))
    val guides = Library.entries.map { SiteGuides.read(folder, it) }
    val writer = ContentWriter(out)
    val sitePages = SitePages.read(folder, options.getValue("--site"))
        .map { page -> guides.fold(page) { read, ofLibrary -> ofLibrary.withCatalogue(ofLibrary.withMinutes(read)) } }
    checkEachLibraryHasItsPages(sitePages)
    val written = writer.write(sitePages)
    guides.forEach { writer.writeMinutes(it.minutes, it.library) }
    val siteExamples = SiteExamples.read(File(folder, SiteExamples.FOLDER))
    val every = ComponentList.read(documents.getValue(Library.Multiplatform).library)
    val components = documents.map { (library, ofLibrary) ->
        val changelogs = changelogsOf(ofLibrary)
        val upcoming = ofLibrary.version()
        writer.writeChangelogs(changelogs.values.map { it.copy(upcoming = upcoming) }, library)
        val (read, api) = componentsOf(library, ofLibrary, every, changelogs, siteExamples)
        val indexes = Language.entries.associateWith(read::index)
        val pages = Language.entries.associateWith(read::pages)
        val search = SearchIndexer(api, sitePages, indexes, pages, library)
        Language.entries.forEach { language ->
            writer.writeComponents(indexes.getValue(language), pages.getValue(language), library)
            writer.writeSearch(search.index(language), library)
        }
        library to read
    }.toMap()
    val functions = components.getValue(Library.Multiplatform).functions
    Language.entries.forEach { writer.writeReferences(it, ReferencesReader.read(folder, it, functions)) }
    println(
        "Wrote ${written.size} pages, ${guides.sumOf { it.minutes.size }} guides among them, and the changelog and " +
            "${LibraryFacts.COMPONENTS} components of each library to $out"
    )
}

/**
 * Stops the build where a page the site has for each library ([SiteRoutes.hasLibraries]) is written for one of them
 * and not for another that has it, or a page stands under a library at an address the site has no page for.
 */
private fun checkEachLibraryHasItsPages(pages: List<Page>) {
    val written = pages.map { page -> page.language to SiteRoutes.locationOf(page.path) }
    val lost = pages.map { it.path }.filter { SiteRoutes.locationOf(it).route is Route.NotFound }
    check(lost.isEmpty()) { "The site has no page at $lost" }
    val alone = written.filter { (_, location) -> SiteRoutes.hasLibraries(location.route) }
        .groupBy { (language, location) -> language to location.route }
        .filter { (page, of) -> of.size < Library.entries.count { SiteRoutes.hasPageOf(page.second, it) } }.keys
    check(alone.isEmpty()) { "Pages not written for each library that has them: $alone" }
}

/** The changelog [documents] hold, in each language. */
private fun changelogsOf(documents: LibraryDocuments): Map<Language, Changelog> {
    val english = ChangelogReader(Language.English).read(documents.text(LibraryDocuments.ENGLISH_CHANGELOG))
    val turkish = ChangelogReader(Language.Turkish, english).read(documents.text(LibraryDocuments.TURKISH_CHANGELOG))
    return mapOf(Language.English to english, Language.Turkish to turkish)
}

/**
 * The components of [library], read from its [documents], and its declarations: Pantrix UI iOS's by the components of
 * the library for [every] platform, which it has under the same names. The site says one count of components for
 * every library, so the build stops where a library has another.
 */
private fun componentsOf(
    library: Library,
    documents: LibraryDocuments,
    every: ComponentList,
    changelogs: Map<Language, Changelog>,
    siteExamples: Map<Language, Map<String, LibraryPage>>
): Pair<ComponentReader, LibraryApi> {
    val (listed, pages, api) = if (library == Library.Ios) {
        val swift = SwiftLibrary(documents)
        val own = swift.components(every)
        Triple(own, swift.pages, LibraryApi.ofSwift(documents.library, own))
    } else {
        Triple(
            ComponentList.read(documents.library),
            Language.entries.associateWith(documents::pages),
            LibraryApi.ofKotlin(documents.library)
        )
    }
    val components = ComponentReader(
        components = listed,
        pages = pages,
        changelogs = changelogs,
        siteExamples = SiteExamples.of(library, siteExamples),
        library = library
    )
    check(components.functions.size == LibraryFacts.COMPONENTS) {
        "${library.title}'s library lists ${components.functions.size} components, and the site says " +
            "${LibraryFacts.COMPONENTS}"
    }
    return components to api
}

/**
 * The pages the site writes itself, from a folder of `<language>/<path>.md` files. A page names the site's own address
 * as [SITE]: it is written as [site] gives it, so that a new address is one line of `gradle.properties`. It names how
 * many components the library has as [COMPONENTS], so that a release with more says so on every page, and how many
 * groups the site shows them in as [GROUPS], a word in the page's language.
 */
internal object SitePages {
    /** How a page names the site's own address: `{{site}}/mcp`. */
    const val SITE = "{{site}}"

    /** How a page names how many components the library has: `{{components}} components`. */
    const val COMPONENTS = "{{components}}"

    /** How a page names how many groups the site shows the components in, as a word: `in {{groups}} groups`. */
    const val GROUPS = "{{groups}}"

    /** [text] with the library's count of components where it names it. */
    fun withCount(text: String): String = text.replace(COMPONENTS, LibraryFacts.COMPONENTS.toString())

    /** [text], a page in [language], with the counts it names: its components', and its groups' as a word. */
    fun withCounts(
        text: String,
        language: Language
    ): String = withCount(text).replace(GROUPS, inWords(ComponentGroups.keys.size, language))

    /** [count] as a word in [language], as a page writes a number up to twelve: "eight", "sekiz"; its digits above. */
    fun inWords(
        count: Int,
        language: Language
    ): String {
        val words = if (language == Language.Turkish) TURKISH_NUMBERS else ENGLISH_NUMBERS
        return words.getOrNull(count - 1) ?: count.toString()
    }

    private val ENGLISH_NUMBERS = listOf(
        "one",
        "two",
        "three",
        "four",
        "five",
        "six",
        "seven",
        "eight",
        "nine",
        "ten",
        "eleven",
        "twelve"
    )
    private val TURKISH_NUMBERS = listOf(
        "bir",
        "iki",
        "üç",
        "dört",
        "beş",
        "altı",
        "yedi",
        "sekiz",
        "dokuz",
        "on",
        "on bir",
        "on iki"
    )

    fun read(
        folder: File,
        site: String
    ): List<Page> = Language.entries.flatMap { language ->
        val root = File(folder, language.code)
        root.walkTopDown().filter { it.isFile && it.extension == "md" }.sortedBy { it.path }.map { file ->
            val name = file.relativeTo(root).invariantSeparatorsPath.removeSuffix(".md")
            val path = if (name == "index") "/" else "/$name"
            PageReader(language, path).read(withCounts(file.readText().replace(SITE, site), language))
        }.toList()
    }
}

/**
 * The guides of [library] the site writes itself, `<language>/docs/guides/<key>.md`, Pantrix UI Android's in
 * `<language>/android/docs/guides` and Pantrix UI iOS's in `<language>/ios/docs/guides`: each is one the site lists
 * ([GuideCatalogue]), under the name it lists it by, in both languages, or the build stops saying which is not. How
 * long a guide takes to read is counted on its English, and is the same in both.
 *
 * @property library the library whose guides they are.
 * @property minutes how long each guide takes to read, by its key.
 */
internal class SiteGuides(
    val library: Library,
    val minutes: Map<String, Int>
) {
    private val folder = folderOf(library)

    /** [page] with how long it takes to read, where it is a guide of [library]. */
    fun withMinutes(page: Page): Page {
        if (!page.path.startsWith(folder)) return page
        val key = page.path.removePrefix(folder)
        val entry = checkNotNull(GuideCatalogue.of(key, library)) {
            "The site lists no guide of ${library.title} called $key: add it to GuideCatalogue"
        }
        check(page.title == entry.title.of(page.language)) {
            "The guide $key in ${page.language.code} is called \"${page.title}\"; GuideCatalogue calls it " +
                "\"${entry.title.of(page.language)}\""
        }
        return page.copy(minutes = minutes.getValue(key))
    }

    /**
     * [page] as it is copied, where it is the guides page of [library]: its head, then each topic with its guides,
     * linked and with what each answers, as the page lists them from [GuideCatalogue].
     */
    fun withCatalogue(page: Page): Page {
        if (page.path != folder.trimEnd('/')) return page
        val prefix = if (page.language == Language.English) "" else "/${page.language.code}"
        val topics = GuideTopic.entries.joinToString("\n\n") { topic ->
            val guides = GuideCatalogue.of(library).filter { it.topic == topic }.joinToString("\n") { guide ->
                "- [${guide.title.of(page.language)}]($prefix$folder${guide.key}): ${guide.summary.of(page.language)}"
            }
            "## ${topic.title.of(page.language)}\n\n${topic.note(library).of(page.language)}\n\n$guides"
        }
        return page.copy(markdown = listOfNotNull(page.markdown, topics).joinToString("\n\n"))
    }

    companion object {
        /** Where the pages of [library]'s guides are, in no language: `/docs/guides/`, `/android/docs/guides/`. */
        fun folderOf(library: Library): String = SiteRoutes.pathOf(Route.Guides, library) + "/"

        /** How many words a reader reads in a minute, what a guide's time to read is counted by. */
        private const val WORDS_A_MINUTE = 200.0

        private val FENCED_CODE = Regex("```.*?```", RegexOption.DOT_MATCHES_ALL)
        private val WORD = Regex("""\w+""")

        /** The guides of [library] in [folder]: every one there in both languages, or the build stops. */
        fun read(
            folder: File,
            library: Library
        ): SiteGuides {
            fun keys(language: Language) = File(folder, "${language.code}${folderOf(library)}").listFiles().orEmpty()
                .filter { it.extension == "md" }.associate { it.nameWithoutExtension to it }
            val english = keys(Language.English)
            val turkish = keys(Language.Turkish)
            check(english.keys == turkish.keys) {
                "Guides of ${library.title} in one language only: " +
                    "${(english.keys - turkish.keys) + (turkish.keys - english.keys)}"
            }
            val unwritten = GuideCatalogue.of(library).map { it.key } - english.keys
            if (unwritten.isNotEmpty()) {
                println("Guides of ${library.title} the site lists and has not written yet: $unwritten")
            }
            return SiteGuides(library, english.mapValues { (_, file) -> minutesOf(file.readText()) }.toSortedMap())
        }

        /** How many minutes [source], a guide, takes to read: its words outside its code, at least one minute. */
        fun minutesOf(source: String): Int {
            val words = WORD.findAll(FENCED_CODE.replace(source, "")).count()
            return maxOf(1, ceil(words / WORDS_A_MINUTE).toInt())
        }
    }
}

/** Writes the content where the app reads it. */
internal class ContentWriter(private val out: File) {
    /** Writes [pages], in place of everything written before. */
    fun write(pages: List<Page>): List<File> {
        out.deleteRecursively()
        return pages.map { page ->
            File(out, ContentFiles.pageFile(page.language, page.path)).apply {
                parentFile.mkdirs()
                writeText(ContentFiles.json.encodeToString(Page.serializer(), page))
            }
        }
    }

    /** Writes how long each guide of [library] takes to read, by its key. */
    fun writeMinutes(
        minutes: Map<String, Int>,
        library: Library
    ) {
        File(out, ContentFiles.guideMinutesFile(library)).apply { parentFile.mkdirs() }.writeText(
            ContentFiles.json.encodeToString(MapSerializer(String.serializer(), Int.serializer()), minutes)
        )
    }

    /** Writes [library]'s components in a language, [index], and each one's page of [pages]. */
    fun writeComponents(
        index: ComponentIndex,
        pages: List<ComponentPage>,
        library: Library
    ) {
        File(out, ContentFiles.componentIndexFile(index.language, library)).apply { parentFile.mkdirs() }
            .writeText(ContentFiles.json.encodeToString(ComponentIndex.serializer(), index))
        pages.forEach { page ->
            File(out, ContentFiles.componentFile(page.language, page.card.key, library)).apply { parentFile.mkdirs() }
                .writeText(ContentFiles.json.encodeToString(ComponentPage.serializer(), page))
        }
    }

    /** Writes what the site's search finds in one language, for a reader of [library]. */
    fun writeSearch(
        index: SearchIndex,
        library: Library
    ) {
        File(out, ContentFiles.searchFile(index.language, library)).apply { parentFile.mkdirs() }
            .writeText(ContentFiles.json.encodeToString(SearchIndex.serializer(), index))
    }

    /** Writes the apps built with Pantrix UI in [language]. */
    fun writeReferences(
        language: Language,
        references: References
    ) {
        File(out, ContentFiles.referencesFile(language)).apply { parentFile.mkdirs() }
            .writeText(ContentFiles.json.encodeToString(References.serializer(), references))
    }

    /** Writes each of [changelogs], [library]'s, one a language. */
    fun writeChangelogs(
        changelogs: List<Changelog>,
        library: Library
    ) {
        changelogs.forEach { changelog ->
            File(out, ContentFiles.changelogFile(changelog.language, library)).apply { parentFile.mkdirs() }
                .writeText(ContentFiles.json.encodeToString(Changelog.serializer(), changelog))
        }
    }
}
