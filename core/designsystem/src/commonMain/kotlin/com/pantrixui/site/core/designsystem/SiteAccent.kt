package com.pantrixui.site.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.color.PantrixColor
import com.pantrixui.foundation.token.color.PantrixColors
import com.pantrixui.site.core.model.Library

/**
 * The colour the site wears for a library, by which a reader sees at a glance whose pages they are on: Compose
 * Multiplatform's is Pantrix's own blue, Jetpack Compose's a teal and SwiftUI's a violet. A green or an orange would
 * be read as the success and the warning they mean elsewhere on a page.
 *
 * It is the frame's and the pages' alone: the mark, the buttons, the links, what is chosen. Where a page shows the
 * library, a component's examples and the values of its styles or the foundations, it is drawn in [PantrixPreset]
 * whatever the library, so that what is drawn is what its tables say ([InPantrixColors]).
 *
 * @property mark the fill of the site's mark, the same in both themes.
 * @property primary what stands in the place of the preset's primary role.
 * @property line the edge of what is tinted in it.
 */
@Immutable
internal class SiteAccent private constructor(
    val mark: Color,
    val primary: PantrixColor,
    val line: Color
) {
    companion object {
        /** The accent of [library] in the light theme, or in the [dark] one. */
        fun of(
            library: Library,
            dark: Boolean
        ): SiteAccent = when (library) {
            Library.Multiplatform -> if (dark) BlueInDark else Blue
            Library.Android -> if (dark) TealInDark else Teal
            Library.Ios -> if (dark) VioletInDark else Violet
        }

        private val PantrixBlue = Color(0xFF2264FF)
        private val AndroidTeal = Color(0xFF0F7B7D)
        private val SwiftViolet = Color(0xFF6D4AFF)
        private val NearBlack = Color(0xFF05070A)

        private val Blue = SiteAccent(PantrixBlue, PantrixPreset.colors(dark = false).primary, Color(0xFFCFDFFF))
        private val BlueInDark = SiteAccent(PantrixBlue, PantrixPreset.colors(dark = true).primary, Color(0xFF264795))

        private val Teal = SiteAccent(
            mark = AndroidTeal,
            primary = PantrixColor(
                color = AndroidTeal,
                onColor = Color.White,
                container = Color(0xFFE1F3F3),
                onContainer = Color(0xFF0B5F61)
            ),
            line = Color(0xFFB9DFE0)
        )
        private val TealInDark = SiteAccent(
            mark = AndroidTeal,
            primary = PantrixColor(
                color = Color(0xFF3FC1C4),
                onColor = NearBlack,
                container = Color(0xFF0D2B2D),
                onContainer = Color(0xFF8FE0E2)
            ),
            line = Color(0xFF1C5558)
        )

        private val Violet = SiteAccent(
            mark = SwiftViolet,
            primary = PantrixColor(
                color = SwiftViolet,
                onColor = Color.White,
                container = Color(0xFFEFEAFF),
                onContainer = Color(0xFF4C2FB8)
            ),
            line = Color(0xFFD5CAFF)
        )
        private val VioletInDark = SiteAccent(
            mark = SwiftViolet,
            primary = PantrixColor(
                color = Color(0xFF9B83FF),
                onColor = NearBlack,
                container = Color(0xFF241A4A),
                onContainer = Color(0xFFC9BBFF)
            ),
            line = Color(0xFF46359A)
        )
    }
}

/** These colours with [accent] in the place of the primary role, and of the ring round what the keyboard is on. */
internal fun PantrixColors.wearing(accent: SiteAccent): PantrixColors =
    copy(primary = accent.primary, focusRing = accent.primary.color)

/**
 * [content] in the colours of [PantrixPreset] whatever the library chosen, and in the site's theme otherwise: for what
 * shows the preset itself.
 */
@Composable
fun InPantrixColors(content: @Composable () -> Unit) {
    val dark = SiteTheme.colors.dark
    PantrixTheme(colors = PantrixPreset.colors(dark)) {
        CompositionLocalProvider(LocalSiteColors provides SiteColors.of(dark), content = content)
    }
}
