package com.pantrixui.site.server

import com.pantrixui.mcp.PantrixMcp
import org.springframework.http.ResponseEntity
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.pantrixui.android.mcp.PantrixMcp as PantrixAndroidMcp

/**
 * The libraries' MCP servers over Streamable HTTP: an assistant is given an address, as
 * `claude mcp add --transport http pantrix-ui https://pantrixui.com/mcp`, and asks the library's documents for what it
 * needs, with no Java and no jar on its machine. Pantrix UI's is at `/mcp`, and Pantrix UI Android's, the library for
 * Jetpack Compose, at `/mcp/android`: a project is given the one of the library it is written with, so that its
 * assistant is never told the other's packages.
 *
 * The protocol is the library's and the HTTP is Spring's: each request goes to `PantrixMcp.http` as it came, whatever
 * its method, and its answer goes back as it is.
 */
@RestController
class McpEndpoint(
    site: SiteProperties
) {
    private val multiplatform = PantrixMcp.http(origins = site.hosts)
    private val android = PantrixAndroidMcp.http(origins = site.hosts)

    /** Answers a request made to `/mcp`, with the request's [body] where it has one. */
    @RequestMapping("/mcp")
    suspend fun answer(
        request: ServerHttpRequest,
        @RequestBody(required = false) body: String?
    ): ResponseEntity<String> = multiplatform.answer(request.method.name(), request.given(), body.orEmpty())
        .let { response(it.status, it.headers, it.body) }

    /** Answers a request made to `/mcp/android`, with the request's [body] where it has one. */
    @RequestMapping("/mcp/android")
    suspend fun answerForAndroid(
        request: ServerHttpRequest,
        @RequestBody(required = false) body: String?
    ): ResponseEntity<String> = android.answer(request.method.name(), request.given(), body.orEmpty())
        .let { response(it.status, it.headers, it.body) }

    private fun ServerHttpRequest.given(): Map<String, String> = headers.toSingleValueMap()

    private fun response(
        status: Int,
        given: Map<String, String>,
        body: String
    ): ResponseEntity<String> {
        val response = ResponseEntity.status(status)
            .headers { headers -> given.forEach { (name, value) -> headers.set(name, value) } }
        return if (body.isEmpty()) response.build() else response.body(body)
    }
}
