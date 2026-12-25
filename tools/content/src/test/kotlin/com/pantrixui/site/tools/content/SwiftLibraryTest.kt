package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.ComponentPage
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Span
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The components of Pantrix UI iOS, read from the zip of its release, by the library for every platform's list. */
class SwiftLibraryTest {
    private val zip: File = createTempFile("documents", ".zip").toFile()
    private val every = ComponentList(
        listed = listOf(kotlin("Button", "PantrixButton", "button"), kotlin("Sheet", "PantrixSheet", "sheet")),
        pageTitles = mapOf("button" to "Button", "sheet" to "Sheet")
    )

    private fun kotlin(
        name: String,
        function: String,
        page: String
    ) = ListedComponent(name, function, "elements", "Its Kotlin annotation.", "com.pantrixui.a", page, listOf(name))

    /** The library as data, its words [button] and [label] in one language. */
    private fun library(
        button: String,
        label: String
    ): String =
        """
        { "library": { "version": "1.0.0" },
          "components": [
            { "name": "PantrixButton", "category": "elements", "description": "$button", "module": "PantrixComponents",
              "page": "button", "tags": ["Button"] },
            { "name": "View.pantrixSheet", "category": "overlays", "description": "A sheet.",
              "module": "PantrixComponents", "page": "sheet" },
            { "name": "PantrixChoiceChip", "category": "elements", "description": "Another one.",
              "module": "PantrixComponents", "page": "button" }
          ],
          "pages": [
            { "key": "button", "title": "Button", "summary": "", "features": ["**Sizes.** Five."],
              "components": ["PantrixButton"], "api": ["PantrixButton", "PantrixButtonStyle"],
              "examples": [ { "name": "SaveSample", "title": "Save", "description": "Saves.",
                "imports": ["PantrixComponents"], "code": "PantrixButton(\"Save\", tagKey: \"save\") {}" } ] },
            { "key": "sheet", "title": "Sheet", "summary": "", "features": [], "components": ["View.pantrixSheet"],
              "api": ["View.pantrixSheet"], "examples": [] }
          ],
          "declarations": [
            { "name": "PantrixButton", "kind": "struct", "isView": true, "module": "PantrixComponents",
              "pages": ["button"], "description": "$button\n\nIts variant says how prominent it is.\n\nMore.",
              "calls": [ { "signature": "init(_ text: String, style: PantrixButtonStyle? = nil, tagKey: String? = nil)",
                "description": "Makes one with a label.",
                "parameters": [
                  { "name": "text", "type": "String", "description": "$label" },
                  { "name": "style", "type": "PantrixButtonStyle?", "default": "nil", "description": "Its style." },
                  { "name": "tagKey", "type": "String?", "default": "nil",
                    "description": "Its key: the button is `Button_<tagKey>`." } ] } ] },
            { "name": "PantrixButtonStyle", "kind": "struct", "module": "PantrixComponents", "pages": ["button"],
              "description": "Its geometry.",
              "members": [ { "name": "height", "type": "CGFloat?", "description": "How tall it is." } ],
              "calls": [ { "signature": "init(height: CGFloat? = nil)",
                "parameters": [ { "name": "height", "type": "CGFloat?", "default": "nil", "description": "" } ] } ] },
            { "name": "View.pantrixSheet", "kind": "func", "module": "PantrixComponents", "pages": ["sheet"],
              "calls": [ { "signature": "func pantrixSheet(visible: Binding<Bool>) -> some View",
                "description": "Shows a sheet over the window, for a short task.\n\nIt is modal.",
                "parameters": [ { "name": "visible", "type": "Binding<Bool>", "description": "Shown?" } ] } ] }
          ] }
        """.trimIndent()

    init {
        ZipOutputStream(zip.outputStream()).use { out ->
            mapOf(
                "pantrix-ui-ios.json" to library("A button.", "The label."),
                "tr/pantrix-ui-ios.json" to library("Bir düğme.", "Etiket.")
            ).forEach { (name, text) ->
                out.putNextEntry(ZipEntry(name))
                out.write(text.toByteArray())
                out.closeEntry()
            }
        }
    }

    private val documents = LibraryDocuments(zip, Library.Ios)
    private val swift = SwiftLibrary(documents)

    @AfterTest
    fun tearDown() {
        zip.delete()
    }

    private fun page(
        key: String,
        language: Language = Language.English
    ): ComponentPage = ComponentReader(swift.components(every), swift.pages, library = Library.Ios)
        .pages(language).single { it.card.key == key }

    private fun List<Span>.words(): String = joinToString("") { (it as? Span.Text)?.text ?: (it as Span.Code).text }

    @Test
    fun its_components_are_the_site_s_own_in_their_order_and_what_stands_beside_one_is_no_page_of_its_own() {
        val listed = swift.components(every).listed
        assertEquals(listOf("button", "sheet"), listed.map { it.key })
        assertEquals(listOf("PantrixButton", "pantrixSheet"), listed.map { it.function })
        assertEquals("1.0.0", documents.version())
    }

    @Test
    fun a_component_it_lacks_stops_the_build() {
        val more = ComponentList(every.listed + kotlin("Lamp", "PantrixLamp", "lamp"), every.pageTitles)
        assertTrue("Lamp" in assertFailsWith<IllegalStateException> { swift.components(more) }.message.orEmpty())
    }

    @Test
    fun its_page_is_swift_with_its_import_its_code_and_its_forms() {
        val button = page("button")
        assertEquals("import PantrixComponents", button.importLine)
        assertEquals("Button · SwiftUI", button.windowTitle)
        val example = button.examples.single()
        assertEquals("save" to "swift", example.name to example.code.language)
        assertEquals("save", button.tagKey)
        val form = button.forms.single()
        assertEquals(listOf("text", "style", "tagKey"), form.parameters.map { it.name })
        assertNull(form.parameters.first().default, "it has to be given")
        assertEquals("nil", form.parameters[1].default)
        assertEquals("Makes one with a label.", form.description.words())
        assertEquals(listOf("PantrixButtonStyle"), button.types)
        assertEquals("How tall it is.", button.style?.fields?.single()?.description?.words(), "the property's words")
    }

    @Test
    fun a_page_opens_with_what_the_component_is_and_with_more_where_that_is_its_name_alone() {
        assertEquals("A button. Its variant says how prominent it is.", page("button").lead.words())
        assertEquals(
            "Shows a sheet over the window, for a short task.",
            page("sheet").lead.words(),
            "a modifier's own words"
        )
        val turkish = page("button", Language.Turkish)
        assertTrue(turkish.lead.words().startsWith("Bir düğme."))
        assertEquals("Etiket.", turkish.forms.single().parameters.first().description.words())
    }

    @Test
    fun the_search_lists_a_declaration_as_swift_calls_it() {
        val api = LibraryApi.ofSwift(documents.library, swift.components(every))
        assertEquals(listOf("PantrixButton", "PantrixButtonStyle", "View.pantrixSheet"), api.entries.map { it.title })
        assertEquals(listOf("View", "Struct", "Function"), api.entries.map { it.kind.english })
        assertEquals("sheet", api.byFunction[api.entries.last().name])
    }
}
