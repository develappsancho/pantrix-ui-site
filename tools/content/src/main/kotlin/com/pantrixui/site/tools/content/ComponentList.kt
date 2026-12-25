package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.ComponentGroups
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * A component as a library's documents list it.
 *
 * @property name its name, the same in every library: `TextArea`.
 * @property function what draws it: `PantrixTextArea`.
 * @property group the group the site shows it in.
 * @property description what its annotation says it is, in English.
 * @property packageName the package it is imported from, or the module.
 * @property page the key of the demo's page that documents it.
 * @property tags the automation tags it gives.
 */
internal data class ListedComponent(
    val name: String,
    val function: String,
    val group: String,
    val description: String,
    val packageName: String,
    val page: String,
    val tags: List<String>
) {
    /** The key of its page on the site. */
    val key: String = ComponentReader.keyOf(name)
}

/**
 * The components a library's documents list, in the order the site shows them.
 *
 * @property listed the components: the demo's order within each group, and the groups in the site's.
 * @property pageTitles what each of the demo's pages is called, by its key.
 */
internal class ComponentList(
    val listed: List<ListedComponent>,
    val pageTitles: Map<String, String>
) {
    companion object {
        /** The list of [json], the text of `pantrix-ui.json`: a Kotlin library's. */
        fun read(json: String): ComponentList {
            val written = Json.parseToJsonElement(json).jsonObject
            val all = written.getValue("components").jsonArray.map { it.jsonObject }.map { component ->
                ListedComponent(
                    name = component.string("name"),
                    function = component.string("function"),
                    group = component.string("category"),
                    description = component.string("description"),
                    packageName = component.string("package"),
                    page = component.string("page"),
                    tags = component.strings("tags")
                )
            }
            val unknown = all.map { it.group }.distinct() - ComponentGroups.keys.toSet()
            check(unknown.isEmpty()) { "The library has components in groups the site does not show: $unknown" }
            return ComponentList(
                ComponentGroups.keys.flatMap { group -> all.filter { it.group == group } },
                pageTitlesOf(written)
            )
        }

        /** What each page of [library], a library as data, is called, by its key. */
        fun pageTitlesOf(library: JsonObject): Map<String, String> = library.getValue("pages").jsonArray
            .associate { page -> page.jsonObject.string("key") to page.jsonObject.string("title") }
    }
}

/** The text of the field [name], which is there. */
internal fun JsonObject.string(name: String): String = getValue(name).jsonPrimitive.content

/** The texts of the list [name], none where there is no such field. */
internal fun JsonObject.strings(name: String): List<String> =
    get(name)?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty()
