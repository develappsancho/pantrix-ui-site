package com.pantrixui.site.core.model

import kotlinx.serialization.Serializable

/**
 * One of the libraries that draw Pantrix's design: the one a reader's project takes, which the site's header switches
 * between. A page that has a text for each shows the chosen one's: its packages, its code and its API. SwiftUI's is
 * being built, and joins the two once it is out.
 *
 * @property key the library's key, the same in every language: what a tag and the reader's own choice are kept by.
 * @property title what the library is written on, by its own name in every language: `Jetpack Compose`.
 * @property shortName the shorter name the header's switch shows.
 * @property project what project it is for, in a few words.
 * @property packageName the package its classes are in.
 * @property release its latest release: each library has numbers of its own.
 * @property firstRelease its first version, the one each component its changelog adds nowhere came in.
 */
@Serializable
enum class Library(
    val key: String,
    val title: String,
    val shortName: String,
    val project: Words,
    val packageName: String,
    val release: String,
    val firstRelease: String
) {
    /** Pantrix UI, for Compose Multiplatform. */
    Multiplatform(
        key = "multiplatform",
        title = "Compose Multiplatform",
        shortName = "Multiplatform",
        project = Words("Android, iOS, desktop and web", "Android, iOS, masaüstü ve web"),
        packageName = "com.pantrixui",
        release = LibraryFacts.RELEASE,
        firstRelease = LibraryFacts.VERSION
    ),

    /** Pantrix UI Android, for an Android app on Jetpack Compose. */
    Android(
        key = "android",
        title = "Jetpack Compose",
        shortName = "Android",
        project = Words("An app for Android alone", "Yalnızca Android için bir uygulama"),
        packageName = "com.pantrixui.android",
        release = LibraryFacts.ANDROID_RELEASE,
        firstRelease = LibraryFacts.ANDROID_VERSION
    );

    companion object {
        /** The library [key] names, or null for a key the site does not know. */
        fun of(key: String?): Library? = entries.firstOrNull { it.key == key }
    }
}
