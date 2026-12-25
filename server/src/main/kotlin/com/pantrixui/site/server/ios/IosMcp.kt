package com.pantrixui.site.server.ios

import com.pantrixui.site.server.McpFault
import com.pantrixui.site.server.McpServer
import io.modelcontextprotocol.kotlin.sdk.types.LATEST_PROTOCOL_VERSION
import io.modelcontextprotocol.kotlin.sdk.types.SUPPORTED_PROTOCOL_VERSIONS
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Pantrix UI iOS's MCP server, answered by the site: the tools, the prompts and the resources of the library's own,
 * which is written in Swift and runs on a Mac alone (`ai/mcp` in its repository), out of the same documents and in the
 * same words. What that one changes with a release is changed here with the version the site takes.
 *
 * The documents are read once, by the first message that needs them.
 *
 * @param read what gives the answers: the documents among the server's resources, or a test's.
 */
internal class IosMcp(read: () -> IosAnswers = { IosAnswers() }) : McpServer {
    private val answers by lazy(read)

    override fun answer(
        method: String,
        params: JsonObject
    ): JsonObject = when (method) {
        "initialize" -> initialized(params.text("protocolVersion"))
        "ping" -> JsonObject(emptyMap())
        "tools/list" -> listOf("tools", IosTools.map { it.listed })
        "tools/call" -> called(params)
        "prompts/list" -> listOf("prompts", IosPrompts.map { it.listed })
        "prompts/get" -> prompted(params)
        "resources/list" -> listOf("resources", IosResources.map { it.listed })
        "resources/templates/list" -> listOf("resourceTemplates", listOf(IosResource.Template))
        "resources/read" -> read(params.text("uri").orEmpty())
        else -> throw McpFault(McpFault.NO_METHOD, "Method not found: $method")
    }

    private fun initialized(version: String?): JsonObject = buildJsonObject {
        put("protocolVersion", version?.takeIf { it in SUPPORTED_PROTOCOL_VERSIONS } ?: LATEST_PROTOCOL_VERSION)
        putJsonObject("capabilities") {
            listOf("tools", "prompts", "resources").forEach { offered ->
                putJsonObject(offered) { put("listChanged", false) }
            }
        }
        putJsonObject("serverInfo") {
            put("name", IosDocuments.SKILL_NAME)
            put("title", "Pantrix UI iOS")
            put("version", answers.documents.library.library.version)
        }
        put("instructions", INSTRUCTIONS)
    }

    private fun called(params: JsonObject): JsonObject {
        val name = params.text("name")
        val tool = IosTools.firstOrNull { it.name == name }
            ?: throw McpFault(McpFault.INVALID_PARAMS, "Unknown tool: $name")
        val call = IosTool.Call(params["arguments"] as? JsonObject ?: JsonObject(emptyMap()))
        val missing = tool.needs?.takeIf { call.text(it) == null }
        val given = if (missing == null) {
            tool.answer(answers, call)
        } else {
            IosAnswer.mistake("`${tool.name}` needs `$missing`.")
        }
        return buildJsonObject {
            putJsonArray("content") { addJsonObject { text(given.text) } }
            given.data?.let { put("structuredContent", it) }
            if (given.isMistake) put("isError", true)
        }
    }

    private fun prompted(params: JsonObject): JsonObject {
        val name = params.text("name")
        val prompt = IosPrompts.firstOrNull { it.name == name }
            ?: throw McpFault(McpFault.INVALID_PARAMS, "Unknown prompt: $name")
        val given = (params["arguments"] as? JsonObject).orEmpty()
            .mapNotNull { (key, value) -> (value as? JsonPrimitive)?.contentOrNull?.let { key to it } }
            .toMap()
        return buildJsonObject {
            put("description", prompt.description)
            putJsonArray("messages") {
                addJsonObject {
                    put("role", "user")
                    putJsonObject("content") { text(prompt.text(answers, given)) }
                }
            }
        }
    }

    private fun read(uri: String): JsonObject {
        val whole = IosResources.firstOrNull { it.uri == uri }
        val text = if (whole != null) whole.text(answers) else documentAt(uri)
        if (text == null) throw McpFault(McpFault.INVALID_PARAMS, "Resource not found: $uri")
        return buildJsonObject {
            putJsonArray("contents") {
                addJsonObject {
                    put("uri", uri)
                    put("mimeType", whole?.mimeType ?: IosResource.MARKDOWN)
                    put("text", text)
                }
            }
        }
    }

    /** The document [uri] names by its key, or null where it names none. */
    private fun documentAt(uri: String): String? = uri.takeIf { it.startsWith(IosResource.DOCUMENTS) }
        ?.let { answers.pages.document(it.removePrefix(IosResource.DOCUMENTS), DocumentLanguage.English) }
        ?.takeUnless { it.isMistake }
        ?.text

    private companion object {
        const val INSTRUCTIONS =
            "Pantrix UI iOS's own documents: a design system for iOS apps in SwiftUI, on Apple's frameworks alone. " +
                "Read get_rules before writing code with it. search_components finds a component by what it is for, " +
                "get_component gives its page with examples that compile, get_component_metadata its parameters in " +
                "their order, and get_api any declaration. search_documentation looks through the pages, the guides " +
                "(guide/testing) and the skill's references on how the parts fit together (skill/forms), which " +
                "get_documentation_page gives. What these do not know is not in the library."

        fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull

        fun listOf(
            name: String,
            items: List<JsonObject>
        ): JsonObject = JsonObject(mapOf(name to JsonArray(items)))

        fun kotlinx.serialization.json.JsonObjectBuilder.text(text: String) {
            put("type", "text")
            put("text", text)
        }
    }
}
