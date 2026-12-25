package com.pantrixui.site.server.ios

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `pantrix-ui-ios.json`, Pantrix UI iOS as data in one language, as much of it as the server answers from. Its schema,
 * `pantrix-ui-ios.schema.json` beside it, says what every field is; a field that would say nothing is left out of it.
 */
@Serializable
internal class IosLibrary(
    val library: Named,
    val categories: List<Category>,
    val pages: List<Page>,
    val components: List<Component>,
    val declarations: List<Declaration>,
    val icons: List<Note>
) {
    /** The library's name and version. */
    @Serializable
    class Named(
        val name: String,
        val version: String
    )

    /** A group of the demo's pages. */
    @Serializable
    class Category(val key: String)

    /** A page of the demo: what it documents, and the examples it compiles and draws. */
    @Serializable
    class Page(
        val key: String,
        val title: String,
        val path: String,
        val summary: String,
        val api: List<String> = emptyList(),
        val examples: List<Example> = emptyList()
    )

    /** An example's code, with what it imports and the names in it that are the demo's own. */
    @Serializable
    class Example(
        val name: String,
        val title: String,
        val description: String? = null,
        val imports: List<String> = emptyList(),
        val code: String,
        val ownNames: List<Note> = emptyList()
    )

    /** A name and what it is: an icon, or a name of the demo's own. */
    @Serializable
    class Note(
        val name: String,
        val description: String
    )

    /** A component: `PantrixButton`, or `View.pantrixSheet` for one that is a modifier. */
    @Serializable
    class Component(
        val name: String,
        val module: String,
        val category: String,
        val page: String,
        val description: String,
        val keywords: List<String> = emptyList(),
        val tags: List<String> = emptyList()
    )

    /** What the library declares: a type with its members, a function, or what is added to a type of Apple's. */
    @Serializable
    class Declaration(
        val name: String,
        val kind: String,
        val module: String,
        val source: String,
        val signature: String? = null,
        val description: String? = null,
        val calls: List<Call> = emptyList(),
        val members: List<Member> = emptyList()
    )

    /** A way to make a declaration or to call it. */
    @Serializable
    class Call(
        val signature: String,
        val description: String? = null,
        val parameters: List<Parameter> = emptyList(),
        val returns: String? = null
    )

    /** A parameter of a call; without a [standard] it has to be given. */
    @Serializable
    class Parameter(
        val name: String,
        val type: String,
        @SerialName("default") val standard: String? = null,
        val description: String = ""
    )

    /** A value of an `enum`, or what a type has. */
    @Serializable
    class Member(
        val name: String,
        val type: String? = null,
        val description: String = ""
    )
}
