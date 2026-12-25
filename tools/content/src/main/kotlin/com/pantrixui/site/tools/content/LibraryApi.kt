package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Words
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * A library's declarations as the site's search lists them, and which component's page each is found on.
 *
 * @property entries the declarations.
 * @property byFunction the key of a component's page, by what draws the component.
 * @property byDemoPage the key of the first component the demo documents on a page, by the page's key.
 */
internal class LibraryApi(
    val entries: List<Entry>,
    val byFunction: Map<String, String>,
    val byDemoPage: Map<String, String>
) {
    /**
     * A declaration.
     *
     * @property name its name, which [byFunction] knows a component by.
     * @property title its name as code calls it.
     * @property kind what it is.
     * @property packageName the package it is in, or the module.
     * @property demoPages the demo's pages that document it, by their keys.
     */
    class Entry(
        val name: String,
        val title: String,
        val kind: Words,
        val packageName: String,
        val demoPages: List<String>
    )

    companion object {
        /** The declarations of [json], the text of `pantrix-ui.json`: a Kotlin library's. */
        fun ofKotlin(json: String): LibraryApi {
            val library = Json.parseToJsonElement(json).jsonObject
            val listed = library.getValue("components").jsonArray.map { it.jsonObject }
            return LibraryApi(
                entries = library.declarations().map { declaration ->
                    val name = declaration.string("name")
                    Entry(
                        name = name,
                        title = titleOf(name, declaration["signature"]?.jsonPrimitive?.content.orEmpty()),
                        kind = kindOf(
                            declaration.string("kind"),
                            declaration["composable"]?.jsonPrimitive?.booleanOrNull == true
                        ),
                        packageName = declaration.string("package"),
                        demoPages = declaration.strings("pages")
                    )
                },
                byFunction = listed.associate {
                    it.string("function") to ComponentReader.keyOf(it.string("name"))
                },
                byDemoPage = listed.groupBy { it.string("page") }
                    .mapValues { (_, all) -> ComponentReader.keyOf(all.first().string("name")) }
            )
        }

        /**
         * The declarations of [json], the text of `pantrix-ui-ios.json`, whose components are [components]. One is
         * called in Swift as its data names it: `View.pantrixSheet`, `PantrixButtonVariant.colors`.
         */
        fun ofSwift(
            json: String,
            components: ComponentList
        ): LibraryApi = LibraryApi(
            entries = Json.parseToJsonElement(json).jsonObject.declarations().map { declaration ->
                val name = declaration.string("name")
                val isView = declaration["isView"]?.jsonPrimitive?.booleanOrNull == true
                Entry(
                    name = name.removePrefix("View."),
                    title = name,
                    kind = if (isView) Words("View", "Görünüm") else swiftKindOf(declaration.string("kind")),
                    packageName = declaration.string("module"),
                    demoPages = declaration.strings("pages")
                )
            },
            byFunction = components.listed.associate { it.function to it.key },
            byDemoPage = components.listed.groupBy { it.page }.mapValues { (_, all) -> all.first().key }
        )

        private fun JsonObject.declarations(): List<JsonObject> =
            getValue("declarations").jsonArray.map { it.jsonObject }

        /** A declaration's name as code calls it: `Modifier.clearFocusOnTap` for an extension, else its name. */
        fun titleOf(
            name: String,
            signature: String
        ): String {
            val receiver = Regex(
                """(?:fun|val|var)\s+(?:<[^>]*>\s+)?([A-Z][A-Za-z0-9_]*)(?:<[^>]*>)?\.${Regex.escape(name)}\b"""
            )
                .find(signature)?.groupValues?.get(1)
            return if (receiver != null) "$receiver.$name" else name
        }

        private fun kindOf(
            kind: String,
            composable: Boolean
        ): Words = when {
            composable -> Words("Composable", "Composable")
            kind == "function" -> Words("Function", "Fonksiyon")
            kind == "class" -> Words("Class", "Sınıf")
            kind == "enum" -> Words("Enum", "Enum")
            kind == "interface" -> Words("Interface", "Arayüz")
            kind == "object" -> Words("Object", "Nesne")
            kind == "property" -> Words("Property", "Özellik")
            else -> Words("Annotation", "İşaret")
        }

        private fun swiftKindOf(kind: String): Words = when (kind) {
            "func" -> Words("Function", "Fonksiyon")
            "struct" -> Words("Struct", "Struct")
            "class" -> Words("Class", "Sınıf")
            "enum" -> Words("Enum", "Enum")
            "protocol" -> Words("Protocol", "Protokol")
            "typealias" -> Words("Type alias", "Tip takma adı")
            else -> Words("Property", "Özellik")
        }
    }
}
