package com.pantrixui.site.core.model

import kotlinx.serialization.Serializable

/**
 * One of the libraries that draw Pantrix's design: the one a reader's project takes, which the site's header switches
 * between. A page that has a text for each shows the chosen one's: its packages, its code and its API. The library for
 * SwiftUI is out too, and has a start page alone, [Route.Ios]: it joins the two once the site has its pages.
 *
 * @property key the library's key, the same in every language: what a tag and the reader's own choice are kept by.
 * @property title what the library is written on, by its own name in every language: `Jetpack Compose`.
 * @property shortName the shorter name the header's switch shows.
 * @property project what project it is for, in a few words.
 * @property packageName the package its classes are in.
 * @property release its latest release: each library has numbers of its own.
 * @property firstRelease its first version, the one each component its changelog adds nowhere came in.
 * @property compose the Compose its guides were last checked with, which a guide's foot names.
 */
@Serializable
enum class Library(
    val key: String,
    val title: String,
    val shortName: String,
    val project: Words,
    val packageName: String,
    val release: String,
    val firstRelease: String,
    val compose: String
) {
    /** Pantrix UI, for Compose Multiplatform. */
    Multiplatform(
        key = "multiplatform",
        title = "Compose Multiplatform",
        shortName = "Multiplatform",
        project = Words("Android, iOS, desktop and web", "Android, iOS, masaüstü ve web"),
        packageName = "com.pantrixui",
        release = LibraryFacts.RELEASE,
        firstRelease = LibraryFacts.VERSION,
        compose = "Compose Multiplatform ${LibraryFacts.COMPOSE_VERSION}"
    ),

    /** Pantrix UI Android, for an Android app on Jetpack Compose. */
    Android(
        key = "android",
        title = "Jetpack Compose",
        shortName = "Android",
        project = Words("An app for Android alone", "Yalnızca Android için bir uygulama"),
        packageName = "com.pantrixui.android",
        release = LibraryFacts.ANDROID_RELEASE,
        firstRelease = LibraryFacts.ANDROID_VERSION,
        compose = "Compose BOM ${LibraryFacts.ANDROID_COMPOSE_BOM}"
    );

    /** What a coding assistant knows it by: its MCP server's name, its skill's and that of the file of its data. */
    val assistants: String
        get() = when (this) {
            Multiplatform -> "pantrix-ui"
            Android -> "pantrix-ui-android"
        }

    /** Its repository, where its sources and guides are read and its problems reported. */
    val repository: String
        get() = when (this) {
            Multiplatform -> LibraryFacts.REPOSITORY
            Android -> LibraryFacts.ANDROID_REPOSITORY
        }

    /** Whether anyone can read the [repository]: the site leads no link to it while it is private. */
    val repositoryIsOpen: Boolean
        get() = when (this) {
            Multiplatform -> LibraryFacts.REPOSITORY_IS_OPEN
            Android -> true
        }

    /**
     * What a window and a search engine call the page [title] of this library's: `Button` as it is, and
     * `Button · Jetpack Compose`, so that the two libraries' pages are told apart.
     */
    fun windowTitle(title: String): String = if (this == Multiplatform) title else "$title · ${this.title}"

    companion object {
        /** The library [key] names, or null for a key the site does not know. */
        fun of(key: String?): Library? = entries.firstOrNull { it.key == key }
    }
}
