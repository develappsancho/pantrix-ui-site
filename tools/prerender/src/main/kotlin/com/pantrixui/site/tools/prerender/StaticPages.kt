package com.pantrixui.site.tools.prerender

import com.pantrixui.site.core.i18n.LandingHeads
import com.pantrixui.site.core.i18n.SiteStrings
import com.pantrixui.site.core.model.Changelog
import com.pantrixui.site.core.model.ComponentGroups
import com.pantrixui.site.core.model.ComponentIndex
import com.pantrixui.site.core.model.ComponentPage
import com.pantrixui.site.core.model.ContentFiles
import com.pantrixui.site.core.model.GuideCatalogue
import com.pantrixui.site.core.model.GuideTopic
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Page
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.ShareImage
import com.pantrixui.site.core.model.SiteDownloads
import com.pantrixui.site.core.model.Span
import com.pantrixui.site.core.routing.SiteRoutes
import kotlinx.serialization.KSerializer
import java.io.File

/**
 * A page of the site as the build writes it in HTML: where it is, its head, and its words.
 *
 * @property route the page.
 * @property language the language it is written in.
 * @property title what the page is called, as its window names it before the site's name.
 * @property description what it is about, in a sentence or two.
 * @property kicker what part of the site it is in, which its share image writes over its title: `Components · Data`.
 * @property body its words, in HTML, from its first heading to its end.
 * @property library the library whose page it is, where the site has one of each.
 */
internal data class StaticPage(
    val route: Route,
    val language: Language,
    val title: String,
    val description: String,
    val kicker: String,
    val body: String,
    val library: Library = Library.Multiplatform
) {
    /** Where the page is: `/docs/installation`, `/tr/docs/installation`, `/android/components/button`. */
    val address: String get() = SiteRoutes.addressOf(route, language, library)

    /** The image a shared link of the page shows. */
    val shareImage: ShareImage
        get() = ShareImage(
            file = ShareImage.fileOf(SiteRoutes.pathOf(route, library), language),
            title = title,
            kicker = kicker,
            language = language,
            // The start page of a library for one platform is one page, and is its own all the same.
            library = SiteRoutes.locationOf(address).library ?: library
        )
}

/**
 * Every page of the site in [language], from the content the content tool wrote under [root]: the documentation, and
 * of each library the guides, the components and their index, and the changelog; and the landing pages, whose words are
 * the app's.
 *
 * @param landing the landing pages' words in HTML, by route, where they have been read from the app; a landing page
 *   without them has its title and its description alone.
 */
internal class StaticPages(
    private val root: File,
    private val language: Language,
    private val landing: Map<Route, String> = emptyMap()
) {
    private val html = Html(language)
    private val strings = SiteStrings.of(language)

    /** The pages, the landing page first, then each library's own. */
    fun all(): List<StaticPage> =
        landingPages() + Library.entries.flatMap { docs(it) + components(it) + changelog(it) }

    private fun landingPages(): List<StaticPage> =
        LANDING_PAGES.map { route ->
            val head = checkNotNull(LandingHeads.of(route))
            val words = landing[route] ?: (
                html.heading(Html.TITLE, Html.text(head.title.of(language))) +
                    "\n<p>${Html.text(head.description.of(language))}</p>"
            )
            // The download page's buttons are the app's: a page read without it still leads to the file.
            val links = if (route == Route.Download) "\n" + downloadLinks() else ""
            StaticPage(
                route,
                language,
                head.title.of(language),
                head.description.of(language),
                kickerOf(route),
                words + links,
                // The page of Pantrix UI Android is that library's own; any other landing page is of none.
                SiteRoutes.libraryNamedBy(SiteRoutes.pathOf(route)) ?: Library.Multiplatform
            )
        }

    /** The links the download page's buttons are: the macOS app's disk image, and the latest release's notes. */
    private fun downloadLinks(): String {
        val words = StaticWords.of(language)
        return "<p>" + html.link(SiteDownloads.MAC_DOWNLOAD, Html.text(words.downloadForMac)) + " · " +
            html.link(SiteDownloads.LATEST, Html.text(words.releaseNotes)) + "</p>"
    }

    /** The documentation's pages in [library]'s folder: Compose Multiplatform's hold those of no library too. */
    private fun docs(library: Library): List<StaticPage> {
        val html = Html(language, library)
        val folder = File(root, ContentFiles.pageFile(language, SiteRoutes.pathOf(Route.Guides, library))).parentFile
        return folder.walkTopDown().filter { it.isFile && it.extension == "json" }.sortedBy { it.path }.map { file ->
            val page = read(file, Page.serializer())
            val route = SiteRoutes.locationOf(page.path).route
            val article = html.article(page)
            val body = if (route == Route.Guides) article + "\n" + guides(library, html) else article
            val kicker = when (route) {
                is Route.Guide -> strings.guides
                else -> page.section ?: strings.docs
            }
            StaticPage(route, language, library.windowTitle(page.title), page.description, kicker, body, library)
        }.toList()
    }

    private fun Html.article(page: Page): String =
        heading(Html.TITLE, Html.text(page.title)) + "\n<p>${Html.text(page.description)}</p>\n" + blocks(page.blocks)

    /** The guides of [library] by topic, as the guides page lists them: a guide's page is where each one is read. */
    private fun guides(
        library: Library,
        html: Html
    ): String = GuideTopic.entries.joinToString("\n") { topic ->
        val guides = GuideCatalogue.of(library).filter { it.topic == topic }.map { guide ->
            html.link("/docs/guides/${guide.key}", Html.text(guide.title.of(language))) + ": " +
                Html.text(guide.summary.of(language))
        }
        html.heading(Html.SECTION, Html.text(topic.title.of(language))) +
            "\n<p>${Html.text(topic.note(library).of(language))}</p>\n" +
            html.list(ordered = false, guides)
    }

    private fun components(library: Library): List<StaticPage> {
        val index = read(File(root, ContentFiles.componentIndexFile(language, library)), ComponentIndex.serializer())
        val head = LandingHeads.components(library)
        val html = Html(language, library)
        val component = ComponentHtml(language, library)
        val groups = index.groups.joinToString("\n") { group ->
            html.heading(Html.SECTION, Html.text(ComponentGroups.title(group.key).of(language))) + "\n" +
                html.list(
                    ordered = false,
                    group.components.map { card ->
                        html.link("/components/${card.key}", Html.text(card.name)) + ": " + html.spans(card.summary)
                    }
                )
        }
        val grid = StaticPage(
            route = Route.Components,
            language = language,
            title = head.title.of(language),
            description = head.description.of(language),
            kicker = strings.componentCount(LibraryFacts.COMPONENTS),
            body = html.heading(Html.TITLE, Html.text(head.title.of(language))) +
                "\n<p>${Html.text(head.description.of(language))}</p>\n" + groups,
            library = library
        )
        return listOf(grid) + index.components.map { card ->
            val page =
                read(File(root, ContentFiles.componentFile(language, card.key, library)), ComponentPage.serializer())
            val part = if (library == Library.Multiplatform) strings.components else library.title
            val kicker = "$part · ${ComponentGroups.title(card.group).of(language)}"
            StaticPage(
                Route.Component(card.key),
                language,
                page.windowTitle,
                plain(card.summary),
                kicker,
                component.body(page),
                library
            )
        }
    }

    private fun changelog(library: Library): StaticPage {
        val changelog = read(File(root, ContentFiles.changelogFile(language, library)), Changelog.serializer())
        val words = StaticWords.of(language)
        val body = buildString {
            append(html.heading(Html.TITLE, Html.text(changelog.title)))
            append("\n<p>${html.spans(changelog.description)}</p>")
            changelog.releases.forEach { release ->
                val name = release.version?.let { version -> version + release.date?.let { " · $it" }.orEmpty() }
                    ?: words.unreleased
                append("\n" + html.heading(Html.SECTION, Html.text(name)))
                append("\n" + html.blocks(release.lead + release.intro))
                if (release.targets.isNotEmpty()) {
                    append("\n" + html.list(ordered = false, release.targets.map { html.spans(it) }))
                }
                release.sections.forEach { section ->
                    append("\n" + html.heading(Html.PART, Html.text(section.title)))
                    section.groups.forEach { group ->
                        if (group.module.isNotEmpty()) {
                            append("\n" + html.heading(Html.DETAIL, Html.text(group.module)))
                        }
                        append(
                            "\n" + html.list(
                                ordered = false,
                                group.entries.map { entry ->
                                    entry.label?.let { "<strong>${Html.text(it)}:</strong> " }.orEmpty() +
                                        html.blocks(entry.blocks)
                                }
                            )
                        )
                    }
                }
            }
        }
        val description = plain(changelog.description)
        val title = library.windowTitle(changelog.title)
        return StaticPage(Route.Changelog, language, title, description, strings.project, body, library)
    }

    /** What part of the site a landing page is in: the site itself, for the landing page. */
    private fun kickerOf(route: Route): String = when (route) {
        Route.Home -> "${strings.componentCount(LibraryFacts.COMPONENTS)} · ${Library.Multiplatform.title}"
        Route.Android -> "${strings.componentCount(LibraryFacts.COMPONENTS)} · ${Library.Android.title}"
        Route.Ios -> "${strings.componentCount(LibraryFacts.COMPONENTS)} · ${LibraryFacts.IOS_TITLE}"
        Route.Foundations -> strings.foundations
        Route.Theme -> strings.theme
        Route.Adaptive -> strings.adaptive
        Route.Ai, Route.Ask -> strings.forAi
        Route.Download -> strings.download
        Route.References -> strings.references
        else -> strings.roadmap
    }

    private fun <T> read(
        file: File,
        serializer: KSerializer<T>
    ): T = ContentFiles.json.decodeFromString(serializer, file.readText())

    companion object {
        /** The pages whose words are the app's own code, with no content file: `:tools:render` reads them. */
        val LANDING_PAGES = listOf(
            Route.Home,
            Route.Android,
            Route.Ios,
            Route.Foundations,
            Route.Theme,
            Route.Adaptive,
            Route.Ai,
            Route.Ask,
            Route.Roadmap,
            Route.Download,
            Route.References
        )

        /** [spans] as the words they say, without their marks: what a page's description is written from. */
        fun plain(spans: List<Span>): String = spans.joinToString("") { span ->
            when (span) {
                is Span.Text -> span.text
                is Span.Code -> span.text
                is Span.Link -> plain(span.text)
            }
        }
    }
}
