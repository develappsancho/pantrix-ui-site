package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.zip.ZipFile

/**
 * A library's documents for coding assistants, as its `mcp` jar carries them: `com.pantrixui:mcp` under `pantrix-ui/`,
 * `com.pantrixui.android:mcp` under `pantrix-ui-android/`, in one form. The site reads the changelog and the
 * components' pages from them, in English and in Turkish, so that what it shows is what the library wrote at its last
 * build.
 *
 * @param jar the jar.
 * @param library the library whose jar it is.
 */
internal class LibraryDocuments(
    private val jar: File,
    library: Library = Library.Multiplatform
) {
    /** The folder of the documents in the jar, and the name of the library as data in it. */
    private val root = if (library == Library.Android) "$ROOT-${library.key}" else ROOT

    /** The library as data, its version among it: the text of `pantrix-ui.json`. */
    val library: String by lazy { text("$root.json") }

    /** The version the documents were written for, without `-SNAPSHOT`: the one the changelog's "Unreleased" is. */
    fun version(): String {
        val written = Json.parseToJsonElement(library).jsonObject.getValue("library").jsonObject
        return written.getValue("version").jsonPrimitive.content.removeSuffix("-SNAPSHOT")
    }

    /** The demo's pages in [language], each taken apart, by its key. */
    fun pages(language: Language): Map<String, LibraryPage> = ZipFile(jar).use { zip ->
        val folder = if (language == Language.English) "$root/pages/" else "$root/${language.code}/pages/"
        zip.entries().asSequence()
            .filter { it.name.startsWith(folder) && it.name.endsWith(".md") }
            .associate { entry ->
                entry.name.removePrefix(folder).removeSuffix(".md") to
                    LibraryPage.read(zip.getInputStream(entry).readBytes().decodeToString())
            }
    }

    /** The library's guides for apps in [language], each by its key: `files` for `guides/files.md`. */
    fun guides(language: Language): Map<String, String> = ZipFile(jar).use { zip ->
        val folder = if (language == Language.English) "$root/guides/" else "$root/${language.code}/guides/"
        zip.entries().asSequence()
            .filter { it.name.startsWith(folder) && it.name.endsWith(".md") && '/' !in it.name.removePrefix(folder) }
            .associate { entry ->
                entry.name.removePrefix(folder).removeSuffix(".md") to
                    zip.getInputStream(entry).readBytes().decodeToString()
            }
    }

    /** The text of the document at [path], `CHANGELOG.md`, which the jar has. */
    fun text(path: String): String = ZipFile(jar).use { zip ->
        val entry = zip.getEntry("$root/$path") ?: error("${jar.name} has no $root/$path")
        zip.getInputStream(entry).readBytes().decodeToString()
    }

    companion object {
        /** The folder of Pantrix UI's documents in its jar; another library's is this with its own key after it. */
        private const val ROOT = "pantrix-ui"

        /** The changelog in English and in Turkish. */
        const val ENGLISH_CHANGELOG = "CHANGELOG.md"
        const val TURKISH_CHANGELOG = "tr/CHANGELOG.md"
    }
}
