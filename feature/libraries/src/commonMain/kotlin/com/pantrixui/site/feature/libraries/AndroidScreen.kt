package com.pantrixui.site.feature.libraries

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The start page of Pantrix UI Android, with its model: what the library for Jetpack Compose is, how it differs from
 * Compose Multiplatform's, and the way into it.
 *
 * @param onNavigate what opening a page of the site does, given its path.
 */
@Composable
fun AndroidRoute(onNavigate: (String) -> Unit) {
    LibraryStartRoute(AndroidSay.Page, onNavigate)
}

/**
 * The start page of Pantrix UI Android, drawn from its [state] ([LibraryStart]).
 *
 * @param state what the page's model holds.
 * @param onAction where what the user does goes.
 * @param modifier the screen's modifier.
 */
@Composable
fun AndroidScreen(
    state: LibraryUiState,
    onAction: (LibraryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LibraryStart(AndroidSay.Page, state, onAction, modifier)
}
