package com.pantrixui.site.feature.android

import com.pantrixui.site.core.base.BaseViewModel
import com.pantrixui.site.core.base.UiAction
import com.pantrixui.site.core.base.UiEffect
import com.pantrixui.site.core.base.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * The start page of Pantrix UI Android, as its screen draws it.
 *
 * @property copied whether the line that installs the library was just copied: its button says so for a moment.
 */
data class AndroidUiState(val copied: Boolean = false) : UiState

/** What the user does on the page. */
sealed interface AndroidAction : UiAction {
    /** Copies the line that installs the library. */
    data object CopyInstall : AndroidAction

    /** Tells the model whether the platform took the line: [done] when it did. */
    data class Copied(val done: Boolean) : AndroidAction

    /** Opens what a link leads to: a page of the site, or a web address. */
    data class OpenLink(val href: String) : AndroidAction
}

/** What the page asks of the platform: to open a page or an address, or to copy a text. */
sealed interface AndroidEffect : UiEffect {
    /** Opens the page of the site at [path]. */
    data class Navigate(val path: String) : AndroidEffect

    /** Opens [url], a web address, outside the site. */
    data class OpenUrl(val url: String) : AndroidEffect

    /** Puts [text] on the clipboard. */
    data class Copy(val text: String) : AndroidEffect
}

/** The model of the page: it opens its links and copies the line that installs the library. */
class AndroidViewModel : BaseViewModel<AndroidUiState, AndroidAction, AndroidEffect>(AndroidUiState()) {
    private var copiedReset: Job? = null

    override fun handle(action: AndroidAction) {
        when (action) {
            AndroidAction.CopyInstall -> sendEffect(AndroidEffect.Copy(AndroidSay.INSTALL))

            is AndroidAction.Copied -> if (action.done) showCopied()

            is AndroidAction.OpenLink -> sendEffect(
                if (action.href.startsWith("/")) {
                    AndroidEffect.Navigate(action.href)
                } else {
                    AndroidEffect.OpenUrl(action.href)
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
