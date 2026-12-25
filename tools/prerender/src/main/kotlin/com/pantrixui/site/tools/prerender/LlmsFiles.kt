package com.pantrixui.site.tools.prerender

import com.pantrixui.site.core.model.ContentFiles
import com.pantrixui.site.core.model.DemoPages
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.routing.SiteRoutes
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.zip.ZipFile

/**
 * [library]'s documents for coding assistants, Compose Multiplatform's at the site's root, Pantrix UI Android's under
 * `/android` and Pantrix UI iOS's under `/ios`: `llms.txt` and `llms-full.txt`, as the library's `mcp` jar holds them,
 * or for Pantrix UI iOS the zip of documents on its release, with the links of `llms.txt` led to the site's pages, so
 * an assistant reads what a reader sees. A document it leads to that the site has no page for (a module's API, the
 * skill and what it refers to, the library as JSON) is served under `llms/` beside it, as the jar or the zip holds it.
 *
 * @param documents the library's `mcp` jar, or its zip of documents.
 * @param site the site's address, with no slash at its end.
 * @param library the library whose documents they are.
 */
internal class LlmsFiles(
    private val documents: File,
    private val site: String,
    private val library: Library = Library.Multiplatform
) {
    /** Where the documents stand in a jar, or at the top of a zip, and where they go on the site. */
    private val root = if (library == Library.Ios) "" else "${library.assistants}/"
    private val folder = if (library == Library.Multiplatform) "" else "${library.key}/"

    /** Writes the files under [out], the web app's folder. */
    fun write(site: File) = ZipFile(documents).use { zip ->
        val out = File(site, folder).apply { mkdirs() }

        fun text(name: String) = zip.getInputStream(zip.getEntry(root + name)).readBytes().decodeToString()
        val index = relinked(text(INDEX), componentPages(text("${library.assistants}.json")))
        File(out, INDEX).writeText(index)
        File(out, FULL).writeText(text(FULL))
        // What the index leads to under /llms/, a file, or the skill's folder with the references its file leads to.
        val served = SERVED.findAll(index).map { it.groupValues[1] }
            .map { if (it.startsWith(SKILLS)) it.substringBeforeLast('/') + "/" else it }
            .toSet()
        zip.entries().asSequence()
            .filter { entry -> !entry.isDirectory && served.any { entry.name.removePrefix(root).startsWith(it) } }
            .forEach { entry ->
                File(out, LLMS + entry.name.removePrefix(root)).apply { parentFile.mkdirs() }
                    .writeBytes(zip.getInputStream(entry).readBytes())
            }
    }

    /** [text] with each of its links led to the site: the component pages by [pages], the demo's page key to its. */
    fun relinked(
        text: String,
        pages: Map<String, String>
    ): String {
        var inCode = false
        return text.lines().joinToString("\n") { line ->
            val fence = line.trimStart().startsWith(FENCE)
            val kept = if (fence || inCode) {
                line
            } else {
                LINK.replace(line) { found -> "[${found.groupValues[1]}](${addressOf(found.groupValues[2], pages)})" }
            }
            if (fence) inCode = !inCode
            kept
        }
    }

    /** Where [target], a link of `llms.txt`, leads on the site. */
    fun addressOf(
        target: String,
        pages: Map<String, String>
    ): String {
        if ("://" in target) return target
        val key = target.substringAfterLast('/').removeSuffix(MARKDOWN)
        val path = when {
            target == FULL -> "/$folder$FULL"

            target == CHANGELOG -> SiteRoutes.pathOf(Route.Changelog, library)

            target.startsWith(GUIDES) -> SiteRoutes.pathOf(Route.Guide(key), library)

            target.startsWith(PAGES) -> pages[key]?.let { SiteRoutes.pathOf(Route.Component(it), library) }
                ?: DemoPages.placeOf(key)?.let { (place, section) ->
                    SiteRoutes.pathOf(SiteRoutes.routeOf(place), library) + section?.let { "#$it" }.orEmpty()
                }
                ?: "/$folder$LLMS$target"

            else -> "/$folder$LLMS$target"
        }
        return site + path
    }

    /**
     * Each demo page's key to the key of the first component it documents, from the library as JSON. Pantrix UI iOS's
     * are named as Swift calls them: `PantrixButton`, `View.pantrixSheet`, and `PantrixSnackbarHost` for the snackbar.
     */
    private fun componentPages(json: String): Map<String, String> =
        ContentFiles.json.parseToJsonElement(json).jsonObject.getValue("components").jsonArray
            .map { it.jsonObject }
            .groupBy { it.getValue("page").jsonPrimitive.content }
            .mapValues { (_, components) ->
                DemoPages.componentKey(components.first().getValue("name").jsonPrimitive.content.replace(IN_SWIFT, ""))
            }

    private companion object {
        const val LLMS = "llms/"
        const val INDEX = "llms.txt"
        const val FULL = "llms-full.txt"
        const val CHANGELOG = "CHANGELOG.md"
        const val GUIDES = "guides/"
        const val PAGES = "pages/"
        const val MARKDOWN = ".md"
        const val FENCE = "```"
        const val SKILLS = "skills/"

        /** What a name in Swift has round the component's own. */
        val IN_SWIFT = Regex("^(View\\.p|P)antrix|(?<=Snackbar)Host$")
        val LINK = Regex("""(?<!!)\[([^\]]*)]\(([^)\s]+)\)""")
        val SERVED = Regex("""\]\([^)\s]*/$LLMS([^)\s]+)\)""")
    }
}
