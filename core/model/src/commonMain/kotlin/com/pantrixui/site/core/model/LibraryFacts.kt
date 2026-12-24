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

    /** The page of the [RELEASE] in [PACKAGES_REPOSITORY]: every file attached to it, and its notes. */
    const val RELEASE_PAGE: String = "https://github.com/$PACKAGES_REPOSITORY/releases/tag/v$RELEASE"

    /** The library's MCP server as one jar that runs by itself, on JDK 17 or newer, attached to the [RELEASE]. */
    const val MCP_JAR: String = "mcp-$RELEASE-all.jar"

    /** The skill `pantrix-ui`, its folder in a zip, attached to the [RELEASE]. */
    const val SKILL_ZIP: String = "pantrix-ui-skill-$RELEASE.zip"

    /** Where [file], one attached to the [RELEASE] such as [MCP_JAR], is downloaded from. */
    fun releaseFile(file: String): String = "https://github.com/$PACKAGES_REPOSITORY/releases/download/v$RELEASE/$file"

    /** The version the roadmap plans next, which the changelog's foot leads to: a minor one of 1.x, not yet chosen. */
    const val PLANNED_VERSION: String = "1.x"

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

    /** The library's repository, where its sources and guides are read and its problems reported. */
    const val REPOSITORY: String = "https://github.com/develappsancho/pantrix-ui-cmp"

    /**
     * Whether anyone can read the [REPOSITORY]. While it is private, the site leads no link to it: no way to report a
     * problem or to edit a page there, no feed of its releases, and a guide's link to one of its files is the file's
     * name alone, unless the site holds a copy of the file.
     */
    const val REPOSITORY_IS_OPEN: Boolean = false
}
