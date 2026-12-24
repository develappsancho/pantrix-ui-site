package com.pantrixui.site.core.model

import kotlinx.serialization.json.Json

/**
 * Where the content tool writes a page and where the app reads it, and the JSON both use: one place, so that the
 * two cannot part.
 */
object ContentFiles {
    /** The JSON a page is written in: no empty fields, and a field the reader does not know yet is passed over. */
    val json: Json = Json {
        encodeDefaults = false
        explicitNulls = false
        ignoreUnknownKeys = true
    }

    /**
     * The file of the page at [path] in [language], among the app's resources:
     * `files/content/en/docs/installation.json`, and `files/content/en/index.json` for the landing page.
     */
    fun pageFile(
        language: Language,
        path: String
    ): String {
        val name = path.trim('/').ifEmpty { "index" }
        return "files/content/${language.code}/$name.json"
    }

    /** The file of [library]'s changelog in [language]: `files/content/en/releases.json`. */
    fun changelogFile(
        language: Language,
        library: Library = Library.Multiplatform
    ): String = "${folderOf(language, library)}/releases.json"

    /**
     * The file of [library]'s components in [language], by group: `files/content/en/components.json`, and
     * `files/content/en/android/components.json` for Jetpack Compose's.
     */
    fun componentIndexFile(
        language: Language,
        library: Library = Library.Multiplatform
    ): String = "${folderOf(language, library)}/components.json"

    /**
     * The file of the page of the component [key] of [library] in [language]:
     * `files/content/en/components/text-area.json`.
     */
    fun componentFile(
        language: Language,
        key: String,
        library: Library = Library.Multiplatform
    ): String = "${folderOf(language, library)}/components/$key.json"

    /** The file of what the site's search finds in [language] and [library]: `files/content/en/search.json`. */
    fun searchFile(
        language: Language,
        library: Library = Library.Multiplatform
    ): String = "${folderOf(language, library)}/search.json"

    /** The file of the apps built with Pantrix UI in [language]: `files/content/en/references.json`. */
    fun referencesFile(language: Language): String = "files/content/${language.code}/references.json"

    /** The file of how long each guide of [library] takes to read, by its key, the same in every language. */
    fun guideMinutesFile(library: Library = Library.Multiplatform): String =
        "files/content/guide-minutes" + if (library == Library.Multiplatform) ".json" else "-${library.key}.json"

    /**
     * The folder of [library]'s own pages in [language] among the site's sources: `en`, and `en/android` for Pantrix
     * UI Android. Compose Multiplatform's stand at the language's root, as the pages of no library do.
     */
    fun sourceFolder(
        language: Language,
        library: Library
    ): String = language.code + if (library == Library.Multiplatform) "" else "/${library.key}"

    /** The folder of [library]'s own files in [language] among the app's resources. */
    private fun folderOf(
        language: Language,
        library: Library
    ): String = "files/content/${sourceFolder(language, library)}"
}
