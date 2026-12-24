package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import java.io.File

/**
 * The examples the site writes itself, in place of the demo's, for a component its page shows better with examples of
 * its own: `content/examples/<language>/<key>.md`, the key that of the component's page. A file is written as a page
 * of the library's documents writes its examples: a title, then under `## Examples` each example's `###` title, what
 * it says and its code. Each file is there in both languages, with as many examples in each, or the build stops
 * saying which is not.
 */
internal object SiteExamples {
    /** The folder of the examples in the site's `content`. */
    const val FOLDER = "examples"

    /** The examples under [folder], each language's by the key of the component's page; none where it is not. */
    fun read(folder: File): Map<Language, Map<String, LibraryPage>> {
        val read = Language.entries.associateWith { language ->
            File(folder, language.code).listFiles { file -> file.extension == "md" }.orEmpty()
                .associate { file -> file.nameWithoutExtension to LibraryPage.read(file.readText()) }
        }
        val english = read.getValue(Language.English)
        read.forEach { (language, pages) ->
            check(pages.keys == english.keys) {
                "$FOLDER/${language.code} has examples of ${pages.keys.sorted()}, and the English of " +
                    "${english.keys.sorted()}"
            }
            pages.forEach { (key, page) ->
                val count = english.getValue(key).examples.size
                check(page.examples.size == count) {
                    "$FOLDER/${language.code}/$key.md has ${page.examples.size} examples, and the English $count"
                }
            }
        }
        return read
    }

    /**
     * [examples] for [library]: the same code, its imports from that library's packages. The site runs its examples,
     * so their code calls nothing the libraries tell apart, as an app's resources are.
     */
    fun of(
        library: Library,
        examples: Map<Language, Map<String, LibraryPage>>
    ): Map<Language, Map<String, LibraryPage>> = examples.mapValues { (_, pages) ->
        pages.mapValues { (_, page) ->
            page.copy(
                examples = page.examples.map { example ->
                    example.copy(imports = example.imports.map { it.inPackagesOf(library) })
                }
            )
        }
    }

    /** [this], a name an example imports, in [library]'s packages where it is one of Pantrix UI's. */
    private fun String.inPackagesOf(library: Library): String =
        if (startsWith(PANTRIX)) library.packageName + "." + removePrefix(PANTRIX) else this

    private val PANTRIX = Library.Multiplatform.packageName + "."
}
