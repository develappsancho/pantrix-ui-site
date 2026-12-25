package com.pantrixui.site.core.model

import kotlinx.serialization.Serializable

/**
 * One of the libraries that draw Pantrix's design: the one a reader's project takes, which the site's header switches
 * between. A page that has a text for each shows the chosen one's: its packages, its code and its API.
 *
 * @property key the library's key, the same in every language: what a tag and the reader's own choice are kept by.
 * @property title what the library is written on, by its own name in every language: `Jetpack Compose`.
 * @property shortName the shorter name the header's switch shows.
 * @property project what project it is for, in a few words.
 * @property packageName the package its classes are in, or the module a Swift file imports.
 * @property release its latest release: each library has numbers of its own.
 * @property firstRelease its first version, the one each component its changelog adds nowhere came in.
 * @property compose what its guides were last checked with, which a guide's foot names: the Compose, or the Xcode.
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
    ),

    /** Pantrix UI iOS, for an iOS app in Swift and SwiftUI. */
    Ios(
        key = "ios",
        title = LibraryFacts.IOS_TITLE,
        shortName = "iOS",
        project = Words("An app for iOS alone", "Yalnızca iOS için bir uygulama"),
        packageName = "PantrixComponents",
        release = LibraryFacts.IOS_RELEASE,
        firstRelease = LibraryFacts.IOS_VERSION,
        compose = "Xcode ${LibraryFacts.IOS_XCODE}"
    );

    /** The language an app of its is written in, as code on the site names it: `kotlin`, `swift`. */
    val code: String
        get() = if (this == Ios) "swift" else "kotlin"

    /**
     * Whether the site has a documentation and guides of its own: Pantrix UI iOS has its components and its changelog
     * alone so far, and a reader of it is shown Compose Multiplatform's text elsewhere, which says so ([shownFor]).
     */
    val hasDocs: Boolean
        get() = this != Ios

    /** The library whose text a page is shown in that has none of this one's own. */
    val shownFor: Library
        get() = if (hasDocs) this else Multiplatform

    /** The line that brings [name], of [module], into a file: a class of a package, or a module whole. */
    fun importOf(
        name: String,
        module: String
    ): String = if (this == Ios) "import $module" else "import $module.$name"

    /** What a coding assistant knows it by: its MCP server's name, its skill's and that of the file of its data. */
    val assistants: String
        get() = when (this) {
            Multiplatform -> "pantrix-ui"
            Android -> "pantrix-ui-android"
            Ios -> "pantrix-ui-ios"
        }

    /** Its repository, where its sources and guides are read and its problems reported. */
    val repository: String
        get() = when (this) {
            Multiplatform -> LibraryFacts.REPOSITORY
            Android -> LibraryFacts.ANDROID_REPOSITORY
            Ios -> LibraryFacts.IOS_REPOSITORY
        }

    /** Whether anyone can read the [repository]: the site leads no link to it while it is private. */
    val repositoryIsOpen: Boolean
        get() = when (this) {
            Multiplatform -> LibraryFacts.REPOSITORY_IS_OPEN
            Android, Ios -> true
        }

    /**
     * What a window and a search engine call the page [title] of this library's: `Button` as it is, and
     * `Button · Jetpack Compose`, so that the libraries' pages are told apart.
     */
    fun windowTitle(title: String): String = if (this == Multiplatform) title else "$title · ${this.title}"

    companion object {
        /** The library [key] names, or null for a key the site does not know. */
        fun of(key: String?): Library? = entries.firstOrNull { it.key == key }
    }
}
