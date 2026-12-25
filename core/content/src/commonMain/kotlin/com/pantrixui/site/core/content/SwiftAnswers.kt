package com.pantrixui.site.core.content

import com.pantrixui.site.core.model.ComponentHit
import com.pantrixui.site.core.model.DeclarationDetail
import com.pantrixui.site.core.model.DeclarationHit
import com.pantrixui.site.core.model.DeclarationPart
import com.pantrixui.site.core.model.ExampleNamed
import kotlinx.serialization.Serializable

/** What a search of the components finds. */
@Serializable
internal class SwiftComponents(
    val total: Int,
    val components: List<SwiftComponent>
)

/** A component: a view, or a modifier of a view. */
@Serializable
internal class SwiftComponent(
    val name: String,
    val module: String,
    val category: String,
    val page: String,
    val description: String,
    val keywords: List<String> = emptyList()
) {
    /** `PantrixButton` is the button, `View.pantrixSheet` the sheet and `PantrixSnackbarHost` the snackbar. */
    fun hit() = ComponentHit(
        name = name.removePrefix("View.pantrix").removePrefix("Pantrix").removeSuffix("Host"),
        function = name,
        category = GROUPS[category] ?: category,
        page = page,
        description = plain(description),
        keywords = keywords,
        import = module,
        artifact = module
    )
}

/** A component as data, with its declaration where its name is a type's or a modifier's. */
@Serializable
internal class SwiftCard(
    val component: SwiftComponent,
    val declaration: SwiftDeclaration? = null
)

/** The examples of a component's page. */
@Serializable
internal class SwiftExamples(
    val page: String,
    val examples: List<ExampleNamed> = emptyList()
)

/** What a search of the API finds, or the declarations of a name. */
@Serializable
internal class SwiftDeclarations(
    val total: Int = 0,
    val declarations: List<SwiftDeclaration>
)

/** A public declaration: its ways of making it where it is a type. */
@Serializable
internal class SwiftDeclaration(
    val name: String,
    val kind: String,
    val module: String,
    val signature: String? = null,
    val description: String = "",
    val calls: List<SwiftCall> = emptyList(),
    val members: List<DeclarationPart> = emptyList(),
    val pages: List<String> = emptyList()
) {
    fun hit() = DeclarationHit(
        title = name,
        name = name.substringAfterLast('.'),
        kind = kind,
        module = module,
        artifact = module,
        packageName = module,
        import = module,
        description = plain(description)
    )

    /** The whole of it: how it is made where it is, or how it is declared, and what it takes or has. */
    fun whole() = DeclarationDetail(
        name = name,
        kind = kind,
        signature = calls.firstOrNull()?.signature ?: signature.orEmpty(),
        description = plain(description),
        entries = if (kind == "enum") members.map { it.plain() } else emptyList(),
        parameters = calls.firstOrNull()?.parameters.orEmpty().ifEmpty { members }.map { it.plain() },
        pages = pages
    )

    /** The code its documentation uses it with, or the way it is made where that has none. */
    fun use(): String? = (listOf(description) + calls.map { it.description })
        .firstNotNullOfOrNull { CODE.find(it)?.groupValues?.get(1) }
        ?: calls.firstOrNull()?.signature
}

/** A way to make a type, or a modifier as it is called. */
@Serializable
internal class SwiftCall(
    val signature: String,
    val description: String = "",
    val parameters: List<DeclarationPart> = emptyList()
)

/** What a search of the icons finds. */
@Serializable
internal class SwiftIcons(
    val total: Int,
    val icons: List<DeclarationPart>
)

/** The site's groups of components, by the names Pantrix UI iOS has for those it calls otherwise. */
private val GROUPS = mapOf(
    "form" to "inputs",
    "containers" to "container",
    "adaptive" to "container",
    "overlays" to "overlay",
    "charts" to "chart"
)

/** A block of Swift in a declaration's documentation. */
private val CODE = Regex("""```swift\n([\s\S]*?)\n```""")

/** A link round its words, and the marks of Markdown a card does not draw: code, weight, a list's dash. */
private val LINK = Regex("""\[([^\]]*)\]\([^)]*\)""")
private val MARKS = Regex("""`|\*\*|^[-|>] ?""")

/** [text] with its marks of Markdown taken off. */
internal fun plain(text: String): String = text.replace(LINK, "$1").replace(MARKS, "")

private fun DeclarationPart.plain() = copy(description = plain(description))
