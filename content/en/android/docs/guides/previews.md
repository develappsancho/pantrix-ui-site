---
title: Previewing a screen's states
description: Why the preview of a screen in Android Studio is drawn differently from day to day and from the app on a foldable, how a screen's states are previewed in its windows, in the app's theme, dark and light, and how a screenshot test draws the same states. The problem is not Pantrix's own: it is seen the same way in every Jetpack Compose app that previews its screens.
---

What is said of Compose was read in the sources of Google's Compose UI 1.13 (`Preview.kt`, `PreviewParameter.kt` in `ui-tooling-preview`) or seen in a test that runs in this repository; what was not tried is written in section 6.

## 1. The problem {#problem}

:::aside previews
### Symptom

*   A screen that shows today's date changes every day; the screenshot test drawn from the same state fails at the turn of the month.
*   The dark preview of a screen is a second function with `uiMode` written in it, and a screenshot test of the dark state draws it light: the test reads the dark mode from Robolectric's configuration, not from the preview's annotation.
*   The preview of the two halves of a foldable shows one pane: a preview's size has no fold, and nothing tells the screen the window is folded.
*   A screen's states are listed twice, once for the previews and once for the screenshot tests, and the two lists part.
:::

### Cause

*   **The theme reads its defaults from the device.** For an app that is right; in a preview the device is what the preview's configuration says: its night mode, and the clock of the machine the IDE runs on.
*   **`@Preview` says the size and the configuration, not the window's folds.** `widthDp`, `heightDp`, `locale`, `fontScale` and `uiMode` reach the preview; a fold is Jetpack WindowManager's, which a preview does not have.
*   **The test theme is a test's.** `PantrixTestTheme` fixes all of this, but stands in `com.pantrixui.android:testing`, which goes into the test source set alone: a preview in `main` cannot use it.

## 2. The solution {#fix}

:::table
| # | Piece | What it gives |
| :--- | :--- | :--- |
| 1 | **A preview theme around the app's theme.** Dark or light, the window and the clock are the preview's choice | The preview is the same every day, and in the window it says |
| 2 | **The states as a list.** A `PreviewParameterProvider` counts them | Each state is a preview, and the list is written once |
| 3 | **The windows as sizes.** `@Preview(widthDp, heightDp)`, and the window for what a size does not say | The screen is seen where it is laid out: a phone, a tablet, a fold |
| 4 | **The same states in a screenshot test.** The test walks the same list in `PantrixTestTheme` | What is previewed is what is checked |
:::

## 3. With Pantrix {#with}

### 3.1. The preview's theme

`PantrixPreviewTheme` is in `com.pantrixui.android:foundation` (`com.pantrixui.android.foundation.theme`). The app's own theme goes inside it: a theme inside another keeps what the outer one sets unless it sets it itself, and its own colours are dark or light as the outer one is.

:::table
| Parameter | Default | What it fixes |
| :--- | :--- | :--- |
| `dark` | `false` | Dark or light, whatever the preview's night mode |
| `window` | `null`: the preview's own | The window the screen is told it is in, its size and its folds; it stands over the whole preview |
| `clock` | `null`: the device's | The moment the screen reads: `rememberToday()`, a time picker's hour, a chart's moments |
| motion | Reduced | Nothing is drawn halfway |
:::

```kotlin
@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun CheckoutDarkPreview() {
    PantrixPreviewTheme(dark = true, clock = PreviewClock) {
        AppTheme { CheckoutScreen(state = CheckoutState.Filled) }
    }
}

/** Noon on 24 October 2026, UTC: the moment every preview and every screenshot shows. */
val PreviewInstant: Instant = Instant.parse("2026-10-24T12:00:00Z")

val PreviewClock = PantrixClock(
    object : Clock {
        override fun now(): Instant = PreviewInstant
    }
) { Duration.ZERO }
```

*   **The language is not fixed.** It is the preview's configuration's, `@Preview(locale = "tr")`, unless the app's theme inside gives one, as an app that keeps its own language does: `PantrixTheme(locale = …)`.
*   **`AppTheme` is the app's.** A theme built on a preset (`PantrixTheme(preset = Brand)`) takes the preset's dark or light colours by `dark`; a theme given its colours outright keeps them.

### 3.2. A screen's states

A `PreviewParameterProvider` counts the states once; a preview takes them as a parameter, and each is drawn as a preview of its own:

```kotlin
class CheckoutStates : PreviewParameterProvider<CheckoutState> {
    override val values = sequenceOf(CheckoutState.Empty, CheckoutState.Filled, CheckoutState.Failed)
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun CheckoutPreview(@PreviewParameter(CheckoutStates::class) state: CheckoutState) {
    PantrixPreviewTheme(clock = PreviewClock) { AppTheme { CheckoutScreen(state = state) } }
}
```

### 3.3. Windows

*   **A size is a `@Preview`.** `widthDp` and `heightDp` are the window the theme reads: 411×891 a phone, 800×1280 a tablet standing, 1280×800 one on its side. Several `@Preview`s stand on one function.
*   **What a size does not say is the window.** A fold, a posture, a pane: `PantrixPreviewTheme(window = PantrixWindow(DpSize(841.dp, 701.dp), posture = WindowPosture(listOf(fold))))`, a foldable's inner screen held like a book. The window stands over the whole preview, and an overlay opened in it covers it.

### 3.4. The same states in a screenshot test

The test walks the same provider on Robolectric, in `PantrixTestTheme` with the same dark and clock, and Roborazzi writes each state's image:

```kotlin
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class CheckoutScreenshotTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun every_state() = CheckoutStates().values.forEachIndexed { index, state ->
        runComposeUiTest {
            setContent {
                PantrixTestTheme(dark = true, clock = TestClock(PreviewInstant)) {
                    AppTheme { CheckoutScreen(state = state) }
                }
            }
            onRoot().captureRoboImage("screenshots/Checkout_$index.png")
        }
    }
}
```

`PantrixTestTheme` takes a `TestClock`, the preview a `PantrixClock`: the two are given the same moment. How a test runs is in [the testing guide](/docs/guides/testing).

## 4. Without Pantrix {#without}

The shortest form that can be copied into a project without the library: the values a theme would read from the device, given outright around the app's theme.

```kotlin
@Composable
fun FixedPreview(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppDark provides dark,               // the app's own local, which its theme reads in place of isSystemInDarkTheme()
        LocalAppClock provides PreviewClock,      // the app's own clock, which its screens read in place of Clock.System
        LocalLayoutDirection provides LayoutDirection.Ltr,
        content = content
    )
}
```

Each value the app's theme reads from the device needs a local of the app's own: a theme that calls `isSystemInDarkTheme()` or `Clock.System` itself cannot be fixed from outside.

## 5. Pitfalls {#pitfalls}

*   **`PantrixTestTheme` in a preview.** It is in `com.pantrixui.android:testing`, which goes into the test source set alone: a preview in `main` does not see it, and an app that adds it to `implementation` ships its test activity. A preview takes `PantrixPreviewTheme`.
*   **`uiMode` and the test.** `@Preview(uiMode = UI_MODE_NIGHT_YES)` turns the preview dark, and a screenshot test of the same state does not read the annotation: `dark = true` says it to both.
*   **A theme given its colours outright.** `PantrixTheme(colors = BrandLight)` inside the preview's theme stays light in a dark preview: the app chooses its set by `dark` itself, or builds its theme on a preset.

## 6. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| The dark and the light, the app's theme inside keeping the dark and taking its preset's dark colours, the clock and the window, which stands over the whole preview | `ui/foundation/src/test/.../theme/PantrixPreviewThemeTest.kt` (Robolectric) |
:::

### Looked at by hand

*   **The demo's "A preview's theme" example** on the nested theme page: a part drawn dark, on 24 October 2026, in a phone's window of 412 × 915dp, in the Harbor preset's dark colours, inside the demo's own theme; its Maestro flow passed on the Android emulator (2026-11-27).

### Not verified

*   A preview drawn in Android Studio's preview pane: `PantrixPreviewTheme` was drawn in tests and in the demo, not in an IDE.
*   The screenshot test of 3.4 as written: it puts together what the testing guide says, and was not run.

## 7. Where it is in this repository {#repository toc="7. In the repository"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/theme/PantrixPreviewTheme.kt`, and its test in `ui/foundation/src/test`.
*   The demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/NestedThemeSamples.kt` ("A preview's theme").
