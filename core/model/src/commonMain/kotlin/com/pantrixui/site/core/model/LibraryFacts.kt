package com.pantrixui.site.core.model

/**
 * The counts the site says of the library: the sidebar's card, the guides' link, the start cards of the page for an
 * address with no page, the home page's and the landing pages' lines, and the content's (`{{components}}`). Both are
 * counted by the build in the library's own jar, so no page writes them by hand.
 */
object LibraryFacts {
    /**
     * How many components the library has: the components of the `com.pantrixui:mcp` jar of the catalogue's version,
     * the list its MCP server answers with, counted at build time (`writeLibraryFacts`). No page writes the number.
     */
    const val COMPONENTS: Int = BUILT_COMPONENT_COUNT

    /**
     * How many of its guides are for apps, in both languages: the guides of the same jar, counted at build time. The
     * site lists each of them ([GuideCatalogue]).
     */
    const val GUIDES: Int = BUILT_GUIDE_COUNT

    /** The Compose Multiplatform the library was last checked with, which a guide's foot names. */
    const val COMPOSE_VERSION: String = "1.13.0"

    /** The library's first version, the one each of the first release's components came in, as its page says. */
    const val VERSION: String = "0.1.0"

    /**
     * The library's latest release, which the site's lines install and the files for coding assistants come from:
     * raised with each release. The site's server needs `PantrixMcp.http()`, which came in 0.1.0-alpha03, so the site
     * goes online with that release or a later one.
     */
    const val RELEASE: String = "1.0.0"

    /** The repository the library is distributed from: its packages, its releases and Claude Code's plugin for it. */
    const val PACKAGES_REPOSITORY: String = "develappsancho/pantrix-ui-cmp-package"

    /**
     * The version being made now, which the changelog's foot and the roadmap lead to: the one server-driven UI comes
     * in, in all three libraries (the library's ROADMAP.md, part 11).
     */
    const val PLANNED_VERSION: String = "1.1.0"

    /**
     * The latest release of Pantrix UI Android, the library for Jetpack Compose, which has numbers of its own: raised
     * with each of its releases, with `pantrixAndroid` in the catalogue and the content's lines.
     */
    const val ANDROID_RELEASE: String = "1.0.0"

    /** The first version of Pantrix UI Android, the one each of its first release's components came in. */
    const val ANDROID_VERSION: String = "1.0.0"

    /** The repository of Pantrix UI Android, which anyone can read: its sources, its releases and its issues. */
    const val ANDROID_REPOSITORY: String = "https://github.com/develappsancho/pantrix-ui-android"

    /** Its demo app, attached to the [ANDROID_RELEASE], and how large it is in megabytes, in tenths. */
    const val ANDROID_APK: String =
        "$ANDROID_REPOSITORY/releases/download/v$ANDROID_RELEASE/PantrixUI-Android-$ANDROID_RELEASE.apk"
    const val ANDROID_APK_TENTHS: Int = 71

    /** How many guides for apps it has, and how many pages its demo has: counted by the build in its own jar. */
    const val ANDROID_GUIDES: Int = BUILT_ANDROID_GUIDE_COUNT
    const val ANDROID_PAGES: Int = BUILT_ANDROID_PAGE_COUNT

    /** The Bill of Materials of Google's Compose it is built with, and the lowest Android it runs on. */
    const val ANDROID_COMPOSE_BOM: String = "2026.12.00"
    const val ANDROID_MIN_API: Int = 24

    /** What Pantrix UI iOS, the library for an app for iOS alone, is written on. */
    const val IOS_TITLE: String = "SwiftUI"

    /**
     * The latest release of Pantrix UI iOS, which has numbers of its own: raised with each of its releases, with
     * `pantrixIos` in the catalogue. It is a tag of its repository, which an app takes as a Swift package; the build
     * takes its documents, the zip attached to the release.
     */
    const val IOS_RELEASE: String = "1.0.0"

    /** The first version of Pantrix UI iOS, the one each of its first release's components came in. */
    const val IOS_VERSION: String = "1.0.0"

    /** The repository of Pantrix UI iOS, which anyone can read: the package itself, its guides and its issues. */
    const val IOS_REPOSITORY: String = "https://github.com/develappsancho/pantrix-ui-ios"

    /** The lowest iOS it runs on, and the oldest Xcode that builds it. */
    const val IOS_MIN: Int = 18
    const val IOS_XCODE: String = "27.3"

    /** How many guides it has, and how many pages its demo has: counted by the build in its own documents. */
    const val IOS_GUIDES: Int = BUILT_IOS_GUIDE_COUNT
    const val IOS_PAGES: Int = BUILT_IOS_PAGE_COUNT

    /** The library's repository, where its sources and guides are read and its problems reported. */
    const val REPOSITORY: String = "https://github.com/develappsancho/pantrix-ui-cmp"

    /**
     * Whether anyone can read the [REPOSITORY]. While it is private, the site leads no link to it: no way to report a
     * problem or to edit a page there, no feed of its releases, and a guide's link to one of its files is the file's
     * name alone, unless the site holds a copy of the file.
     */
    const val REPOSITORY_IS_OPEN: Boolean = false
}
