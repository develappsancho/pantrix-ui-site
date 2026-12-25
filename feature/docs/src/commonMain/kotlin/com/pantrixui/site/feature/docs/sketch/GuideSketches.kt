package com.pantrixui.site.feature.docs.sketch

import androidx.compose.runtime.Composable
import com.pantrixui.site.core.designsystem.chrome.LocalLibrary
import com.pantrixui.site.core.model.Library

/** The guides' live sketches, by the key a guide's `:::aside` or `:::sketch` names. */
internal val GuideSketches: Map<String, @Composable () -> Unit> = mapOf(
    "keyboard-dismissal" to { KeyboardDismissalSketch() },
    "number-keyboard" to { ofLibrary({ NumberKeyboardSketch() }, android = { AndroidNumberKeyboardSketch() }) },
    "text-order" to { ofLibrary({ TextOrderSketch() }, ios = { LineOrderSketch() }) },
    "number-format" to { NumberFormatSketch() },
    "date-time" to { DateTimeSketch() },
    "typography" to { TypographySketch() },
    "clipboard" to { ofLibrary({ ClipboardSketch() }, ios = { IosClipboardSketch() }) },
    "diagnostics" to { DiagnosticsSketch() },
    "files" to { FilesSketch() },
    "scroll-padding" to { ofLibrary({ ScrollPaddingSketch() }, ios = { ListEndSketch() }) },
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
    "previews" to {
        ofLibrary({ PreviewsSketch() }, android = { PreviewedDaySketch() }, ios = { PreviewedDaySketch() })
    },
    "sharing" to { SharingSketch() },
    "semantics-tree" to { SemanticsTreeSketch() },
    // Two guides that Pantrix UI iOS has under keys of its own.
    "accessibility-tree" to { AccessibilityTreeSketch() },
    "lint" to { LintSketch() }
)

/** The sketch of a guide whose problem is another one in another library's apps: the chosen library's. */
@Composable
private fun ofLibrary(
    multiplatform: @Composable () -> Unit,
    android: @Composable () -> Unit = multiplatform,
    ios: @Composable () -> Unit = multiplatform
) = when (LocalLibrary.current) {
    Library.Multiplatform -> multiplatform()
    Library.Android -> android()
    Library.Ios -> ios()
}
