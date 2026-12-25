package com.pantrixui.site.core.content

import com.pantrixui.site.core.model.AskComponent
import com.pantrixui.site.core.model.ComponentHits
import com.pantrixui.site.core.model.ComponentSnippet
import com.pantrixui.site.core.model.DeclarationDetail
import com.pantrixui.site.core.model.DeclarationHits
import com.pantrixui.site.core.model.DocumentHits
import com.pantrixui.site.core.model.ExampleList
import com.pantrixui.site.core.model.IconHit
import com.pantrixui.site.core.model.IconHits
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.PageNamed
import kotlinx.serialization.json.put

/**
 * The answers of Pantrix UI iOS's MCP server, whose data is Swift's: a module is imported whole, a type has the prefix
 * in its name, and a way to make it stands in place of a function. They are read as the page shows every library's.
 *
 * @param server the server, asked a tool at a time.
 */
class SwiftAskRepository(private val server: McpClient) : AskRepository {
    override suspend fun searchComponents(
        query: String,
        language: Language,
        limit: Int
    ): ComponentHits {
        val found = server.call("search_components", SwiftComponents.serializer(), language) {
            put("query", query)
            put("limit", limit)
        }
        return ComponentHits(found.total, found.components.map { it.hit() })
    }

    override suspend fun component(
        function: String,
        language: Language
    ): AskComponent {
        val card = server.call("get_component_metadata", SwiftCard.serializer(), language) { put("name", function) }
        val hit = card.component.hit()
        return AskComponent(
            name = hit.name,
            function = hit.function,
            category = hit.category,
            description = hit.description,
            keywords = hit.keywords,
            import = hit.import,
            artifact = hit.artifact,
            page = hit.page,
            snippets = listOfNotNull(card.declaration?.use()?.let { ComponentSnippet(title = "", code = it) })
        )
    }

    override suspend fun examples(
        function: String,
        language: Language
    ): ExampleList {
        val listed = server.call("list_examples", SwiftExamples.serializer(), language) { put("component", function) }
        return ExampleList(PageNamed(listed.page, listed.page), listed.examples)
    }

    override suspend fun searchApi(
        query: String,
        language: Language,
        limit: Int
    ): DeclarationHits {
        val found = server.call("search_api", SwiftDeclarations.serializer(), language) {
            put("query", query)
            put("limit", limit)
        }
        return DeclarationHits(found.total, found.declarations.map { it.hit() })
    }

    override suspend fun declaration(
        title: String,
        language: Language
    ): List<DeclarationDetail> =
        server.call("get_api", SwiftDeclarations.serializer(), language) { put("name", title) }
            .declarations
            .map { it.whole() }

    override suspend fun searchIcons(
        query: String,
        language: Language,
        limit: Int
    ): IconHits {
        val found = server.call("search_icons", SwiftIcons.serializer(), language) {
            put("query", query)
            put("limit", limit)
        }
        return IconHits(found.total, found.icons.map { IconHit(it.name, ".${it.name}", it.description) })
    }

    override suspend fun searchDocumentation(
        query: String,
        language: Language,
        limit: Int
    ): DocumentHits {
        val found = server.call("search_documentation", DocumentHits.serializer(), language) {
            put("query", query)
            put("limit", limit)
        }
        val documents = found.documents.map { it.copy(summary = plain(it.summary), line = it.line?.let(::plain)) }
        return found.copy(documents = documents)
    }
}
