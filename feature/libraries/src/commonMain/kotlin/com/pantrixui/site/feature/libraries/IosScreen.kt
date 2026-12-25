package com.pantrixui.site.feature.libraries

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The start page of Pantrix UI iOS, with its model: what the library for SwiftUI is, how an app starts with it,
 * how it differs from Compose Multiplatform's, and the way on.
 *
 * @param onNavigate what opening a page of the site does, given its path.
 */
@Composable
fun IosRoute(onNavigate: (String) -> Unit) {
    LibraryStartRoute(IosSay.Page, onNavigate)
}

/**
 * The start page of Pantrix UI iOS, drawn from its [state] ([LibraryStart]).
 *
 * @param state what the page's model holds.
 * @param onAction where what the user does goes.
 * @param modifier the screen's modifier.
 */
@Composable
fun IosScreen(
    state: LibraryUiState,
    onAction: (LibraryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LibraryStart(IosSay.Page, state, onAction, modifier)
}
