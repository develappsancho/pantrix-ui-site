package com.pantrixui.site

import com.pantrixui.site.core.model.Library

/**
 * Where an app keeps the reader's choice of a library from one run to the next: it opens in it. The entry points of
 * Android, iOS and the desktop give their own, in [startSiteKoin]; one that gives none forgets the choice as it closes.
 * The web gives none (owner, 2026-12-30): an address opens the same page for everyone, the site's first page in Compose
 * Multiplatform, and only an address that names a library opens in another. A test, and a tool that draws the site,
 * give none either.
 */
interface LibraryMemory {
    /** The library kept, or null where none has been chosen yet. */
    fun read(): Library?

    /** Keeps [library]. */
    fun write(library: Library)
}

/** Keeps nothing past the app's own run. */
internal object NoLibraryMemory : LibraryMemory {
    override fun read(): Library? = null

    override fun write(library: Library) = Unit
}

/**
 * The choice kept as a text of the platform's own small store, by [KEY]: what [read] and [write] do with it is each
 * platform's.
 *
 * @param read the text kept, or null for none.
 * @param write what keeps a text.
 */
class TextLibraryMemory(
    private val read: () -> String?,
    private val write: (String) -> Unit
) : LibraryMemory {
    override fun read(): Library? = Library.of(read.invoke())

    override fun write(library: Library) = write.invoke(library.key)

    companion object {
        /** What the choice is kept under. */
        const val KEY: String = "pantrixui.library"
    }
}
