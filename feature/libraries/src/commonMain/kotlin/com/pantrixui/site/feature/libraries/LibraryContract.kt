package com.pantrixui.site.feature.libraries

import com.pantrixui.site.core.base.BaseViewModel
import com.pantrixui.site.core.base.UiAction
import com.pantrixui.site.core.base.UiEffect
import com.pantrixui.site.core.base.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * The start page of a library for one platform, as its screen draws it.
 *
 * @property copied whether the line that installs the library was just copied: its button says so for a moment.
 */
data class LibraryUiState(val copied: Boolean = false) : UiState

/** What the user does on the page. */
sealed interface LibraryAction : UiAction {
    /** Copies the line that installs the library. */
    data object CopyInstall : LibraryAction

    /** Tells the model whether the platform took the line: [done] when it did. */
    data class Copied(val done: Boolean) : LibraryAction

    /** Opens what a link leads to: a page of the site, or a web address. */
    data class OpenLink(val href: String) : LibraryAction
}

/** What the page asks of the platform: to open a page or an address, or to copy a text. */
sealed interface LibraryEffect : UiEffect {
    /** Opens the page of the site at [path]. */
    data class Navigate(val path: String) : LibraryEffect

    /** Opens [url], a web address, outside the site. */
    data class OpenUrl(val url: String) : LibraryEffect

    /** Puts [text] on the clipboard. */
    data class Copy(val text: String) : LibraryEffect
}

/**
 * The model of the page: it opens its links and copies the line that installs the library.
 *
 * @param install that line, as an app writes it.
 */
class LibraryViewModel(private val install: String) : BaseViewModel<LibraryUiState, LibraryAction, LibraryEffect>(
    LibraryUiState()
) {
    private var copiedReset: Job? = null

    override fun handle(action: LibraryAction) {
        when (action) {
            LibraryAction.CopyInstall -> sendEffect(LibraryEffect.Copy(install))

            is LibraryAction.Copied -> if (action.done) showCopied()

            is LibraryAction.OpenLink -> sendEffect(
                if (action.href.startsWith("/")) {
                    LibraryEffect.Navigate(action.href)
                } else {
                    LibraryEffect.OpenUrl(action.href)
                }
            )
        }
    }

    private fun showCopied() {
        copiedReset?.cancel()
        updateState { copy(copied = true) }
        copiedReset = launch {
            delay(COPIED_FOR)
            updateState { copy(copied = false) }
        }
    }

    private companion object {
        /** How long the button says the line was copied. */
        val COPIED_FOR = 2.seconds
    }
}
