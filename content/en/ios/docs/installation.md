---
title: Installation
description: Add Pantrix UI iOS to an app as a Swift package, wrap the app in its theme and draw the first component. The package comes straight from GitHub and asks for no account and no token.
section: Getting started
---

## What it needs {#requirements}

:::facts
- iOS: 18 or newer
- Xcode: 27.3 or newer
- Swift: 6
- Other packages: none
- Pantrix UI iOS: 1.0.0
:::

:::steps
## Add the package {#package toc="The package"}

In Xcode: **File → Add Package Dependencies…**, with the address `https://github.com/develappsancho/pantrix-ui-ios`. Add `PantrixFoundation` and `PantrixComponents` to the app's target, and `PantrixTesting` to its test target alone.

An app whose screens are in packages of their own names it in each `Package.swift`:

```swift Package.swift
// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Orders",
    defaultLocalization: "en",
    platforms: [.iOS(.v18)],
    products: [.library(name: "Orders", targets: ["Orders"])],
    dependencies: [
        .package(url: "https://github.com/develappsancho/pantrix-ui-ios", from: "1.0.0")
    ],
    targets: [
        .target(
            name: "Orders",
            dependencies: [
                .product(name: "PantrixFoundation", package: "pantrix-ui-ios"),
                .product(name: "PantrixComponents", package: "pantrix-ui-ios")
            ]
        ),
        .testTarget(
            name: "OrdersTests",
            dependencies: ["Orders", .product(name: "PantrixTesting", package: "pantrix-ui-ios")]
        )
    ]
)
```

:::table Which target takes which product
- `PantrixFoundation`: Every target that draws a screen: the theme, the tokens, the window, the services
- `PantrixComponents`: Every target that draws a screen. It does not hand `PantrixFoundation` on: a file that names `PantrixTheme` imports both
- `PantrixCharts`: A target that draws charts, and no other
- `PantrixTesting`: Test targets alone
:::

## Wrap the app in the theme {#theme toc="The theme"}

The theme stands round the content of the `WindowGroup`, once: each window of the app then has a theme of its own, which reads that window. It takes light and dark, Reduce Motion, the type size and the language from the system, and every component under it follows them.

```swift ShopApp.swift
import PantrixComponents
import PantrixFoundation
import SwiftUI

@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { StartScreen() }
        }
    }
}

struct StartScreen: View {
    @State private var isSaved = false

    var body: some View {
        PantrixScaffold {
            PantrixButton(isSaved ? String(localized: "Saved") : String(localized: "Save"), tagKey: "save") {
                isSaved = true
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}
```

:::callout
**A theme draws no ground.** `PantrixScaffold` paints the theme's background to the edges of the window, behind the clock and the home indicator, and keeps what it holds clear of them.
:::

## Give it your brand {#preset toc="Your brand" optional}

A `PantrixDesignPreset` holds a brand's colours for light and dark, its type, its shapes and its changes to the components. Only its name and its colours are asked for. The [theme builder](/theme) writes one for you.

```swift Harbor.swift
import PantrixFoundation
import SwiftUI

struct Harbor: PantrixDesignPreset {
    let name = "Harbor"

    func colors(dark: Bool) -> PantrixColors {
        let teal = PantrixPalette.teal
        var colors = dark ? PantrixColors.dark : .light
        colors.primary =
            dark
            ? PantrixColor(
                color: teal.shade400,
                onColor: teal.shade950,
                container: teal.shade900,
                onContainer: teal.shade100
            )
            : PantrixColor(
                color: teal.shade700,
                onColor: .white,
                container: teal.shade100,
                onContainer: teal.shade900
            )
        return colors
    }
}
```

```swift ShopApp.swift
PantrixTheme(preset: Harbor()) { StartScreen() }
```
:::

## See it first {#demo}

[The demo](/ios) has a page for each component and foundation, in English and Turkish. Open `Demo/PantrixDemo.xcodeproj` of [the repository](https://github.com/develappsancho/pantrix-ui-ios/tree/1.0.0/Demo) in Xcode and run it on a simulator.

## Where next {#next}

:::cards
- [Your first form](/docs/forms): Text fields, their rules and PantrixFormState.
- [Theming](/docs/theming): Colour roles, type, shapes and motion.
- [On iOS](/docs/platforms): What the theme takes from the system, and the windows an app is drawn in.
- [Testing](/docs/testing): Tags, PantrixTestTheme and Maestro.
:::
