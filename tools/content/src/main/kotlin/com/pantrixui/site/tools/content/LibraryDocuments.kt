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
 * `com.pantrixui.android:mcp` under `pantrix-ui-android/`, in one form; and the zip of Pantrix UI iOS's release, whose
 * files are the same and stand at its root. The site reads the changelog and the components' pages from them, in
 * English and in Turkish, so that what it shows is what the library wrote at its last build.
 *
 * @param jar the jar, or the zip.
 * @param library the library whose it is.
 */
internal class LibraryDocuments(
    private val jar: File,
    library: Library = Library.Multiplatform
) {
    /** The library as data by its file's name, which the folder of the documents in a jar is called by too. */
    private val name = library.assistants

    /** What the path of each document starts with: `pantrix-ui/`, and nothing in the zip of Pantrix UI iOS's. */
    private val root = if (library == Library.Ios) "" else "$name/"

    /** The library as data, its version among it: the text of `pantrix-ui.json`. */
    val library: String by lazy { text("$name.json") }

    /** The same in [language]: Pantrix UI iOS has its data in Turkish too, `tr/pantrix-ui-ios.json`. */
    fun library(language: Language): String =
        if (language == Language.English) library else text("${language.code}/$name.json")

    /** The version the documents were written for, without `-SNAPSHOT`: the one the changelog's "Unreleased" is. */
    fun version(): String {
        val written = Json.parseToJsonElement(library).jsonObject.getValue("library").jsonObject
        return written.getValue("version").jsonPrimitive.content.removeSuffix("-SNAPSHOT")
    }

    /** The demo's pages in [language], each taken apart, by its key. */
    fun pages(language: Language): Map<String, LibraryPage> = ZipFile(jar).use { zip ->
        val folder = if (language == Language.English) "${root}pages/" else "$root${language.code}/pages/"
        zip.entries().asSequence()
            .filter { it.name.startsWith(folder) && it.name.endsWith(".md") }
            .associate { entry ->
                entry.name.removePrefix(folder).removeSuffix(".md") to
                    LibraryPage.read(zip.getInputStream(entry).readBytes().decodeToString())
            }
    }

    /** The library's guides for apps in [language], each by its key: `files` for `guides/files.md`. */
    fun guides(language: Language): Map<String, String> = ZipFile(jar).use { zip ->
        val folder = if (language == Language.English) "${root}guides/" else "$root${language.code}/guides/"
        zip.entries().asSequence()
            .filter { it.name.startsWith(folder) && it.name.endsWith(".md") && '/' !in it.name.removePrefix(folder) }
            .associate { entry ->
                entry.name.removePrefix(folder).removeSuffix(".md") to
                    zip.getInputStream(entry).readBytes().decodeToString()
            }
    }

    /** The text of the document at [path], `CHANGELOG.md`, which the jar has. */
    fun text(path: String): String = ZipFile(jar).use { zip ->
        val entry = zip.getEntry("$root$path") ?: error("${jar.name} has no $root$path")
        zip.getInputStream(entry).readBytes().decodeToString()
    }

    companion object {
        /** The changelog in English and in Turkish. */
        const val ENGLISH_CHANGELOG = "CHANGELOG.md"
        const val TURKISH_CHANGELOG = "tr/CHANGELOG.md"
    }
}
