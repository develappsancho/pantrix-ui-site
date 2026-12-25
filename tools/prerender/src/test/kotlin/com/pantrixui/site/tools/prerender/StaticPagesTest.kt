package com.pantrixui.site.tools.prerender

import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Span
import com.pantrixui.site.core.model.Token
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The static pages: their words in HTML, their head in the app's `index.html`, their files, and `llms.txt`. */
class StaticPagesTest {
    @Test
    fun blocks_are_written_as_plain_html_and_a_link_of_the_site_keeps_the_page_s_language() {
        val html = Html(Language.Turkish)
        val written = html.blocks(
            listOf(
                Block.Heading(2, "why", listOf(Span.Text("Neden <ve> nasıl"))),
                Block.Paragraph(
                    listOf(
                        Span.Text("Bak: ", strong = true),
                        Span.Link(listOf(Span.Text("kurulum")), "/docs/installation#steps"),
                        Span.Code("a & b")
                    )
                ),
                Block.Code("kotlin", "App.kt", listOf(listOf(Token("val x = \"<\""))))
            )
        )
        assertTrue("<h2 id=\"why\">Neden &lt;ve&gt; nasıl</h2>" in written, written)
        assertTrue("<a href=\"/tr/docs/installation#steps\">kurulum</a>" in written, written)
        assertTrue("<strong>Bak: </strong>" in written, written)
        assertTrue("<code>a &amp; b</code>" in written, written)
        assertTrue("<pre><code class=\"language-kotlin\">val x = &quot;&lt;&quot;</code></pre>" in written, written)
        assertEquals("https://example.com/x", Html(Language.Turkish).addressOf("https://example.com/x"))
    }

    @Test
    fun a_page_s_file_has_its_head_its_other_language_and_its_words_before_the_app() {
        val document = StaticDocument(TEMPLATE, "https://pantrixui.com")
        val english = page(Language.English, "Forms")
        val turkish = page(Language.Turkish, "Formlar")
        val file = document.of(turkish, english)
        assertTrue("<html lang=\"tr\">" in file, file)
        assertTrue("<title>Formlar · Pantrix UI</title>" in file, file)
        assertTrue("<meta name=\"description\" content=\"Formlar&#39;ın açıklaması\">" in file, file)
        assertTrue("<link rel=\"canonical\" href=\"https://pantrixui.com/tr/docs/forms\">" in file, file)
        assertTrue("hreflang=\"en\" href=\"https://pantrixui.com/docs/forms\"" in file, file)
        assertTrue("hreflang=\"x-default\" href=\"https://pantrixui.com/docs/forms\"" in file, file)
        assertTrue("content=\"https://pantrixui.com/og/tr/docs/forms.png\"" in file, file)
        assertTrue(file.indexOf("<div id=\"static\">") < file.indexOf("<!-- The app. -->"), file)
        assertTrue("<a href=\"/docs/forms\" hreflang=\"en\">English</a>" in file, file)
        val missing = document.notFound(Language.English)
        assertTrue("<meta name=\"robots\" content=\"noindex\">" in missing, missing)
    }

    @Test
    fun every_page_has_a_file_at_its_address_and_a_line_of_the_sitemap_in_each_language() {
        val out = createTempDirectory("static").toFile()
        val pages = Language.entries.associateWith { listOf(page(it, it.name)) }
        val written = StaticSite(
            pages,
            StaticDocument(TEMPLATE, "https://pantrixui.com"),
            "https://pantrixui.com"
        ).write(out)
        assertEquals(2, written)
        assertTrue(File(out, "docs/forms/index.html").isFile)
        assertTrue(File(out, "tr/docs/forms/index.html").isFile)
        assertTrue(File(out, "404.html").isFile)
        val sitemap = File(out, "sitemap.xml").readText()
        assertEquals(2, Regex("<loc>").findAll(sitemap).count(), sitemap)
        assertTrue("Sitemap: https://pantrixui.com/sitemap.xml" in File(out, "robots.txt").readText())
        assertEquals(File(out, "index.html"), StaticSite.fileOf(out, "/"))
        assertEquals(File(out, "tr/index.html"), StaticSite.fileOf(out, "/tr"))
        out.deleteRecursively()
    }

    @Test
    fun a_page_of_each_library_has_its_own_address_and_its_links_stay_in_the_library() {
        fun button(
            language: Language,
            library: Library
        ) = StaticPage(Route.Component("button"), language, "Button", "", "", "<h1>Button</h1>", library)
        val pages = Language.entries.associateWith { language -> Library.entries.map { button(language, it) } }
        val sitemap = StaticSite(pages, StaticDocument(TEMPLATE, SITE), SITE).sitemap()
        listOf("", "/tr", "/android", "/tr/android").forEach { prefix ->
            assertTrue("<loc>$SITE$prefix/components/button</loc>" in sitemap, sitemap)
        }
        val android = button(Language.Turkish, Library.Android)
        assertEquals("og/tr/android/components/button.png", android.shareImage.file)
        val file = StaticDocument(TEMPLATE, SITE).of(android, button(Language.English, Library.Android))
        assertTrue("hreflang=\"en\" href=\"$SITE/android/components/button\"" in file, file)
        assertTrue("<a href=\"/tr/android/components\">" in file, file)
        assertTrue("<a href=\"/tr/android/docs/introduction\">" in file, file)
        assertTrue("<a href=\"/tr/theme\">" in file, "a page that is one for both")
        assertTrue("<header><a href=\"/tr/android\">" in file, "the site's name leads to the library's start page")
        val multiplatform = StaticDocument(TEMPLATE, SITE).of(
            button(Language.Turkish, Library.Multiplatform),
            button(Language.English, Library.Multiplatform)
        )
        assertTrue("<header><a href=\"/tr\">" in multiplatform, multiplatform)
    }

    @Test
    fun llms_txt_leads_to_the_site_s_pages_and_to_its_own_copy_of_the_rest() {
        val llms = LlmsFiles(File("unused.jar"), "https://pantrixui.com")
        val pages = mapOf("text-field" to "text-field")
        assertEquals("https://pantrixui.com/components/text-field", llms.addressOf("pages/text-field.md", pages))
        assertEquals("https://pantrixui.com/foundations#colour", llms.addressOf("pages/colors.md", pages))
        assertEquals("https://pantrixui.com/docs/guides/files", llms.addressOf("guides/files.md", pages))
        assertEquals("https://pantrixui.com/changelog", llms.addressOf("CHANGELOG.md", pages))
        assertEquals("https://pantrixui.com/llms/api/components.md", llms.addressOf("api/components.md", pages))
        assertEquals("https://example.com/a", llms.addressOf("https://example.com/a", pages))
        val text = "- [Colours](pages/colors.md)\n```\n[not](pages/colors.md)\n```"
        val relinked = llms.relinked(text, pages)
        assertTrue("[Colours](https://pantrixui.com/foundations#colour)" in relinked, relinked)
        assertTrue("[not](pages/colors.md)" in relinked, relinked)
        assertFalse("llms/pages/colors" in relinked, relinked)
    }

    private fun page(
        language: Language,
        title: String
    ) = StaticPage(Route.Doc("forms"), language, title, "$title'ın açıklaması", "Docs", "<h1>$title</h1>")

    @Test
    fun a_shared_link_s_image_is_drawn_for_the_library_of_its_page() {
        fun libraryOf(
            route: Route,
            library: Library = Library.Multiplatform
        ) = StaticPage(route, Language.Turkish, "", "", "", "", library).shareImage.library
        assertEquals(Library.Multiplatform, libraryOf(Route.Component("button")))
        assertEquals(Library.Ios, libraryOf(Route.Component("button"), Library.Ios))
        assertEquals(Library.Android, libraryOf(Route.Android), "a library's start page is its own")
    }

    @Test
    fun the_other_library_s_llms_txt_leads_to_its_own_pages_and_documents() {
        val llms = LlmsFiles(File("unused.jar"), SITE, Library.Android)
        val pages = mapOf("text-field" to "text-field")
        assertEquals("$SITE/android/components/text-field", llms.addressOf("pages/text-field.md", pages))
        assertEquals("$SITE/foundations#colour", llms.addressOf("pages/colors.md", pages))
        assertEquals("$SITE/android/docs/guides/files", llms.addressOf("guides/files.md", pages))
        assertEquals("$SITE/android/changelog", llms.addressOf("CHANGELOG.md", pages))
        assertEquals("$SITE/android/llms-full.txt", llms.addressOf("llms-full.txt", pages))
        assertEquals("$SITE/android/llms/api/components.md", llms.addressOf("api/components.md", pages))
        val ios = LlmsFiles(File("unused.zip"), SITE, Library.Ios)
        assertEquals("$SITE/ios/components/text-field", ios.addressOf("pages/text-field.md", pages))
        assertEquals("$SITE/ios/docs/guides/lint", ios.addressOf("guides/lint.md", pages))
        assertEquals("$SITE/ios/llms/pantrix-ui-ios.json", ios.addressOf("pantrix-ui-ios.json", pages))
    }

    @Test
    fun a_link_to_the_other_library_s_page_keeps_it_and_any_other_stays_in_its_own() {
        val turkish = Html(Language.Turkish)
        assertEquals("/tr/android/docs/installation#next", turkish.addressOf("/android/docs/installation#next"))
        assertEquals("/tr/docs/installation", turkish.addressOf("/docs/installation"))
        assertEquals("/android/docs/forms", Html(Language.English, Library.Android).addressOf("/docs/forms"))
    }

    private companion object {
        const val SITE = "https://pantrixui.com"

        val TEMPLATE =
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <title>Pantrix UI</title>
                <meta name="description" content="The app.">
            </head>
            <body>
                <!-- The app. -->
                <div id="app"></div>
            </body>
            </html>
            """.trimIndent()
    }
}
