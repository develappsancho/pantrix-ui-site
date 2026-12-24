package com.pantrixui.site.core.model

/**
 * The site's address, which its pages give for the site itself, its MCP server and its `llms.txt`. In the browser it
 * is the address the page was opened at, so that the site on this machine (`http://localhost:4004`) or at a test
 * address leads to itself; in an app, which is opened at no address, it is the one the site is built for, `site.url`
 * in `gradle.properties`.
 */
object SiteAddress {
    /** The address with its scheme and no slash at its end: `https://pantrixui.com`. */
    val origin: String
        get() = servedOrigin()?.takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: BUILT_SITE_ADDRESS

    /** The address without its scheme, with its port where it has one, as a sentence or an address bar gives it. */
    val host: String
        get() = origin.substringAfter("://")

    /** Where the site serves the library's MCP server over HTTP, which an assistant is given instead of the jar. */
    val mcp: String
        get() = "$origin/mcp"

    /** Where it serves the MCP server of Pantrix UI Android, the library for Jetpack Compose. */
    val mcpAndroid: String
        get() = "$mcp/android"

    /** Where it serves the MCP server of [library]. */
    fun mcpOf(library: Library): String = when (library) {
        Library.Multiplatform -> mcp
        Library.Android -> mcpAndroid
    }

    /** The index of the documents for coding assistants: the site's own `llms.txt`. */
    val llms: String
        get() = "$origin/llms.txt"

    /** Every document for coding assistants in one file, `llms-full.txt`. */
    val llmsFull: String
        get() = "$origin/llms-full.txt"

    /** The library as data, `pantrix-ui.json`, which `llms.txt` lists among its other documents under `/llms`. */
    val json: String
        get() = "$origin/llms/pantrix-ui.json"

    /** The JSON Schema that says what [json] holds. */
    val schema: String
        get() = "$origin/llms/pantrix-ui.schema.json"

    /** The skill `pantrix-ui` to read: its `SKILL.md`, which leads to its references beside it. */
    val skill: String
        get() = "$origin/llms/skills/pantrix-ui/SKILL.md"
}

/** The address the page the app runs in was opened at, in the browser; null in an app. */
internal expect fun servedOrigin(): String?
