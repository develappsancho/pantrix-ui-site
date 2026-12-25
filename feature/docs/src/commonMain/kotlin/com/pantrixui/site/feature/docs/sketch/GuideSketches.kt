package com.pantrixui.site.feature.docs.sketch

import androidx.compose.runtime.Composable
import com.pantrixui.site.core.designsystem.chrome.LocalLibrary
import com.pantrixui.site.core.model.Library

/** The guides' live sketches, by the key a guide's `:::aside` or `:::sketch` names. */
internal val GuideSketches: Map<String, @Composable () -> Unit> = mapOf(
    "keyboard-dismissal" to { KeyboardDismissalSketch() },
    "number-keyboard" to { ofLibrary({ NumberKeyboardSketch() }, { AndroidNumberKeyboardSketch() }) },
    "text-order" to { TextOrderSketch() },
    "number-format" to { NumberFormatSketch() },
    "date-time" to { DateTimeSketch() },
    "typography" to { TypographySketch() },
    "clipboard" to { ClipboardSketch() },
    "diagnostics" to { DiagnosticsSketch() },
    "files" to { FilesSketch() },
    "scroll-padding" to { ScrollPaddingSketch() },
    "system-bars" to { SystemBarsSketch() },
    "modal" to { ModalSketch() },
    "testing" to { TestingSketch() },
    "window-title" to { WindowTitleSketch() },
    "pointer-icons" to { PointerIconsSketch() },
    "keyboard-shortcuts" to { KeyboardShortcutsSketch() },
    "adaptive" to { AdaptiveSketch() },
    "adaptive-usage" to { AdaptiveUsageSketch() },
    "adaptive-rules" to { AdaptiveRulesSketch() },
    "web-fonts" to { WebFontsSketch() },
    "web-compatibility" to { WebCompatibilitySketch() },
    "ai" to { AiSketch() },
    "analytics" to { AnalyticsSketch() },
    "chart-export" to { ChartExportSketch() },
    "detekt" to { DetektSketch() },
    "material3" to { Material3Sketch() },
    "language" to { LanguageSketch() },
    "previews" to { ofLibrary({ PreviewsSketch() }, { AndroidPreviewsSketch() }) },
    "sharing" to { SharingSketch() },
    "semantics-tree" to { SemanticsTreeSketch() }
)

/** The sketch of a guide whose problem is another one in the other library's apps: the chosen library's. */
@Composable
private fun ofLibrary(
    multiplatform: @Composable () -> Unit,
    android: @Composable () -> Unit
) = when (LocalLibrary.current) {
    // A page of Compose Multiplatform's is drawn for its own library, whichever the reader has chosen.
    Library.Multiplatform, Library.Ios -> multiplatform()

    Library.Android -> android()
}
