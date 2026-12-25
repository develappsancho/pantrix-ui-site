package com.pantrixui.site.core.model

/**
 * Code the site writes for an app on Compose Multiplatform, as an app on [library] has it. The two Kotlin libraries'
 * calls are the same: the packages they are imported from are not, nor where an app's words, fonts and pictures come
 * from. Swift is another language, and is written, not turned: for Pantrix UI iOS the code is left as it is.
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

/** Compose Multiplatform's packages, and not those of Pantrix UI Android, which start as they do. */
private val PACKAGES = Regex("""\bcom\.pantrixui\.(?!android\.)""")

/** The resources of a Compose Multiplatform module, `Res.string.save`. */
private val RESOURCES = Regex("""\bRes\.(?=(string|font|drawable|plurals|array)\.)""")
