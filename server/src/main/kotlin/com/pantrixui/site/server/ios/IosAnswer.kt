package com.pantrixui.site.server.ios

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * What a tool answers.
 *
 * @property text its text, in Markdown for an assistant to read.
 * @property data the same as data, where a program may read it.
 * @property isMistake whether the call asked for something there is not: an assistant reads why, and asks again.
 */
internal class IosAnswer(
    val text: String,
    val data: JsonObject? = null,
    val isMistake: Boolean = false
) {
    companion object {
        fun mistake(text: String): IosAnswer = IosAnswer(text, isMistake = true)

        /** An answer of a list: how many were [found], the [lines] of those shown, and what gives more of one. */
        fun list(
            found: Int,
            what: String,
            lines: List<String>,
            next: String,
            data: JsonObject
        ): IosAnswer {
            val named = if (found == 1) what.dropLast(1) else what
            val first = if (lines.size < found) ", the first ${lines.size}" else ""
            return IosAnswer("$found $named$first:\n\n${lines.joinToString("\n")}\n\n$next", data)
        }

        /** The question at the end of a mistake, where a name is near the one asked for. */
        fun didYouMean(names: List<String>): String =
            if (names.isEmpty()) "" else " Did you mean ${names.joinToString { "`$it`" }}?"
    }
}

/** Fields of an answer's data, each a text, a number, or JSON already; one that is null is left out. */
internal fun dataOf(vararg fields: Pair<String, Any?>): JsonObject = JsonObject(
    fields.mapNotNull { (name, value) ->
        when (value) {
            null -> null
            is String -> name to JsonPrimitive(value)
            is Number -> name to JsonPrimitive(value)
            is JsonObject -> name to value
            is List<*> -> name to JsonArray(value.map { if (it is JsonObject) it else JsonPrimitive(it.toString()) })
            else -> error("No field of an answer is ${value::class}")
        }
    }.toMap()
)

/** A name without what every one of them starts with: `Sheet` of `View.pantrixSheet`. */
internal fun short(name: String): String = name.replace("View.pantrix", "").replace("Pantrix", "")
