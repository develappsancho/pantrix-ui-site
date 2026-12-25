package com.pantrixui.site

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.pantrixui.foundation.keyboard.PantrixShortcut
import com.pantrixui.foundation.keyboard.onShortcut
import com.pantrixui.foundation.keyboard.shortcutRoot
import com.pantrixui.foundation.platform.LocalPantrixWindowTitleFormat
import com.pantrixui.foundation.platform.PantrixWindowTitleFormat
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.base.BaseScreen
import com.pantrixui.site.core.content.ContentRepository
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.chrome.LocalChooseLanguage
import com.pantrixui.site.core.designsystem.chrome.LocalChooseLibrary
import com.pantrixui.site.core.designsystem.chrome.LocalLibrary
import com.pantrixui.site.core.designsystem.chrome.SidebarCard
import com.pantrixui.site.core.designsystem.chrome.SiteHeader
import com.pantrixui.site.core.designsystem.chrome.SiteMenu
import com.pantrixui.site.core.designsystem.chrome.SiteSidebar
import com.pantrixui.site.core.designsystem.content.LibraryBand
import com.pantrixui.site.core.designsystem.content.LocalPageSection
import com.pantrixui.site.core.designsystem.content.PageSection
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.i18n.LocalSiteStrings
import com.pantrixui.site.core.model.ComponentIndex
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.SiteDownloads
import com.pantrixui.site.core.navigation.NavigationHistory
import com.pantrixui.site.core.navigation.Navigator
import com.pantrixui.site.core.navigation.NoNavigationHistory
import com.pantrixui.site.core.navigation.rememberNavigator
import com.pantrixui.site.core.routing.SiteRoutes
import com.pantrixui.site.core.routing.answeredIn
import com.pantrixui.site.core.routing.shownAt
import com.pantrixui.site.core.routing.startPage
import com.pantrixui.site.feature.adaptive.AdaptiveRoute
import com.pantrixui.site.feature.ai.AiRoute
import com.pantrixui.site.feature.ai.AskRoute
import com.pantrixui.site.feature.components.ComponentRoute
import com.pantrixui.site.feature.components.ComponentsRoute
import com.pantrixui.site.feature.docs.ChangelogRoute
import com.pantrixui.site.feature.docs.DocRoute
import com.pantrixui.site.feature.docs.GuidesRoute
import com.pantrixui.site.feature.docs.NotFoundScreen
import com.pantrixui.site.feature.download.DownloadRoute
import com.pantrixui.site.feature.foundations.FoundationsRoute
import com.pantrixui.site.feature.home.HomeRoute
import com.pantrixui.site.feature.libraries.AndroidRoute
import com.pantrixui.site.feature.libraries.IosRoute
import com.pantrixui.site.feature.references.ReferencesRoute
import com.pantrixui.site.feature.roadmap.RoadmapRoute
import com.pantrixui.site.feature.search.SearchRoute
import com.pantrixui.site.feature.theme.ThemeRoute
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The whole site, as each platform's entry point draws it: its frame, its pages and its navigation. The entry point
 * starts its dependencies first, with [startSiteKoin].
 *
 * @param history the platform's own history of pages: the browser's on the web, none elsewhere.
 * @param startLanguage the language the site opens in: the address's on the web, the system's elsewhere.
 * @param startLibrary the library the address names on the web, or null where it names none: the site opens in the
 *   one the reader last chose.
 */
@Composable
fun SiteApp(
    history: NavigationHistory<Route> = remember { NoNavigationHistory() },
    startLanguage: Language = systemLanguage(),
    startLibrary: Library? = null
) {
    val viewModel = koinViewModel<SiteViewModel> { parametersOf(startLanguage, startLibrary) }
    BaseScreen(viewModel) { state, onAction ->
        val systemDark = isSystemInDarkTheme()
        val dark = state.dark ?: systemDark
        SiteTheme(dark = dark, language = state.language) {
            // The desktop and the web compose once before their window has a size: a phone's layout is not drawn
            // for that moment, and the start page is not decided in it.
            if (PantrixTheme.window.isSizeKnown) {
                CompositionLocalProvider(LocalPantrixWindowTitleFormat provides SiteTitleFormat) {
                    val navigator = rememberNavigator(
                        start = history.startStack(listOf(state.library.startPage)).openedIn(state.library),
                        serializer = Route.serializer(),
                        section = history.startSection()
                    )
                    val pathOf = remember(state.language, state.library) {
                        { route: Route -> SiteRoutes.addressOf(route, state.language, state.library) }
                    }
                    history.Bind(navigator, pathOf)
                    // The start page of a library for one platform is its own, however the reader comes to it.
                    LaunchedEffect(navigator.current) {
                        (Library.entries - Library.Multiplatform).firstOrNull { it.startPage == navigator.current }
                            ?.let { onAction(SiteAction.ShowLibrary(it)) }
                    }
                    val section = remember(navigator) { NavigatorSection(navigator) }
                    val chooseLanguage: (Language) -> Unit = { onAction(SiteAction.ChooseLanguage(it)) }
                    val chooseLibrary: (Library) -> Unit = { library ->
                        onAction(SiteAction.ChooseLibrary(library))
                        navigator.showIn(library)
                    }
                    CompositionLocalProvider(
                        LocalPageSection provides section,
                        LocalChooseLanguage provides chooseLanguage,
                        LocalLibrary provides state.library,
                        LocalChooseLibrary provides chooseLibrary
                    ) {
                        SiteShell(state, systemDark, onAction, navigator)
                    }
                }
            }
        }
    }
}

/**
 * Opens [library]'s own start page where the page on show is a start page: the landing page, which is Compose
 * Multiplatform's, or that of a library for one platform; and its own guide where it calls the one on show otherwise.
 * Any other page stays, and shows the library's own text where it has one.
 */
private fun Navigator<Route>.showIn(library: Library) {
    val page = if (current.isStartPage) library.startPage else current.answeredIn(library)
    if (page != current) navigate(page)
}

/**
 * Follows [href], a link of the site's own: it opens its page, at the part its `#` names; a `#` alone moves the page on
 * show. The page opens in the reader's language and in [library], the reader's: a link says which page, and the header
 * what it is read in. A link from a page of the one library to another's says so itself, and is given to [choose].
 */
private fun Navigator<Route>.follow(
    href: String,
    library: Library,
    choose: (Library) -> Unit
) {
    val section = href.substringAfter('#', "").ifEmpty { null }
    if (href.startsWith("#")) {
        section?.let(::showSection)
    } else {
        val named = SiteRoutes.libraryNamedBy(href)?.also(choose)
        navigate(SiteRoutes.locationOf(href).route.answeredIn(named ?: library), section)
    }
}

/** The header, the sidebar beside a desktop's page, the page, and the menu of a narrow window. */
@Composable
private fun SiteShell(
    state: SiteUiState,
    systemDark: Boolean,
    onAction: (SiteAction) -> Unit,
    navigator: Navigator<Route>
) {
    val strings = LocalSiteStrings.current
    val layout = SiteTheme.layout
    val uriHandler = LocalUriHandler.current
    val route = navigator.current
    val open: (String) -> Unit = { href ->
        if (href.startsWith("#") || href.startsWith("/")) {
            navigator.follow(href, state.library) { onAction(SiteAction.ChooseLibrary(it)) }
        } else {
            uriHandler.openUri(href)
        }
    }
    // The search opens from the header's box, and from ⌘K or Ctrl+K anywhere on the site.
    var searching by rememberSaveable { mutableStateOf(false) }
    val onSearch: () -> Unit = { searching = true }
    // On Android and iOS the site is drawn under the system's bars: its frame keeps clear of the top and the sides,
    // and a page scrolls under the bottom one, its own end clear of it.
    Column(
        Modifier
            .fillMaxSize()
            .background(PantrixTheme.colors.background)
            .searchShortcut(onSearch)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
    ) {
        SiteHeader(
            links = headerLinks(strings, route),
            onNavigate = { key -> navigator.navigate(SitePart.of(key)?.route ?: state.library.startPage) },
            library = state.library,
            onLibrary = LocalChooseLibrary.current,
            onSearch = onSearch,
            onLanguage = { onAction(SiteAction.ChooseLanguage(it)) },
            addressIn = { SiteRoutes.addressOf(route, it, state.library) },
            dark = state.dark ?: systemDark,
            onToggleTheme = { onAction(SiteAction.ToggleTheme(systemDark)) },
            onOpenMenu = { onAction(SiteAction.OpenMenu) },
            onOpenRepository = { uriHandler.openUri(SiteDownloads.REPOSITORY) }
        )
        Row(Modifier.weight(1f)) {
            if (layout == SiteLayout.Desktop && route is Route.Component) {
                val content = koinInject<ContentRepository>()
                val index by produceState<ComponentIndex?>(null, state.language, state.library) {
                    value = runCatching { content.componentIndex(state.language, state.library) }.getOrNull()
                }
                SiteSidebar(
                    sections = componentsSections(strings, state.language, index, route, state.library),
                    onSelect = open
                )
            }
            if (layout == SiteLayout.Desktop && route == Route.Foundations) {
                SiteSidebar(
                    sections = foundationsSections(strings, state.language, navigator.section, state.library),
                    onSelect = open
                )
            }
            if (layout == SiteLayout.Desktop && route.hasDocsSidebar) {
                SiteSidebar(
                    sections = docsSections(strings, state.language, route, state.library),
                    onSelect = open,
                    footer = {
                        SidebarCard(
                            title = strings.componentCount(LibraryFacts.COMPONENTS),
                            text = strings.browseByGroup,
                            onClick = { navigator.navigate(Route.Components) },
                            tag = "componentsCard"
                        )
                    }
                )
            }
            // On a phone a page comes in as the platform's own do, from the side on iOS and fading on Android, and the
            // site's parts switch in place, as tabs. A wider window changes its pages in place, as a browser does, and
            // so does every window when the system asks for less motion.
            val still = PantrixTheme.motion.reduceMotion || layout != SiteLayout.Phone
            PageDisplay(
                backStack = navigator.backStack,
                transitions = if (still) PageTransitions.InPlace else PageTransitions.Default,
                onBack = { navigator.back() },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                // Each page stands on the site's ground: while one comes in over another, the one under it does not
                // show through.
                entryProvider = { key ->
                    NavEntry(key, metadata = if (key.isSitePart) SectionSwitch else emptyMap()) {
                        PageInItsLibrary(it, open) { SitePage(it, open, onSearch) }
                    }
                }
            )
        }
    }
    // Always composed, so that the search leaves with its motion: closed, it composes nothing.
    SiteSearch(searching, state.language, onAction, open) { searching = false }
    // The header's menu button opens it: a tablet's and a phone's, and a desktop's too narrow for the header's links.
    SiteMenu(
        visible = state.menuOpen,
        onDismissRequest = { onAction(SiteAction.CloseMenu) },
        title = menuTitle(strings, route),
        sections = menuSections(strings, state.language, route, state.library),
        onSelect = open
    )
}

/**
 * The site's search over the page, and what opening a result does: the site moves to the result's language, where
 * it was found in the other, and opens its page at its part.
 */
@Composable
private fun SiteSearch(
    visible: Boolean,
    siteLanguage: Language,
    onAction: (SiteAction) -> Unit,
    open: (String) -> Unit,
    onClose: () -> Unit
) {
    SearchRoute(
        visible = visible,
        onDismiss = onClose,
        onOpen = { entry, language ->
            onClose()
            if (language != siteLanguage) onAction(SiteAction.ChooseLanguage(language))
            open(entry.path + entry.anchor?.let { "#$it" }.orEmpty())
        }
    )
}

/**
 * Opens the search on ⌘K, or Ctrl+K: the site's root holds the focus while nothing else does, so that the shortcut is
 * heard from the moment the site opens.
 */
private fun Modifier.searchShortcut(onSearch: () -> Unit): Modifier =
    shortcutRoot().onShortcut(PantrixShortcut(Key.K, command = true), onTrigger = onSearch)

/**
 * [page], the one at [route], on the site's ground, in the text of the library it is shown for: the reader's own, or
 * Compose Multiplatform's where the site has nothing of theirs there yet, under a line that says so. The library is
 * read here, inside the page's entry: the display keeps an entry's content as it was first given.
 */
@Composable
private fun PageInItsLibrary(
    route: Route,
    open: (String) -> Unit,
    page: @Composable () -> Unit
) {
    val library = LocalLibrary.current
    val shown = library.shownAt(route)
    Column(Modifier.fillMaxSize().background(PantrixTheme.colors.background)) {
        if (shown != library) {
            LibraryBand(library, SiteRoutes.addressOf(library.startPage, LocalLanguage.current), open)
        }
        CompositionLocalProvider(LocalLibrary provides shown, content = page)
    }
}

/** The page [route] names. Each kind of page is a feature's; the pages of later stages are not built yet. */
@Suppress("CyclomaticComplexMethod") // A branch for each kind of page, so that a route without its page does not build.
@Composable
private fun SitePage(
    route: Route,
    onNavigate: (String) -> Unit,
    onSearch: () -> Unit
) {
    when (route) {
        is Route.Doc, is Route.Guide -> {
            DocRoute(route, onNavigate, onSearch)
        }

        Route.Guides -> {
            GuidesRoute(onNavigate, onSearch)
        }

        Route.Changelog -> {
            ChangelogRoute(onNavigate)
        }

        Route.Components -> {
            ComponentsRoute(onNavigate)
        }

        is Route.Component -> {
            ComponentRoute(route.key, onNavigate)
        }

        is Route.NotFound -> {
            NotFoundScreen(route.path, onNavigate, onSearch)
        }

        Route.Home -> {
            HomeRoute(onNavigate)
        }

        Route.Android -> {
            AndroidRoute(onNavigate)
        }

        Route.Ios -> {
            IosRoute(onNavigate)
        }

        Route.Foundations -> {
            FoundationsRoute()
        }

        Route.Theme -> {
            ThemeRoute()
        }

        Route.Adaptive -> {
            AdaptiveRoute(onNavigate)
        }

        Route.Ai -> {
            AiRoute(onNavigate)
        }

        Route.Ask -> {
            AskRoute(onNavigate)
        }

        Route.Roadmap -> {
            RoadmapRoute(onNavigate)
        }

        Route.Download -> {
            DownloadRoute()
        }

        Route.References -> {
            ReferencesRoute(onNavigate)
        }
    }
}

/**
 * The language of the system the app runs on, where it is one the site is written in; English otherwise. Read from
 * [LocalLocale] outside the site's theme, which gives the system's.
 */
@Composable
@ReadOnlyComposable
internal fun systemLanguage(): Language =
    Language.entries.firstOrNull { it.code == LocalLocale.current.language } ?: Language.English

/** A page's title as its window's: `Installation · Pantrix UI`. */
private val SiteTitleFormat = PantrixWindowTitleFormat { "$it · Pantrix UI" }

/** The part of the page on show, as the site's [Navigator] keeps it and the browser's address shows it. */
private class NavigatorSection(private val navigator: Navigator<Route>) : PageSection {
    override val current: String?
        get() = navigator.section

    override fun show(anchor: String) {
        navigator.showSection(anchor)
    }
}
