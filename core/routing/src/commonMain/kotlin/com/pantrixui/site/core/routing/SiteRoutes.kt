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
        Route.Ios -> "/$IOS"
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
     * guide that Compose Multiplatform's library alone has, one about a browser's fonts.
     */
    fun hasLibraries(route: Route): Boolean = when (route) {
        Route.Components, is Route.Component, Route.Guides, Route.Changelog -> true
        is Route.Doc -> route.slug in LIBRARY_DOCS
        is Route.Guide -> (Library.entries - Library.Multiplatform).any { GuideCatalogue.of(route.key, it) != null }
        else -> false
    }

    /**
     * Whether the site has a page of [library]'s own at [route]: each page it has for the libraries ([hasLibraries]),
     * but for a guide of the others.
     */
    fun hasPageOf(
        route: Route,
        library: Library
    ): Boolean = if (route is Route.Guide) {
        hasLibraries(route) && GuideCatalogue.of(route.key, library) != null
    } else {
        hasLibraries(route)
    }

    /** The path of [route] in [library], in no language: `/components/button`, `/android/components/button`. */
    fun pathOf(
        route: Route,
        library: Library
    ): String =
        if (library != Library.Multiplatform && hasPageOf(route, library)) {
            "/${library.key}${pathOf(route)}"
        } else {
            pathOf(route)
        }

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
     * in the reader's library, but for one that leads from a page of one library to another's, under `/android` or
     * `/ios`.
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
        val route = routeOf(path)
        val ofAnother = (Library.entries - Library.Multiplatform).firstNotNullOfOrNull { library ->
            val own = path.removePrefix("/${library.key}/").takeIf { it != path }?.let { routeOf("/$it") }
            when {
                own != null && hasPageOf(own, library) -> SiteLocation(language, own, library)
                route == library.startPage -> SiteLocation(language, route, library)
                else -> null
            }
        }
        return ofAnother ?: SiteLocation(language, route, Library.Multiplatform.takeIf { hasLibraries(route) })
    }

    /** The first segment of the addresses of Pantrix UI Android and of Pantrix UI iOS. */
    private val ANDROID = Library.Android.key
    private val IOS = Library.Ios.key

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
        IOS to Route.Ios,
        "foundations" to Route.Foundations,
        "adaptive" to Route.Adaptive,
        "theme" to Route.Theme,
        "ai" to Route.Ai,
        "roadmap" to Route.Roadmap,
        "download" to Route.Download,
        "changelog" to Route.Changelog,
        "references" to Route.References
    )
}

/**
 * The start page of [this] library, which the site's name in the header leads to while it is the one chosen: the
 * landing page, which is Compose Multiplatform's, or that of a library for one platform.
 */
val Library.startPage: Route
    get() = when (this) {
        Library.Multiplatform -> Route.Home
        Library.Android -> Route.Android
        Library.Ios -> Route.Ios
    }

/**
 * The library whose text a reader of [this] one is shown at [route]: its own, or Compose Multiplatform's on a page that
 * speaks for the library chosen and has nothing to say of this one yet ([Library.shownFor]).
 */
fun Library.shownAt(route: Route): Library = if (route in SPEAKING) shownFor else this

/**
 * This page as [library] has it: another library's guide is the one that answers it there, `lint` for `detekt`. A
 * guide [library] has no answer to stays, and any other page is the same in each.
 */
fun Route.answeredIn(library: Library): Route = if (this is Route.Guide) {
    GuideCatalogue.answering(key, library)?.let { Route.Guide(it.key) } ?: this
} else {
    this
}

/** The pages that are one for every library and speak for the one chosen, with its code. */
private val SPEAKING = setOf(Route.Foundations, Route.Adaptive, Route.Theme, Route.Ai, Route.Ask)

/** The key of a path that is [prefix] and one key more, `docs/installation` under `docs`; null for any other. */
private fun List<String>.keyUnder(vararg prefix: String): String? =
    takeIf { size == prefix.size + 1 && subList(0, prefix.size) == prefix.asList() }?.last()?.takeIf { it.isKey() }

/** A key the site writes: small letters, digits and hyphens, as `text-area` and `keyboard-dismissal` are. */
private fun String.isKey(): Boolean = isNotEmpty() && all { it in 'a'..'z' || it in '0'..'9' || it == '-' }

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
