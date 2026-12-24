---
title: Introduction
description: Pantrix UI Android is a design system and an adaptive UI library for an Android app on Jetpack Compose: phones, tablets, foldables and Chromebooks, from Android 7.0, built on Compose Foundation with no Material dependency.
section: Getting started
---

## What it is {#what}

:::facts
- Components: {{components}}, in {{groups}} groups
- Runs on: Android 7.0 and newer, API 24
- Built on: Google's Compose, BOM 2026.12.00
- Dependency: Compose Foundation alone
- Languages: English, Turkish, Arabic
- Licence: Apache 2.0
:::

The theme follows Android's own conventions: its touch target of 48dp, a focus ring that shows for a keyboard alone, the back gesture, the system's font size and its reduced motion. Nothing in the screen's code says so.

```kotlin App.kt
import androidx.compose.ui.res.stringResource
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

@Composable
fun App() {
    PantrixTheme {
        PantrixButton(text = stringResource(R.string.save), onClick = { /* … */ }, tagKey = "save")
    }
}
```

## What it holds {#modules}

:::table The modules
- `com.pantrixui.android:components`: The {{components}} components: elements, inputs, dates, containers, navigation, overlays, data and charts. It brings `foundation` and `annotations` with it
- `com.pantrixui.android:foundation`: The theme and its presets, the tokens, the window and its folds, languages, and the device's services: the clipboard, files, sharing, shortcuts, haptics
- `com.pantrixui.android:testing`: For an app's tests: finding by tag, a theme that is the same on every machine, doubles of the device's services
- `com.pantrixui.android:material3`: The bridge to Material 3, both ways, for an app that moves a screen at a time
- `com.pantrixui.android:detekt-rules`: The rules an app keeps, for its own detekt
- `com.pantrixui.android:mcp`: The MCP server and the documents that teach the library to a coding assistant
:::

## What it keeps to {#principles}

:::rows
- **No Material**: The library depends on Compose Foundation alone. An app that keeps Material 3 bridges the two themes with `com.pantrixui.android:material3`.
- **Windows, not devices**: A layout reads the window it is drawn in, its size class, its posture and its folds. Half of a split screen is a window of its own.
- **A tag on every control**: Each control is tagged `Component_key` from its `tagKey`, the same in every language: a test and a Maestro flow find it by that.
- **Read aloud**: Each component says to TalkBack what it is, what it holds and what it does.
- **Start and end**: Every component turns round in a language read from right to left.
:::

:::callout
**The names are Pantrix UI's.** The components, their parameters, the tokens and the tags are those of the library for Compose Multiplatform, in a package of their own. A screen moves from one to the other by its imports and its resources: [what changes](/docs/compatibility#moving).
:::

## Where next {#next}

:::cards
- [Installation](/docs/installation): The repository, the dependency and the theme.
- [Theming](/docs/theming): Colour roles, type, shapes and a brand's preset.
- [On Android](/docs/platforms): The activity, the system's settings and what changes by version.
- [Guides](/docs/guides): Answers to problems every app meets.
:::
