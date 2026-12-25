package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.ContentFiles
import com.pantrixui.site.core.model.GuideCatalogue
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import java.io.File

/**
 * Writes the site's guide pages, `<language>/docs/guides/<key>.md` under `--out`, from the library's guides in
 * `--docs`, the `com.pantrixui:mcp` jar, `<language>/android/docs/guides/<key>.md` from Pantrix UI Android's in
 * `--android-docs`, the `com.pantrixui.android:mcp` jar, and `<language>/ios/docs/guides/<key>.md` from Pantrix UI
 * iOS's in `--ios-docs`, the zip of its release ([GuidePages]): every guide of the site's catalogue in both
 * languages, but those the site writes by hand ([HAND_WRITTEN]). The pages are the site's sources and are committed
 * with it: this runs by hand, when a library's guides change (`./gradlew :core:content:writeGuidePages`), not at every
 * build.
 */
fun main(args: Array<String>) {
    val options = args.toList().chunked(2).associate { it.first() to it.last() }
    val out = File(options.getValue("--out"))
    writeGuides(LibraryDocuments(File(options.getValue("--docs"))), Library.Multiplatform, out)
    writeGuides(LibraryDocuments(File(options.getValue("--android-docs")), Library.Android), Library.Android, out)
    writeGuides(LibraryDocuments(File(options.getValue("--ios-docs")), Library.Ios), Library.Ios, out)
}

/** Writes the pages of [library]'s guides, which [documents] hold, under [out]. */
private fun writeGuides(
    documents: LibraryDocuments,
    library: Library,
    out: File
) {
    val texts = Language.entries.associateWith(documents::guides)
    val english = texts.getValue(Language.English)
    val pages = GuidePages(library)
    val written = GuideCatalogue.of(library).filter { it.key !in HAND_WRITTEN.getValue(library) }.onEach { entry ->
        Language.entries.forEach { language ->
            val text = texts.getValue(language)[entry.key]
                ?: error("${library.title}'s library has no guide ${entry.key} in ${language.code}")
            val page = pages.page(
                key = entry.key,
                language = language,
                text = text,
                english = english.getValue(entry.key),
                title = entry.title.of(language)
            )
            val folder = ContentFiles.sourceFolder(language, library)
            File(out, "$folder/docs/guides/${entry.key}.md").apply { parentFile.mkdirs() }.writeText(page)
        }
    }
    println("Wrote ${written.size} guides of ${library.title}, in both languages, to $out")
}

/** The guides whose pages the site writes by hand, by library, and that the library's text does not overwrite. */
internal val HAND_WRITTEN: Map<Library, Set<String>> = mapOf(
    Library.Multiplatform to setOf("keyboard-dismissal"),
    Library.Android to emptySet(),
    Library.Ios to emptySet()
)
