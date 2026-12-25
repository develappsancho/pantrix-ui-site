package com.pantrixui.site.core.designsystem

import androidx.compose.ui.text.TextStyle
import com.pantrixui.foundation.token.typography.PantrixTypography
import com.pantrixui.site.core.model.Language

/**
 * What the site's sans is asked for in a text of [language], or null for nothing. Plus Jakarta Sans draws `f` and `i`
 * as one letter, whose `i` has no dot: in Turkish that is another letter, and "grafik" was read "grafık". The typeface
 * has a rule of its own for Turkish, but Compose does not tell Skia the language a style names (seen in 1.13.0), so the
 * two are asked for apart. Without quotation marks: Skia passes over a feature written `"liga" 0`.
 */
internal fun ligaturesIn(language: Language): String? = if (language == Language.Turkish) "liga 0" else null

/** These styles with [features] asked of the typeface, but for the code's, which is set in another. */
internal fun PantrixTypography.asking(features: String?): PantrixTypography {
    if (features == null) return this

    fun TextStyle.asking() = copy(fontFeatureSettings = features)
    return copy(
        display = display.asking(),
        headline = headline.asking(),
        title = title.asking(),
        callout = callout.asking(),
        body = body.asking(),
        label = label.asking(),
        footnote = footnote.asking(),
        caption = caption.asking()
    )
}
