package com.pantrixui.site

import kotlinx.browser.localStorage

/**
 * The reader's choice of a library in the browser's own storage, which stays in the browser and is sent nowhere. A
 * browser told to keep nothing refuses the storage: the choice then lasts as long as the page.
 */
fun webLibraryMemory(): LibraryMemory = TextLibraryMemory(
    read = { runCatching { localStorage.getItem(TextLibraryMemory.KEY) }.getOrNull() },
    write = { text -> runCatching { localStorage.setItem(TextLibraryMemory.KEY, text) } }
)
