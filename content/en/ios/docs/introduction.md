---
title: Introduction
description: Pantrix UI iOS is a design system and an adaptive UI library for an app written in Swift and SwiftUI: the iPhone, the iPad and the folding iPhone, from iOS 18, on Apple's frameworks alone.
section: Getting started
---

## What it is {#what}

:::facts
- Components: {{components}}, in {{groups}} groups
- Runs on: iOS 18 and newer, iPhone and iPad
- Built on: SwiftUI, in Swift 6
- Dependency: Apple's frameworks alone
- Languages: English, Turkish, Arabic
- Licence: Apache 2.0
:::

The theme follows iOS's own conventions: a touch target of 44 points, Dynamic Type, Reduce Motion, Increase Contrast, and the language and the direction the app is read in. Nothing in the screen's code says so.

```swift ShopApp.swift
import PantrixComponents
import PantrixFoundation
import SwiftUI

@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme {
                PantrixButton(String(localized: "Save"), tagKey: "save") { /* … */ }
            }
        }
    }
}
```

## What it holds {#modules}

:::table The package's products
- `PantrixComponents`: Buttons, text fields and forms, containers and scaffolds, navigation, what opens over a screen, dates and data
- `PantrixCharts`: The charts, for a target that draws them and no other
- `PantrixFoundation`: The theme and its presets, the tokens, the window and its folds, languages, and the system's services: the clipboard, files, sharing, shortcuts, haptics
- `PantrixTesting`: For an app's tests: a theme that is the same on every run, stand-ins for the system's services, the automation tags
:::

Two commands come in the same repository, and nothing of them reaches an app: `pantrix-lint` finds mistakes the compiler lets pass, and `pantrix-documents` writes the library for a coding assistant.

## What it keeps to {#principles}

:::rows
- **Apple's frameworks alone**: The package depends on no other. SwiftUI's layout, `NavigationStack` and `ScrollView` stay as they are, and the components stand among them.
- **Windows, not devices**: A layout reads the window it is drawn in, its size class, its posture and its folds. Half of an iPad in Split View is a window of its own.
- **A tag on every control**: Each control is tagged `Component_key` from its `tagKey`, the same in every language: a test, a UI test and a Maestro flow find it by that.
- **Read aloud**: Each component says to VoiceOver what it is, what it holds and what it does.
- **Leading and trailing**: Every component turns round in a language read from right to left.
:::

:::callout
**The names are Pantrix UI's.** The components, their parameters, the tokens and the tags are those of the library for Compose Multiplatform, written as SwiftUI's own views are. What a call in Kotlin becomes: [the two side by side](/docs/compatibility#moving).
:::

## Where next {#next}

:::cards
- [Installation](/docs/installation): The package, its products and the theme.
- [Theming](/docs/theming): Colour roles, type, shapes and a brand's preset.
- [On iOS](/docs/platforms): What the theme takes from the system, and the windows an app is drawn in.
- [Guides](/docs/guides): How one part of an app is done, from the problem to the test.
:::
