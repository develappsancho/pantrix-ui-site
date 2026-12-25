package com.pantrixui.site.core.routing

import com.pantrixui.site.core.model.GuideCatalogue
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route

/**
 * The one table of the site's addresses: what a route's path is, and what route a path is. The app's navigation,
 * the browser's history, the static pages and the sitemap all read it, so that an address cannot mean one page in
 * one place and another elsewhere.
 */
object SiteRoutes {
    /** The path of [route] in no language: `/docs/installation`. */
    fun pathOf(route: Route): String = when (route) {
        Route.Home -> "/"
        Route.Android -> "/$ANDROID"
        Route.Ios -> "/ios"
        is Route.Doc -> "/docs/${route.slug}"
        Route.Guides -> "/docs/guides"
        is Route.Guide -> "/docs/guides/${route.key}"
        Route.Components -> "/components"
        is Route.Component -> "/components/${route.key}"
        Route.Foundations -> "/foundations"
        Route.Adaptive -> "/adaptive"
        Route.Theme -> "/theme"
        Route.Ai -> "/ai"
        Route.Ask -> "/ai/ask"
        Route.Roadmap -> "/roadmap"
        Route.Download -> "/download"
        Route.Changelog -> "/changelog"
        Route.References -> "/references"
        is Route.NotFound -> route.path
    }

    /** The route [path] names, in no language; [Route.NotFound] when the site has no page there. */
    fun routeOf(path: String): Route {
        val parts = path.substringBefore('?').substringBefore('#').split('/').filter { it.isNotEmpty() }
        val guide = parts.keyUnder("docs", "guides")
        val doc = parts.keyUnder("docs")
        val component = parts.keyUnder("components")
        return when {
            parts.isEmpty() -> Route.Home
            parts == listOf("docs", "guides") -> Route.Guides
            guide != null -> Route.Guide(guide)
            doc != null -> Route.Doc(doc)
            parts == listOf("components") -> Route.Components
            parts == listOf("ai", "ask") -> Route.Ask
            component != null -> Route.Component(component)
            parts.size == 1 -> SINGLE[parts[0]] ?: Route.NotFound(path)
            else -> Route.NotFound(path)
        }
    }

    /**
     * Whether [route] is a page the site has for each library, with its own packages, code and API: the documentation,
     * the components, the guides and the changelog. Such a page's address names the library, so that a link to it opens
     * in the library it was shared in. Any other page is one page whatever library the reader has chosen, and so is a
     * guide that Pantrix UI Android has none of, one about a browser's fonts.
     */
    fun hasLibraries(route: Route): Boolean = when (route) {
        Route.Components, is Route.Component, Route.Guides, Route.Changelog -> true
        is Route.Doc -> route.slug in LIBRARY_DOCS
        is Route.Guide -> GuideCatalogue.of(route.key, Library.Android) != null
        else -> false
    }

    /** The path of [route] in [library], in no language: `/components/button`, `/android/components/button`. */
    fun pathOf(
        route: Route,
        library: Library
    ): String = if (library == Library.Android && hasLibraries(route)) "/$ANDROID${pathOf(route)}" else pathOf(route)

    /**
     * The address of [route] in [language], for [library] where the page is one of each: English and Compose
     * Multiplatform have no prefix, `/tr/docs/installation` is Turkish and `/tr/android/components/button` is the
     * button of Jetpack Compose in Turkish.
     */
    fun addressOf(
        route: Route,
        language: Language,
        library: Library = Library.Multiplatform
    ): String {
        val path = pathOf(route, library)
        return when {
            language == Language.English -> path
            path == "/" -> "/${language.code}"
            else -> "/${language.code}$path"
        }
    }

    /**
     * The library [href], a link of the site's own, names by itself: a link says which page and no more, and opens it
     * in the reader's library, but for one that leads from a page of the one library to the other's, under `/android`.
     */
    fun libraryNamedBy(href: String): Library? = locationOf(href).library?.takeIf { it != Library.Multiplatform }

    /**
     * What [address] asks for: its language, from its first segment, its route, and the library whose page it is,
     * where the page is one of a library.
     */
    fun locationOf(address: String): SiteLocation {
        val path = address.substringBefore('?').substringBefore('#')
        val first = path.split('/').firstOrNull { it.isNotEmpty() }
        val language = Language.entries.firstOrNull { it != Language.English && it.code == first }
        return if (language == null) {
            locationOf(path, Language.English)
        } else {
            locationOf(path.removePrefix("/${language.code}").ifEmpty { "/" }, language)
        }
    }

    /** What [path], without its language's prefix, asks for in [language]. */
    private fun locationOf(
        path: String,
        language: Language
    ): SiteLocation {
        val ofAndroid = path.removePrefix("/$ANDROID/").takeIf { it != path }?.let { routeOf("/$it") }
        val route = routeOf(path)
        return when {
            ofAndroid != null && hasLibraries(ofAndroid) -> SiteLocation(language, ofAndroid, Library.Android)
            route == Route.Android -> SiteLocation(language, route, Library.Android)
            hasLibraries(route) -> SiteLocation(language, route, Library.Multiplatform)
            else -> SiteLocation(language, route)
        }
    }

    /** The first segment of the addresses of Pantrix UI Android: its start page's, and its own pages'. */
    private const val ANDROID = "android"

    /**
     * The documentation's pages that each library has a text of its own for: all but detekt's settings, which are files
     * of Compose Multiplatform's repository.
     */
    private val LIBRARY_DOCS = setOf(
        "introduction",
        "installation",
        "theming",
        "platforms",
        "forms",
        "testing",
        "ai-assistants",
        "compatibility"
    )

    private val SINGLE: Map<String, Route> = mapOf(
        ANDROID to Route.Android,
        "ios" to Route.Ios,
        "foundations" to Route.Foundations,
        "adaptive" to Route.Adaptive,
        "theme" to Route.Theme,
        "ai" to Route.Ai,
        "roadmap" to Route.Roadmap,
        "download" to Route.Download,
        "changelog" to Route.Changelog,
        "references" to Route.References
    )

    /** The key of a path that is [prefix] and one key more, `docs/installation` under `docs`; null for any other. */
    private fun List<String>.keyUnder(vararg prefix: String): String? =
        takeIf { size == prefix.size + 1 && subList(0, prefix.size) == prefix.asList() }?.last()?.takeIf { it.isKey() }

    /** A key the site writes: small letters, digits and hyphens, as `text-area` and `keyboard-dismissal` are. */
    private fun String.isKey(): Boolean = isNotEmpty() && all { it in 'a'..'z' || it in '0'..'9' || it == '-' }
}

/**
 * The start page of [this] library, which the site's name in the header leads to while it is the one chosen: the
 * landing page, which is Compose Multiplatform's, or that of Pantrix UI Android.
 */
val Library.startPage: Route
    get() = when (this) {
        Library.Multiplatform -> Route.Home
        Library.Android -> Route.Android
    }

/**
 * What an address asks for.
 *
 * @property language the language its pages are in.
 * @property route the page.
 * @property library the library whose page it is, or null for a page that is of none: the reader's choice stands.
 */
data class SiteLocation(
    val language: Language,
    val route: Route,
    val library: Library? = null
)
