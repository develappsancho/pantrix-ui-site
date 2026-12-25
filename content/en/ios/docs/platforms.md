---
title: On iOS
description: Where the theme stands in an app, what it takes from the system by itself, what changes from one version of iOS to another, and the windows an app is drawn in: an iPhone's, an iPad's, the folding iPhone's.
section: Getting started
---

## One theme round the window {#entry}

The theme goes round what a `WindowGroup` shows. Nothing else is set up, and `Info.plist` needs no key for the library: the theme tells the content its window, its language and the system's settings.

```swift ShopApp.swift
@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { AppFrame() }
        }
    }
}
```

:::rows
- **To the edges**: The fills of `PantrixScaffold` and of the bars run behind the status bar and the home indicator, and what they hold stays clear of them. No screen writes a safe area.
- **The status bar**: Its text follows the outermost theme: dark on a light app, light on a dark one. An app that sets it itself gives `followSystemBars: false`.
- **SwiftUI's own sheets**: A `.sheet` and a `fullScreenCover` take the theme along. A `UIHostingController` that UIKit code makes starts anew, and is given the app's theme too.
:::

## What the theme takes from the system {#conventions}

:::table By itself
| What | What the components do with it |
| --- | --- |
| Touch target | 44 points, on an iPad too: a compact density does not shrink it |
| Dark mode | Light or dark as the device is, unless the app says |
| Reduce Motion | Nothing of the library's moves: `theme.motion.duration(_:)` is nought |
| Increase Contrast | The ring round the keyboard's focus is 3 points thick in place of 2 |
| Differentiate Without Color | A chart draws its series with patterns too |
| Dynamic Type | Every style of the type scale grows, its line too |
| Language | The one iOS runs the app in, chosen for it in Settings too; right to left with it |
:::

An app reads the same settings from SwiftUI's environment where it draws something of its own: `accessibilityReduceMotion`, `colorSchemeContrast`, `dynamicTypeSize`.

:::callout
**A theme speaks a language the app has.** An app whose project lists English alone runs in English on a Turkish iPhone, and so do the components in it: [Languages and words](/docs/guides/language).
:::

## By version {#versions}

The library runs from iOS 18 on, and a screen checks no version for it. Where iOS itself behaves otherwise, the components follow it:

:::table What changes
| iOS | What is different there |
| --- | --- |
| 18 | In a screen read from right to left, an email address or a number stands on the left of its field, as in the system's own fields |
| 26 and newer | What is typed starts at the side the screen is read from. An iPad window that does not fill the screen has its buttons in a corner, and the bars keep clear of them |
| 27.1 and newer | The fold of a folding iPhone and the column its outer screen keeps for bars are read, and the scaffolds use both |
:::

## Every window an app is drawn in {#windows}

An app is not always the whole screen: half of an iPad in Split View, a window dragged narrower, the inner screen of a folding iPhone. `@Environment(\.pantrixWindow)` is the window a view has, and says its size class and its posture.

:::rows
- **An iPad**: `PantrixListDetailScaffold` shows two panes from 840 points on, and one below it, with a swipe back from the edge between them.
- **A folding iPhone**: Held like a book or set on a table, the scaffolds meet at the fold by themselves, and what opens over the screen keeps to one half of it.
- **A keyboard**: A shortcut is heard wherever the focus is, and an app keeps all of its own in one list: [Keyboard shortcuts](/docs/guides/keyboard-shortcuts).
- **A pointer**: iOS gives an app no pointer shapes of its own. A handle that resizes a pane answers a trackpad with SwiftUI's hover effect.
:::

:::callout
**A layout reads the window, not the device.** An iPad in Split View gives a phone's window, and an iPhone on its side is short: [Fitting the window](/docs/guides/adaptive).
:::

## On a test's device {#automation}

The tags are the accessibility identifiers that XCUITest and Maestro find, on a simulator and on a device. `PantrixTheme(testTagPolicy: .off)` leaves them out of a release build.

## Where next {#next}

:::cards
- [Forms](/docs/forms): Fields, rules and a form's submission.
- [Testing](/docs/testing): The same screen on every run.
- [Fitting the window](/docs/guides/adaptive): Size classes, panes and folds.
- [The system's bars](/docs/guides/system-bars): The clock and the home indicator over the app.
:::
