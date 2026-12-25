package com.pantrixui.site.server

import io.modelcontextprotocol.kotlin.sdk.types.SUPPORTED_PROTOCOL_VERSIONS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.net.URI

/** An MCP server of the site's own: what it answers each request of the protocol with. */
internal fun interface McpServer {
    /**
     * The result of a request.
     *
     * @throws McpFault where it asks for something there is not.
     */
    fun answer(
        method: String,
        params: JsonObject
    ): JsonObject
}

/** A request that cannot be answered, by the protocol's [code] for why. */
internal class McpFault(
    val code: Int,
    message: String
) : Exception(message) {
    companion object {
        const val INVALID_REQUEST = -32600
        const val NO_METHOD = -32601
        const val INVALID_PARAMS = -32602
        const val PARSE_ERROR = -32700
        const val REFUSED = -32000
    }
}

/**
 * [server] over Streamable HTTP with no session, as the libraries' own servers answer (`PantrixMcp.http`): every POST
 * is answered by itself, in JSON, and a GET, which would open a stream, is refused, as the protocol allows. A request
 * from a web page of a host other than [origins] is refused too; an assistant's own process sends no origin, and is
 * answered.
 */
internal class McpHttp(
    private val origins: Set<String>,
    private val server: McpServer,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    /** What the site writes back: the HTTP [status], its [headers], and a message of the protocol or nothing. */
    class Response(
        val status: Int,
        val headers: Map<String, String> = emptyMap(),
        val body: String = ""
    )

    /** Answers one request made to the server's address, whatever its [method], beside the threads that serve HTTP. */
    @Suppress("RedundantSuspendModifier") // withContext suspends; detekt cannot read that it does.
    suspend fun answer(
        method: String,
        headers: Map<String, String>,
        body: String
    ): Response = withContext(dispatcher) { answerNow(method, headers, body) }

    private fun answerNow(
        method: String,
        headers: Map<String, String>,
        body: String
    ): Response {
        val given = headers.mapKeys { (name, _) -> name.lowercase() }
        val message by lazy { runCatching { Json.parseToJsonElement(body) }.getOrNull() }
        return refusal(method, given) ?: when {
            body.encodeToByteArray().size > MOST -> refused(TOO_LARGE, "The body is over $MOST bytes")
            message == null -> refused(BAD_REQUEST, "The body is no JSON", McpFault.PARSE_ERROR)
            else -> answered(message ?: JsonNull)
        }
    }

    /** Why a request is refused before its body is read, or null where it is not. */
    private fun refusal(
        method: String,
        header: Map<String, String>
    ): Response? {
        val origin = header["origin"]
        val version = header["mcp-protocol-version"]
        return when {
            origin != null && hostOf(origin) !in origins ->
                refused(FORBIDDEN, "A page of $origin may not call this server", McpFault.REFUSED)

            !method.equals("POST", ignoreCase = true) ->
                refused(NOT_ALLOWED, "The server answers POST alone", McpFault.REFUSED, "Allow" to "POST")

            header["accept"]?.let(::takesJson) == false ->
                refused(NOT_ACCEPTABLE, "The server answers in $JSON", McpFault.REFUSED)

            header["content-type"]?.substringBefore(';')?.trim()?.lowercase() != JSON ->
                refused(UNSUPPORTED, "A body is $JSON", McpFault.REFUSED)

            version != null && version !in SUPPORTED_PROTOCOL_VERSIONS ->
                refused(
                    BAD_REQUEST,
                    "Protocol version $version is none of ${SUPPORTED_PROTOCOL_VERSIONS.joinToString()}"
                )

            else -> null
        }
    }

    /** The answer to [message], one of the protocol or a list of them: nothing where none of them asks anything. */
    private fun answered(message: JsonElement): Response {
        val messages = ((message as? JsonArray)?.toList() ?: listOf(message))
            .map { it as? JsonObject ?: JsonObject(emptyMap()) }
        if (messages.isEmpty() || messages.any { methodOf(it) == null }) {
            return refused(BAD_REQUEST, "The body is a message or a list of them")
        }
        val answers = messages.mapNotNull(::answerTo)
        val body = if (message is JsonArray) JsonArray(answers) else answers.firstOrNull()
        return if (answers.isEmpty()) Response(ACCEPTED) else Response(OK, CONTENT, body.toString())
    }

    /** What a request is answered with, or null for a notification, which asks nothing. */
    private fun answerTo(message: JsonObject): JsonObject? = message["id"]?.let { id ->
        try {
            val params = message["params"] as? JsonObject ?: JsonObject(emptyMap())
            val result = server.answer(methodOf(message).orEmpty(), params)
            JsonObject(mapOf("jsonrpc" to JsonPrimitive("2.0"), "id" to id, "result" to result))
        } catch (fault: McpFault) {
            fault(id, fault.code, fault.message.orEmpty())
        }
    }

    private companion object {
        const val JSON = "application/json"
        val CONTENT = mapOf("Content-Type" to JSON)

        /** The largest body the server reads: a message to it is a few hundred bytes. */
        const val MOST = 64 * 1024

        const val OK = 200
        const val ACCEPTED = 202
        const val BAD_REQUEST = 400
        const val FORBIDDEN = 403
        const val NOT_ALLOWED = 405
        const val NOT_ACCEPTABLE = 406
        const val TOO_LARGE = 413
        const val UNSUPPORTED = 415

        /** The method a message asks for, without which it is no message. */
        fun methodOf(message: JsonObject): String? = (message["method"] as? JsonPrimitive)?.contentOrNull

        fun fault(
            id: JsonElement,
            code: Int,
            message: String
        ): JsonObject = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", id)
            putJsonObject("error") {
                put("code", code)
                put("message", message)
            }
        }

        /** A refusal: a message of the protocol with no request's id, since it answers the request as a whole. */
        fun refused(
            status: Int,
            message: String,
            code: Int = McpFault.INVALID_REQUEST,
            vararg headers: Pair<String, String>
        ): Response = Response(status, CONTENT + headers, fault(JsonNull, code, message).toString())

        /** Whether an `Accept` header takes JSON: by its name, or by a wildcard for its kind or for any. */
        fun takesJson(accept: String): Boolean = accept.split(',')
            .map { it.substringBefore(';').trim().lowercase() }
            .any { it == JSON || it == "application/*" || it == "*/*" }

        /** The host an `Origin` header names, with no scheme and no port; the header itself where it is no address. */
        fun hostOf(origin: String): String =
            runCatching { URI(origin).host }.getOrNull()?.lowercase() ?: origin.lowercase()
    }
}
