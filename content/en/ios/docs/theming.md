---
title: Theming
description: How a screen reads the theme's colours, type, gaps and corners, how a brand gives its own look in one preset, and how a part of a screen looks different. Nothing in a screen names a colour or a size.
section: Getting started
---

## What the theme holds {#values}

A view reads the nearest theme from the environment: `@Environment(\.pantrixTheme) private var theme`.

:::table What a view reads
- `theme.colors`: The colour roles: `primary.color`, `surface`, `textSecondary`, `divider`
- `theme.typography`: The type scale: `title`, `body`, `caption`
- `theme.spacing`: The gaps: `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32 points, scaled by the density
- `theme.shapes`: The corners: `xs` 2, `sm` 4, `md` 8, `lg` 12, `xl` 16 points, and `none` and `full`. Each is a SwiftUI `Shape`
- `theme.iconSizes`: The icons: `xs` 12, `sm` 14, `md` 16, `lg` 20, `xl` 24 points, which the density leaves as they are
- `theme.motion`: The durations, `fast` 0.1, `normal` 0.2 and `slow` 0.35 seconds; `duration(_:)` is nought under Reduce Motion
- `theme.style(PantrixButtonStyle.self)`: A component's style as it holds at that place
:::

```swift SummaryCard.swift
struct SummaryCard: View {
    @Environment(\.pantrixTheme) private var theme
    let title: String
    let detail: String

    var body: some View {
        PantrixSurface(shape: theme.shapes.lg, border: theme.colors.border) {
            VStack(alignment: .leading, spacing: theme.spacing.xs) {
                PantrixText(title, style: theme.typography.title)
                PantrixText(detail, color: theme.colors.textSecondary)
            }
            .padding(theme.spacing.lg)
        }
    }
}
```

## Colours by their job {#colors}

A component asks for a colour by its job, never by its name: the light and the dark theme change the colour, not the code.

:::rows
- **Roles**: `primary` is the brand's: the main action, what is chosen. `success`, `info`, `warning` and `danger` say a status, `neutral` draws no eye. Each has `color`, `container`, and `onColor` and `onContainer` for what is written on them.
- **Grounds and text**: `background` is the app's backdrop, `surface` a card's or a sheet's ground. Text is `textPrimary`, `textSecondary`, `textDisabled` and `textInverse`.
- **Lines**: `border` is a box's soft edge, `borderStrong` the edge of a control that is only its edge, `divider` the line between items.
- **Content colour**: A `PantrixSurface` tells what is written on it which colour to take: a text or an icon given no colour takes it.
:::

:::callout
**The components read the theme, and not SwiftUI's own colours.** `.tint`, `.font` and `\.colorScheme` written round them change nothing: a part changes by a theme or a style.
:::

## Type {#type}

Nine styles: `display`, `headline` and `title` for headings; `callout`, `body`, `label`, `footnote` and `caption` for text; `code` for monospace. Text given no style is `label`, and `body` in a card, a dialog or a popover. A style is a look, not a role: a heading is one to VoiceOver with `role: .heading(level: 2)`. Every style grows with Dynamic Type, its line too: [Typography](/docs/guides/typography).

:::steps
## Name the brand's typeface {#typeface toc="The typeface"}

Its files stand in the app's target. `Info.plist` needs no `UIAppFonts`: a file is registered where a text is first drawn in it.

```swift BrandType.swift
extension PantrixTypeface {
    nonisolated static let brand = PantrixTypeface(fonts: [
        PantrixFont(resource: file("Brand-Medium"), weight: .medium),
        PantrixFont(resource: file("Brand-Bold"), weight: .bold)
    ])

    nonisolated private static func file(_ name: String) -> URL {
        guard let file = Bundle.main.url(forResource: name, withExtension: "ttf") else {
            preconditionFailure("\(name).ttf is not in the app")
        }
        return file
    }
}
```

## Give it to the theme {#scale toc="The scale"}

```swift ShopApp.swift
PantrixTheme(typography: PantrixTypography(typeface: .brand)) { StartScreen() }
```

`PantrixTypography(typeface: .brand, codeTypeface: .brandMono)` sets code in a face of its own. `PantrixTypography(family: .system)` keeps the scale in San Francisco.
:::

:::callout
**A variable font is one file,** given once for each weight it is drawn in. A letter the typeface does not have is drawn in the system's own font.
:::

## A brand's look in one preset {#preset}

A `PantrixDesignPreset` holds a brand's colours for light and dark, its type, its shapes and its components' overrides. Its colours are written once, here: a `Color(red:green:blue:)` belongs in a preset, never in a screen. The [theme builder](/theme) writes one for you.

```swift Harbor.swift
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
        // The ring round the keyboard's focus is a colour of its own.
        colors.focusRing = dark ? teal.shade400 : teal.shade600
        return colors
    }

    func shapes() -> PantrixShapes { PantrixShapes(md: .rounded(4), lg: .rounded(6)) }

    func componentOverrides() -> PantrixComponentTokenOverrides {
        PantrixComponentTokenOverrides(shapes: ["button.shape": .full])
    }
}
```

```swift ShopApp.swift
PantrixTheme(preset: Harbor()) { StartScreen() }
```

## Light and dark {#dark}

The theme follows the device unless it is told. An app with a switch of its own keeps the person's choice and gives it as `darkTheme`; the status bar and the keyboard follow it: [The system's bars](/docs/guides/system-bars).

```swift AppTheme.swift
struct AppTheme<Content: View>: View {
    @AppStorage("appearance") private var appearance = Appearance.system
    @ViewBuilder let content: Content

    var body: some View {
        PantrixTheme(preset: Harbor(), darkTheme: appearance.isDark) { content }
    }
}

enum Appearance: String, CaseIterable {
    case system, light, dark

    /// Nil leaves it to the device.
    var isDark: Bool? {
        switch self {
        case .system: nil
        case .light: false
        case .dark: true
        }
    }
}
```

## A part that looks different {#nested}

A `PantrixTheme` inside another changes only what it is given and takes the rest from the outer one.

:::rows
- **A dark part**: `PantrixTheme(darkTheme: true) { … }` in a light screen. Its ground is the surface or the card inside it: a theme draws none.
- **A compact table**: `PantrixTheme(density: .compact) { … }`. The touch target stays 44 points.
- **Another language**: `PantrixTheme(locale: .arabic) { … }` speaks Arabic and reads from right to left.
- **Another brand**: `PantrixTheme(preset: Partner()) { … }`, as dark as the theme around it.
:::

## Component styles {#styles}

A component's measures and form are its style, with a preset of the library's. On top of it come the brand's overrides, the theme's styles, a section's and, last, the component's own `style`. A style names only what it changes.

```swift StyledApp.swift
struct StyledApp: View {
    private static let styles = PantrixStyles(
        PantrixButtonStyle(shape: .small, medium: PantrixButtonSizeStyle(labelWeight: .bold)),
        PantrixIconStyle(size: .extraLarge)
    )

    var body: some View {
        PantrixTheme(styles: Self.styles) {
            StartScreen()
        }
    }
}
```

A section of a screen takes its own with a modifier, `.pantrixStyles(PantrixCardStyle(elevation: 0))`, on top of the outer ones.

## Where next {#next}

:::cards
- [On iOS](/docs/platforms): What the theme takes from the system, and the windows an app is drawn in.
- [Forms](/docs/forms): Fields, rules and a form's submission.
- [Typography](/docs/guides/typography): The scale, an app's own typeface and Dynamic Type.
- [The system's bars](/docs/guides/system-bars): The clock and the keyboard in the app's own light or dark.
:::
