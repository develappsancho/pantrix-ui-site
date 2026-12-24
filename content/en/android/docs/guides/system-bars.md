---
title: System bars that follow the theme
description: Why, in an Android app with a dark theme switch of its own, the parts the system draws, the status bar and the navigation bar, stay in the system's dark mode, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app that lets its reader choose its theme and draws edge to edge.
---

What is said here of Android was read in androidx.activity's `EdgeToEdge.kt` and androidx.core's `WindowInsetsControllerCompat`. What could not be verified is counted in section 7.

## 1. The problem {#problem}

:::aside system-bars
### Symptom

*   The app's own switch turns the theme dark; the system stays in its light mode. The status bar's clock and icons stay dark and cannot be read on the dark ground, and so do the navigation bar's buttons.
*   The other way round happens too: the system is dark, the app light. The icons stay light and are lost on a white ground.
:::

### Cause

How the bars look is not in the app's theme but in the window:

:::table
| What | What sets it | By default |
| :--- | :--- | :--- |
| The status bar's icons | `WindowInsetsControllerCompat.isAppearanceLightStatusBars` (a bar with dark icons is called a light bar) | `enableEdgeToEdge()` sets it by the system's night mode (`SystemBarStyle.auto`) |
| The navigation bar's icons | `WindowInsetsControllerCompat.isAppearanceLightNavigationBars` | The same |
| The software keyboard | The input method's own theme | The system's mode |
:::

No API of Compose reaches them: `isSystemInDarkTheme()` only reads the system's mode, and tells the window nothing of the app's choice.

## 2. The solution {#fix}

The outermost theme is the one place that knows whether the screen is dark or light. After every composition it sets the window's bar icons. A theme inside it (a dark card on a light screen) leaves the bars alone: the window's bars belong to the screen as a whole.

## 3. With Pantrix {#with}

`PantrixTheme` does it by itself; the app writes nothing for it. The dark its reader chose is given to the theme, and the bars follow:

```kotlin
val dark = settings.dark ?: isSystemInDarkTheme()
PantrixTheme(preset = Brand, colors = rememberPantrixColors(Brand, darkTheme = dark)) {
    App()
}
```

*   **Edge to edge:** the app still calls `enableEdgeToEdge()`; the bars are see-through and the app draws behind them. The theme sets the icons `enableEdgeToEdge` chose by the system's mode again by its own ground, at every change.
*   **Dark** is read from the theme's ground: the theme is dark where its `background` is nearer black than white.
*   **The keyboard is not the app's.** The input method draws it in its own theme, which follows the system's mode: a dark app may open a light keyboard.

### 3.1. An app that sets its bars itself

An app that paints its bars in colours of its own (and does not draw edge to edge), or chooses their icons itself, tells the theme to leave them:

```kotlin
PantrixTheme(preset = Brand, followSystemBars = false) {
    App()
}
```

Pantrix's own layers (a sheet, a dialog) still read their window's icons from the app's window: the app's choice reaches them too.

## 4. Without Pantrix {#without}

### 4.1. The composable

```kotlin
/** Makes the system's bars follow the [dark] theme; called once, inside the outermost theme. */
@Composable
fun FollowSystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.activity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            // Android calls a bar with dark icons a light bar.
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
```

### 4.2. At the app's root

At the app's root, right inside its theme:

```kotlin
MyTheme(dark = dark) {
    FollowSystemBars(dark)
    App()
}
```

## 5. Testing {#testing}

The bars' state is read under Robolectric: a test sets the theme dark and light and asks the activity's window for its icons.

```kotlin
@Test
fun the_bars_icons_follow_the_theme_as_it_changes() = runComposeUiTest {
    var dark by mutableStateOf(true)
    var activity: Activity? = null
    setContent {
        activity = LocalActivity.current
        PantrixTheme(darkTheme = dark) { Box(Modifier.size(8.dp)) }
    }
    val window = checkNotNull(activity).window
    val bars = WindowCompat.getInsetsController(window, window.decorView)
    assertFalse(bars.isAppearanceLightStatusBars)
    dark = false
    waitForIdle()
    assertTrue(bars.isAppearanceLightStatusBars)
}
```

A preview draws no system bars: what the icons look like is seen on a device or an emulator.

## 6. Pitfalls {#pitfalls}

*   **Themes inside themes.** A dark card inside a light screen must not change the bars. Only the outermost theme sets them.
*   **The order of `enableEdgeToEdge`.** `enableEdgeToEdge()` sets the icons by the system's mode. Called after the composition, it overwrites the theme's: it is called in `onCreate`, before `setContent`.
*   **A `ContextWrapper`.** `LocalView.current.context` is not always an `Activity`; the activity is reached through the wrappers.
*   **A dialog's window.** A `Dialog` is a window of its own, with bars of its own; Pantrix's layers give them the app's icons, and a `Dialog` of the app's own sets them itself.
*   **Coloured bars.** In an app that does not draw edge to edge and paints its bars in a colour of its own, the icons are chosen by that colour, not by the theme's ground: `followSystemBars = false`.

## 7. Verification {#verification}

### Tests

*   `ui/foundation`'s tests (`SystemBarsTest`, Robolectric): the icons follow the theme's dark and change as it changes; `followSystemBars = false` leaves the app's setting alone; a theme inside another changes nothing of the bars.

### Seen on the emulator

*   On the Android emulator (API 34, a phone of 411dp, the system light, 2026-11-27), in the demo: in its light theme the status bar's clock and icons were dark; with its own switch turned to the dark theme they were white on the dark ground. The keyboard of a field stayed light, in the system's mode.
*   On a real phone (a Galaxy S10e, Android 12, a navigation bar with three buttons, the system light, 2026-12-24), in the demo: in the light theme the buttons were dark on a light ground, with the app's own switch turned to the dark theme they were light on a dark ground, and back again they were dark. Android's own scrim stands behind the buttons (`enableEdgeToEdge`): in the dark theme it is a little darker than the app's bar.

### Behaviours broken by hand

*   None in this repository: the tests were not tried against the setting taken out.

### Not verified

*   The other way round on a device: the system dark and the app's switch light.

## 8. Where it is in this repository {#repository toc="8. In the repository"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/SystemBars.kt`.
*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/theme/PantrixTheme.kt`: the outermost theme and `followSystemBars`.
*   `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/SystemBarsTest.kt`.
