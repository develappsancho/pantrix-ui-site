---
title: Compatibility
description: What Pantrix UI iOS promises an app from one version to the next, what it does not, which release of Compose Multiplatform's library it follows, and what a call in Kotlin becomes in Swift.
section: Project
---

## What 1.x promises {#promise}

From 1.0.0 on the versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html). Raise the version and build: the code stays as it is.

:::rows
- **The source**: An app that compiles with one version of 1.x compiles with every later one. A name, a parameter, a type or a default a call relies on goes only in 2.0.0.
- **A warning first**: What is to go is deprecated before it goes, with what takes its place.
- **Tags**: The automation tags keep their form, since an app's tests find the components by them.
:::

## What an app sees to {#limits}

:::rows
- **A new case**: An `enum` of the library may get another case in a minor version. A `switch` over one has a `default`.
- **Names of your own**: A name the app gives an extension of its own does not start with `Pantrix` or `pantrix`: the library may take it one day.
- **Looks and words**: A minor version may refine how a component looks or what it says, and [the changelog](/changelog) says so. A test that compares pictures sees it.
- **What it is built with**: The package is built from source with the app, so there is no compiled form to promise. The Xcode and the iOS today's version asks for are in [Installation](/docs/installation#requirements).
:::

## Which release follows which {#follows}

The library has numbers of its own. Each release follows the API of a release of the library for Compose Multiplatform:

:::table The two libraries
| Pantrix UI iOS | Pantrix UI, for Compose Multiplatform |
| :--- | :--- |
| 1.1.0 | 1.1.0 |
| 1.0.2 | 1.0.0 |
| 1.0.1 | 1.0.0 |
| 1.0.0 | 1.0.0 |
:::

## From Kotlin to Swift {#moving}

A screen is written again, not moved. The components, their names, the tokens and the automation tags are the same, so what you know of one library holds in the other, and one Maestro flow tests both apps. What is around them is SwiftUI's:

:::table What a call becomes
| Compose Multiplatform | SwiftUI |
| :--- | :--- |
| `import com.pantrixui.…`, a line for each name | `import PantrixComponents` and `import PantrixFoundation` |
| `PantrixTheme.colors.surface` | `theme.colors.surface`, with `@Environment(\.pantrixTheme) private var theme` |
| `onClick = { … }` | The closure after the call, `{ … }` |
| `checked = isOn, onCheckedChange = { isOn = it }` | `checked: $isOn`: a value and its callback are one binding |
| `visible = isOpen, onDismissRequest = { … }` | `visible: $isOpen` |
| `enabled = false` | `.disabled(true)` |
| `modifier = Modifier.padding(…)` | `.padding(…)` after the call |
| `contentDescription = …` | `accessibilityLabel: …` |
| `stringResource(Res.string.save)` | `String(localized: "Save")` |
| `keyboardOptions`, `contentType` | `.keyboardType(…)`, `.submitLabel(…)`, `.textContentType(…)` |
| `rememberFormState()`, `Rules.notBlank(…)` | `@State private var form = PantrixFormState()`, `.notBlank(…)` |
| `ButtonStyle`, `TestScope`, `TestClock` | `PantrixButtonStyle`, `PantrixTestScope`, `PantrixTestClock`: every type has the prefix |
| `PantrixWindowTitle`, `PantrixTypefaceGate` | None: a desktop's window and a browser's page have them |
:::

## Where next {#next}

:::cards
- [Changelog](/changelog): Every change, version by version, the breaking ones marked.
- [Installation](/docs/installation): The package's lines, and what it asks for.
- [On iOS](/docs/platforms): What the library takes from the system, and what changes by version.
:::
