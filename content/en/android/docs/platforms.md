---
title: On Android
description: The activity that draws the app, what the theme takes from the system by itself, what changes from one version of Android to another, and the windows an app is drawn in: a phone's, a tablet's, a foldable's.
section: Getting started
---

## One activity, one theme {#entry}

The activity draws the app edge to edge, with the theme at its root. Nothing else is set up: the theme tells the content its window, its language and the system's settings.

```kotlin MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PantrixTheme { App() } }
    }
}
```

:::rows
- **Under the bars**: `enableEdgeToEdge()` lets the app draw behind the status bar and the navigation bar. `PantrixScaffold` keeps its content clear of them, and of a cutout.
- **The bars' icons**: They follow the app's theme and not the system's: dark on a light app, light on a dark one. An app that sets its bars itself gives `followSystemBars = false`.
- **Made again**: Android makes an activity again when the screen turns or the window changes, unless the manifest says otherwise. What a screen keeps with `rememberSaveable` comes back.
:::

## What the theme takes from the system {#conventions}

:::table By itself
| What | What the components do with it |
| --- | --- |
| Touch target | 48dp, with a mouse too: a compact density does not shrink it |
| Focus | A ring that shows for a keyboard alone, thicker while high contrast text is on |
| Dark mode | Light or dark as the system is, unless the app says |
| Remove animations | Every duration of `PantrixTheme.motion` is nought |
| Font size | The type scale is in sp, and grows with it |
| Language | The system's, or the one chosen for the app in Android 13's settings; right to left with it |
| Touch feedback | A haptic by the system's own constants, as its setting allows |
:::

The components play their own haptics and take their own focus. An app reads the same settings where it draws something of its own: `systemReduceMotion()`, `systemIsInHighContrast()`, `systemDifferentiatesWithoutColor()`.

## By version {#versions}

The library runs from Android 7.0, API 24, with no desugaring of the app's own. Where Android itself behaves otherwise, the components follow it:

:::table What changes
| Android | What is different there |
| --- | --- |
| 7.0 and 7.1 | One font file stands for every weight, and Android draws the bold itself |
| 8.0 and newer | A variable font's weights are drawn from its file |
| 10 and older | A pick of pictures opens the documents' picker with only pictures in it, in place of the photo picker |
| 12 and newer | The system tells the reader when an app reads the clipboard |
| 13 and newer | The system shows what was copied, so a copy button says nothing more; a language can be chosen for the app alone |
| 15 and newer | An app built for it is drawn edge to edge in any case |
:::

## Every window an app is drawn in {#windows}

An app is not always the whole screen: half of a split screen, a window in a tablet's desktop mode, a foldable's inner screen. `PantrixTheme.window` is the window it has, and says its size class and its posture.

:::rows
- **A tablet**: `PantrixListDetailScaffold` shows two panes from 840dp on, and one below it, with the system's back between them.
- **A foldable**: Held like a book or set on a table, the scaffolds meet at the fold by themselves, and the overlays keep to one half of it.
- **A keyboard**: A shortcut for the whole window, Ctrl+K, is written once: [Keyboard shortcuts](/docs/guides/keyboard-shortcuts).
- **A mouse**: A handle that resizes shows a double arrow: [Resize pointers](/docs/guides/pointer-icons).
:::

:::callout
**A layout reads the window, not the device.** A tablet in split screen gives a phone's window, and a phone on its side is short: [Fitting the window](/docs/guides/adaptive).
:::

## On a test's device {#automation}

The outermost theme makes the tags the resource ids that Maestro and UI Automator find. A `Popup` or `Dialog` of the app's own is a window of its own, and puts `Modifier.pantrixAutomationRoot()` on its root.

## Where next {#next}

:::cards
- [Forms](/docs/forms): Fields, rules and a form's submission.
- [Testing](/docs/testing): The same screen on every machine.
- [Fitting the window](/docs/guides/adaptive): Size classes, panes and folds.
- [System bars that follow the theme](/docs/guides/system-bars): The bars in the app's own light or dark.
:::
