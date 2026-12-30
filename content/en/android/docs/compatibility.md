---
title: Compatibility
description: What Pantrix UI Android promises an app from one version to the next, what it does not, which release of Compose Multiplatform's library it follows, and what changes in a screen that moves between the two.
section: Project
---

## What 1.x promises {#promise}

From 1.0.0 on the versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html). Raise the version and build: the code stays as it is.

:::rows
- **The source**: An app that compiles with one version of 1.x compiles with every later one. A name, a parameter, a type or a default a call relies on goes only in 2.0.0.
- **A warning first**: What is to go is deprecated before it goes, with what takes its place.
- **Tags**: The automation tags keep their form, since an app's tests find the components by them.
:::

## What it does not {#limits}

:::rows
- **The compiled form**: Code compiled against one version is not promised to run on another. An app compiles again when it raises the version, which Gradle does by itself; a library built on Pantrix publishes a version of its own for each version of Pantrix it is to run on.
- **Looks and words**: A minor version may refine how a component looks or what it says, and [the changelog](/changelog) says so. A screenshot test sees it.
- **A new value of an enum**: A minor version may add one, as 1.1.0 did `HapticType.KeyPress`. A `when` over the enum with no `else` has it to name, and the compiler says where. An app that names every value itself is the only one to change.
- **What it is built with**: The promise is about Pantrix's own API. The Kotlin, the Compose and the Android platform today's version asks for are in [Installation](/docs/installation#requirements).
:::

## Which release follows which {#follows}

The library has numbers of its own. Each release follows the API of a release of the library for Compose Multiplatform:

:::table The two libraries
| Pantrix UI Android | Pantrix UI, for Compose Multiplatform |
| :--- | :--- |
| 1.1.0 | 1.1.0 |
| 1.0.0 | 1.0.0 |
:::

## Moving a screen between the two {#moving}

The components, their names, the tokens and the automation tags are the same, so a screen's tests find what they found. What is around them changes:

:::table What a call becomes
| Compose Multiplatform | Jetpack Compose |
| :--- | :--- |
| `com.pantrixui.…` | `com.pantrixui.android.…` |
| `stringResource(Res.string.save)`, of Compose's resources | `stringResource(R.string.save)`, of `androidx.compose.ui.res` |
| `PantrixFont(Res.font.brand_bold)` | `PantrixFont(R.font.brand_bold)` |
| `ButtonStyle.override(all = …, ios = …)` | `ButtonStyle.override(…)`: one style, there is one platform |
| `PantrixPlatform.forType(PlatformType.Android)` | `PantrixPlatform.of()` |
| `PantrixTheme.platform.isTouch` | None: the touch target is a finger's, with a mouse too |
| `PantrixShortcut(Key.K, command = true)` | `PantrixShortcut(Key.K, ctrl = true)` |
| `PantrixWindowTitle`, `PantrixTypefaceGate` | None: a desktop's window and a browser's page have them |
| `onEachPlatform { … }` in a test | One `setContent`, and `assertTouchTargetOf()` |
:::

:::callout
**Three components differ in their parameters:** Link, Text Area and Filled Text Area. Their pages show each library's own.
:::

## Where next {#next}

:::cards
- [Changelog](/changelog): Every change, version by version, the breaking ones marked.
- [Installation](/docs/installation): The version's lines, and what it asks for.
- [The Material 3 bridge](/docs/guides/material3): For an app that comes from Material a screen at a time.
:::
