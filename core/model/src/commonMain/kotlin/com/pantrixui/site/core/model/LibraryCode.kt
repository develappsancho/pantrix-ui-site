package com.pantrixui.site.core.model

/**
 * Code the site writes for an app on Compose Multiplatform, as an app on [library] has it. The two Kotlin libraries'
 * calls are the same: the packages they are imported from are not, nor where an app's words, fonts and pictures come
 * from. Swift is another language, and is written, not turned ([writtenFor]): for Pantrix UI iOS the code is left as
 * it is.
 */
fun String.inLibrary(library: Library): String = when (library) {
    Library.Multiplatform, Library.Ios -> this
    Library.Android -> replace(PACKAGES, "${library.packageName}.").replace(RESOURCES, "R.")
}

/** This block of code as an app on [library] has it ([inLibrary]), its colours kept. */
fun Block.Code.inLibrary(library: Library): Block.Code = when (library) {
    Library.Multiplatform, Library.Ios -> this

    // A name the highlighter colours is a token of its own: `Res`, and `.string.save` after it.
    Library.Android -> copy(
        lines = lines.map { line ->
            line.map { if (it.text == "Res") it.copy(text = "R") else it.copy(text = it.text.inLibrary(library)) }
        }
    )
}

/**
 * A page's code by its headings, as an app on [library] has it: the Kotlin turned for the two Kotlin libraries
 * ([inLibrary]), and for Swift what the page writes beside it, under the same heading's anchor and `-swift`.
 */
fun Map<String, Block.Code>.writtenFor(library: Library): Map<String, Block.Code> {
    val kotlin = filterKeys { !it.endsWith(SWIFT) }
    return if (library == Library.Ios) {
        kotlin.mapValues { (anchor, code) -> this[anchor + SWIFT] ?: code }
    } else {
        kotlin.mapValues { (_, code) -> code.inLibrary(library) }
    }
}

/** What ends the anchor of a page's code in Swift. */
private const val SWIFT = "-swift"

/** What a length is written in: iOS's points, or Compose's dp. */
val Library.unit: String
    get() = if (this == Library.Ios) "pt" else "dp"

/** These words with their lengths in [library]'s unit: `600dp` is `600pt` in Swift. */
fun Words.measuredIn(library: Library): Words =
    Words(english.replace(LENGTH, library.unit), turkish.replace(LENGTH, library.unit))

/** [name], an entry of one of the library's enums, as this library's code writes it: `Expanded`, or `expanded`. */
fun Library.entryName(name: String): String = if (this ==
    Library.Ios
) {
    name.replaceFirstChar { it.lowercase() }
} else {
    name
}

/** The `dp` after a number. */
private val LENGTH = Regex("""(?<=\d)dp""")

/** Compose Multiplatform's packages, and not those of Pantrix UI Android, which start as they do. */
private val PACKAGES = Regex("""\bcom\.pantrixui\.(?!android\.)""")

/** The resources of a Compose Multiplatform module, `Res.string.save`. */
private val RESOURCES = Regex("""\bRes\.(?=(string|font|drawable|plurals|array)\.)""")
