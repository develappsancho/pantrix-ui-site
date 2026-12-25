package com.pantrixui.site.feature.docs.sketch

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.inputs.textfield.PantrixTextField
import com.pantrixui.foundation.date.PantrixClock
import com.pantrixui.foundation.date.rememberToday
import com.pantrixui.foundation.keyboard.clearFocusOnTap
import com.pantrixui.foundation.platform.numberKeyboardOptions
import com.pantrixui.foundation.theme.PantrixPreviewTheme
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.content.PhoneFrame
import com.pantrixui.site.core.designsystem.content.SketchControls
import com.pantrixui.site.core.designsystem.content.SketchFigure
import com.pantrixui.site.core.designsystem.content.SketchNote
import com.pantrixui.site.core.designsystem.content.SketchSwitch
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Words
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * The number keyboard guide's sketch for an Android app: a field of a quantity and Android's keyboard of numbers,
 * drawn, whose action stands on a key of its own beside signs that are no number. Without the field's own check each
 * sign goes into it; with `DigitsOnly` the field turns them down.
 */
@Composable
internal fun AndroidNumberKeyboardSketch() {
    val language = LocalLanguage.current
    var check by rememberSaveable { mutableStateOf(true) }
    var note by remember { mutableStateOf(QuantitySay.Start) }
    val field = remember { TextFieldState("12") }
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val focus = LocalFocusManager.current
    LaunchedEffect(focused) { if (focused) note = QuantitySay.Open }
    SketchFigure(caption = QuantitySay.Caption.of(language)) {
        PhoneFrame {
            SketchPhoneScreen(
                app = QuantitySay.App.of(language),
                title = QuantitySay.Title.of(language),
                modifier = Modifier.clearFocusOnTap(),
                overlay = {
                    if (focused) {
                        DrawnKeyboard(
                            rows = ANDROID_NUMBERS,
                            onKey = { key ->
                                note = when {
                                    key.label == ACTION -> QuantitySay.Sent
                                    key.label == BACKSPACE || key.label.all { it.isDigit() } -> QuantitySay.Open
                                    check -> QuantitySay.refused(key.label)
                                    else -> QuantitySay.taken(key.label)
                                }
                                key.typeInto(field, digitsOnly = check)
                                if (key.label == ACTION) focus.clearFocus()
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                            keyHeight = KEY_HEIGHT
                        )
                    }
                }
            ) {
                Column {
                    NoSystemKeyboard {
                        PantrixTextField(
                            state = field,
                            label = QuantitySay.Label.of(language),
                            keyboardOptions = numberKeyboardOptions(ImeAction.Done),
                            inputTransformation = if (check) DigitsOnly else null,
                            interactionSource = interactions,
                            modifier = Modifier.fillMaxWidth(),
                            tagKey = "sketch_quantity"
                        )
                    }
                }
            }
        }
        SketchControls {
            SketchSwitch(
                code = "DigitsOnly",
                checked = check,
                onToggle = {
                    check = !check
                    note = if (check) QuantitySay.On else QuantitySay.Off
                },
                tag = "sketch_digitsOnly"
            )
            SketchNote(note.of(language))
        }
    }
}

/** What pressing this key does to [field]: what it types, where [digitsOnly] lets it, and delete takes one back. */
private fun KeyCap.typeInto(
    field: TextFieldState,
    digitsOnly: Boolean
) {
    when {
        label == ACTION -> Unit
        label == BACKSPACE -> field.edit { if (length > 0) replace(length - 1, length, "") }
        !digitsOnly || label.all { it.isDigit() } -> field.edit { append(if (label == SPACE) " " else label) }
    }
}

/** Turns down, whole, a change that holds anything but a digit: the guide's own check. */
private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}

private const val ACTION = "✓"
private const val BACKSPACE = "⌫"
private const val SPACE = "␣"
private const val KEY_HEIGHT = 38

/** Android's keyboard of numbers, as the one most phones come with has it: signs, a space and the action's own key. */
private val ANDROID_NUMBERS: List<List<KeyCap>> = listOf(
    keys("123") + KeyCap("-", letter = false),
    keys("456") + KeyCap(SPACE, letter = false),
    keys("789") + KeyCap(BACKSPACE, letter = false),
    listOf(KeyCap(",", letter = false), KeyCap("0"), KeyCap(".", letter = false), KeyCap(ACTION, letter = false))
)

/** The words of the number keyboard's sketch, in each language. */
private object QuantitySay {
    val App = Words("Shop", "Mağaza")
    val Title = Words("How many?", "Kaç tane?")
    val Label = Words("Quantity", "Adet")
    val Start = Words("Tap the quantity to type it.", "Yazmak için adede dokun.")
    val Open = Words(
        "The keyboard of numbers has a minus, a space, a comma and a full stop beside its digits. Press one.",
        "Sayı klavyesinde rakamların yanında eksi, boşluk, virgül ve nokta var. Birine bas."
    )
    val Sent = Words("The action key sent the quantity.", "Eylem tuşu adedi gönderdi.")
    val On = Words("The field takes digits alone.", "Alan yalnızca rakam alıyor.")
    val Off = Words(
        "The field takes whatever its keyboard offers.",
        "Alan, klavyesi ne sunarsa onu alıyor."
    )
    val Caption = Words(
        "Pantrix’s own text field and keyboard options, running on this page; the keyboard is drawn.",
        "Pantrix'in kendi metin alanı ve klavye seçenekleri bu sayfada çalışıyor; klavye çizildi."
    )

    fun refused(key: String) = Words("The field turned “$key” down.", "Alan “$key” tuşunu geri çevirdi.")

    fun taken(key: String) = Words(
        "The field took “$key”, which is no digit.",
        "Alan “$key” tuşunu aldı; o bir rakam değil."
    )
}

/**
 * The previews guide's sketch for an app for one platform, Android's or iOS's: a screen that says the day, drawn in
 * `PantrixPreviewTheme` in the light or the dark. With a clock of the preview's own the day is the same whenever it is
 * drawn; without one it is this machine's, and the picture is another tomorrow.
 */
@Composable
internal fun PreviewedDaySketch() {
    val language = LocalLanguage.current
    var dark by rememberSaveable { mutableStateOf(false) }
    var fixed by rememberSaveable { mutableStateOf(true) }
    SketchFigure(caption = DaySay.Caption.of(language)) {
        PhoneFrame {
            PantrixPreviewTheme(dark = dark, clock = PreviewClock.takeIf { fixed }) {
                Box(Modifier.fillMaxSize().background(PantrixTheme.colors.background).padding(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PantrixText(text = DaySay.Title.of(language), style = PantrixTheme.typography.title)
                        val today = rememberToday()
                        PantrixText(
                            text = PantrixTheme.strings.longDate(today.day, today.month, today.year),
                            color = PantrixTheme.colors.textSecondary
                        )
                        PantrixButton(
                            text = DaySay.Button.of(language),
                            onClick = {},
                            fullWidth = true,
                            tagKey = "sketch_preview_button"
                        )
                    }
                }
            }
        }
        SketchControls {
            SketchSwitch(
                code = codeOf("clock = PreviewClock", "clock: PreviewClock()"),
                checked = fixed,
                onToggle = { fixed = !fixed },
                tag = "sketch_preview_clock"
            )
            SketchSwitch(
                code = codeOf("dark = true", "dark: true"),
                checked = dark,
                onToggle = { dark = !dark },
                tag = "sketch_preview_dark"
            )
            SketchNote((if (fixed) DaySay.Fixed else DaySay.Moving).of(language))
        }
    }
}

/** The guide's own clock: noon on 24 October 2026, UTC, the moment every preview shows. */
private val PreviewClock = PantrixClock(
    object : Clock {
        override fun now(): Instant = Instant.parse("2026-10-24T12:00:00Z")
    }
) { Duration.ZERO }

/** The words of the previews' sketch, in each language. */
private object DaySay {
    val Title = Words("Delivered today", "Bugün teslim")
    val Button = Words("Track the order", "Siparişi izle")
    val Fixed = Words(
        "The day is the preview’s own: the picture is the same whenever it is drawn.",
        "Gün önizlemenin kendi günü: ne zaman çizilirse çizilsin resim aynı."
    )
    val Moving = Words(
        "The day is this machine’s: tomorrow the picture is another one.",
        "Gün bu makinenin günü: yarın resim başka olacak."
    )
    val Caption = Words(
        "Pantrix’s own preview theme, running on this page.",
        "Pantrix'in kendi önizleme teması, bu sayfada çalışıyor."
    )
}
