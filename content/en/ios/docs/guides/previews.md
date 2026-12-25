---
title: Previews
description: This guide is about previewing an app's screens in Xcode with #Preview: the app's theme round them, light and dark, on a day that stays, in each of their states, in another language, in a large type size and in windows of several sizes. It ends with the same states in a test.
---

## 1. The problem {#problem}

A preview shows a screen as the machine it is drawn on happens to be:

- A screen that shows today looks different every morning.
- A screen without the app's theme round it is drawn in the library's own colours, and nobody notices until it runs.
- The canvas has a phone's size. The two columns of an iPad and a phone that is held open like a book are never looked
  at.
- A press on "Attach" opens a window of iOS's in the canvas.
- The error and the empty state are the two a person rarely reaches by hand, and there is no preview of them.

:::sketch previews
:::

## 2. What the library gives {#what-the-library-gives}

`PantrixPreviewTheme` is a theme for previews. It is in `PantrixFoundation`, so a preview in the app's own target sees
it.

:::table
| Parameter | Unless given | What it sets |
| :--- | :--- | :--- |
| `dark` | `false` | The light or the dark theme, whatever the canvas is set to |
| `window` | The one the preview is drawn in | The window the screen is told it is in: its size and its folds |
| `clock` | The device's | The time the screen reads |
:::

Nothing of the library's moves in it, so that nothing is drawn halfway. The language, the type size and the services are
not among its parameters. SwiftUI's environment sets those: sections 6, 7 and 9.

## 3. A screen in the app's theme {#a-screen-in-the-app-s-theme}

The app's own theme goes inside it. A theme inside another keeps what the outer one sets, unless it sets it itself. In
this guide it is `AppTheme`, a view of the app's that does no more than
`PantrixTheme(preset: ShopPreset()) { content }`.

```swift
#Preview("Checkout") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
}

#Preview("Checkout, dark") {
    PantrixPreviewTheme(dark: true) { AppTheme { CheckoutScreen(state: .filled) } }
}
```

- **Let the theme be a view of its own**, for the app and for the previews. What the app sets is then what is previewed.
- **A preset turns dark by itself.** An app theme that names its `colors` outright stays light in a dark preview. It has
  to choose them by SwiftUI's `\.colorScheme`, which the theme round it sets, or be built on a preset.
- **A theme draws no ground.** A screen in a `PantrixScaffold` or a page scaffold has one. Give a part that is previewed
  alone the ground it stands on in the app, or its colours are judged on the wrong one.
- **Movement.** To look at a movement, give the inner theme `motion: PantrixMotion()`.

The library keeps its own previews beside each component, in a file of their own whose name ends in `Previews.swift`,
inside `#if DEBUG`.

## 4. A day that stays {#a-day-that-stays}

A screen that shows a date is given a clock that stands still:

```swift
extension PantrixClock {
    /// Noon on 24 October 2026, wherever the preview is drawn.
    static let preview = PantrixClock(now: { Date(timeIntervalSince1970: 1_792_843_200) }, utcOffset: { _ in 0 })
}

#Preview("Booking") {
    PantrixPreviewTheme(clock: .preview) { AppTheme { BookingScreen() } }
}
```

The date pickers' today, `PantrixToday` and `@Environment(\.pantrixClock)` read it. `PantrixDate.today()` and `Date()`
read the device's clock, and a screen that calls them changes every day: [the date and time guide](/docs/guides/date-time).

## 5. A screen's states {#a-screen-s-states}

A screen that takes its state as a value can be previewed in each of them. Without that a preview needs the network.

```swift
#Preview("Empty") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .empty) } }
}

#Preview("The payment failed") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .failed) } }
}
```

From iOS 26 on, one preview takes a list and is drawn once for each:

```swift
@available(iOS 26, *)
#Preview("Checkout", arguments: CheckoutState.allCases) { state in
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: state) } }
}
```

A part that takes a binding is given one with `@Previewable`:

```swift
#Preview("Amount") {
    @Previewable @State var amount = "1240"
    PantrixPreviewTheme { AppTheme { AmountField(amount: $amount) } }
}
```

Preview the long ones too: a name of forty letters, an amount of nine digits, a list with one row and with none.

## 6. Another language {#another-language}

`PantrixPreviewTheme` takes the language of the environment. Set it outside the theme:

```swift
#Preview("Turkish") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .environment(\.locale, Locale(identifier: "tr"))
}

#Preview("Arabic") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .environment(\.locale, Locale(identifier: "ar"))
}
```

- **The components' words and the direction follow it**, and so does a text of SwiftUI's own, `Text("Pay")`.
- **`String(localized:)` does not.** It is looked up in the language the preview runs in, whatever the environment says.
  To see such texts in another language, run the app in it.
- **An app theme with a `locale` of its own** keeps it.

To look at the layout from the right without reading Arabic, change the direction alone. It is given by the language,
and not by `\.layoutDirection`, which a theme sets itself:

```swift
#Preview("From the right") {
    PantrixPreviewTheme {
        PantrixTheme(locale: PantrixLocale("en", layoutDirection: .rightToLeft)) { CheckoutScreen(state: .filled) }
    }
}
```

More in [the language guide](/docs/guides/language).

## 7. A large type size {#a-large-type-size}

```swift
#Preview("Large type") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .dynamicTypeSize(.accessibility3)
}
```

The library's texts grow with it, and their controls with them. Look for a word that is cut off and for a row that
should have wrapped. The canvas shows every size at once with **Variants → Dynamic Type Variants**. Its variants of the
colour scheme change nothing here, because `PantrixPreviewTheme` says itself whether it is dark.

## 8. Windows {#windows}

A layout asks for the window and not for the device, so a preview gives it two things: the room, by a trait, and the
window the screen is told it is in.

```swift
#Preview("An iPad on its side", traits: .fixedLayout(width: 1180, height: 820)) {
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 1180, height: 820))) {
        AppTheme { OrdersScreen() }
    }
}

#Preview("A third of an iPad", traits: .fixedLayout(width: 375, height: 820)) {
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 375, height: 820))) {
        AppTheme { OrdersScreen() }
    }
}

#Preview("A phone on its side", traits: .landscapeLeft) {
    PantrixPreviewTheme { AppTheme { OrdersScreen() } }
}
```

The two sizes are the same. A window alone leaves a wide layout in a phone's room. With a room alone the theme still
reads the window the canvas draws in.

:::table
| Window | Size | Width class |
| :--- | :--- | :--- |
| A phone | 402 × 874 | `compact` |
| Half of an iPad | 678 × 1024 | `medium` |
| An iPad on its side | 1180 × 820 | `expanded` |
| A large iPad on its side | 1366 × 1024 | `large` |
:::

A size does not say how a screen is folded. A folding iPhone held open like a book has a fold down its middle:

```swift
#Preview("Held like a book", traits: .fixedLayout(width: 900, height: 660)) {
    let fold = PantrixWindowFold(
        bounds: CGRect(x: 450, y: 0, width: 0, height: 660),
        orientation: .vertical,
        isHalfOpened: true,
        isSeparating: true,
        isOccluding: false
    )
    let posture = PantrixWindowPosture(folds: [fold])
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 900, height: 660), posture: posture)) {
        AppTheme { OrdersScreen() }
    }
}
```

What a layout does with a window's class and with a fold is in [the adaptive guide](/docs/guides/adaptive).

## 9. Stand-ins for the services {#stand-ins-for-the-services}

A press in the canvas is a real one. The components reach the clipboard, the files and the share sheet through the
environment, and a preview puts something else there:

```swift
/// Gives a receipt, without a window.
struct PreviewFilePicker: PantrixFilePicker {
    func pick(_ request: PantrixFilePickRequest) async -> [PantrixFile] {
        [PantrixFile(name: "receipt.pdf", data: Data())]
    }
}

#Preview("Attaching a receipt") {
    PantrixPreviewTheme { AppTheme { ReceiptScreen() } }
        .environment(\.pantrixFilePicker, PreviewFilePicker())
}
```

- `\.pantrixClipboard`, `\.pantrixFileSaver` and `\.pantrixShareSheet` are set the same way, with a type that follows
  `PantrixClipboard`, `PantrixFileSaver` or `PantrixShareSheet`.
- Analytics are told nowhere, unless the app's own theme gives a place. A theme that does takes it as a parameter, and a
  preview gives `.noOp`.
- What the app loads itself is the app's to stand in for. A screen that takes its state as a value needs nothing.

## 10. One wrapper for all of them {#one-wrapper-for-all-of-them}

Once every preview has the same three lines round it, SwiftUI's `PreviewModifier` holds them:

```swift
struct InTheApp: PreviewModifier {
    var isDark = false

    func body(content: Content, context: Void) -> some View {
        PantrixPreviewTheme(dark: isDark) { AppTheme { content } }
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    @MainActor static var inTheApp: Self { .modifier(InTheApp()) }
    @MainActor static var inTheDarkApp: Self { .modifier(InTheApp(isDark: true)) }
}

#Preview("Filled", traits: .inTheApp) { CheckoutScreen(state: .filled) }

#Preview("Filled, dark", traits: .inTheDarkApp) { CheckoutScreen(state: .filled) }

#Preview("Filled, an iPad", traits: .inTheApp, .fixedLayout(width: 1180, height: 820)) {
    CheckoutScreen(state: .filled)
}
```

## 11. The same states in a test {#the-same-states-in-a-test}

What is previewed is worth testing: the list of the states is there already. `PantrixTestTheme` sets what
`PantrixPreviewTheme` does, and the language, the type size and the services with it.

```swift
import PantrixTesting
import Testing

@Test(arguments: CheckoutState.allCases, [false, true]) @MainActor
func `nothing is wrong with the checkout`(state: CheckoutState, dark: Bool) async throws {
    let findings = PantrixFindings()
    let clock = PantrixTestClock(now: Date(timeIntervalSince1970: 1_792_843_200))
    let screen = try await HostedView {
        PantrixTestTheme(dark: dark, findings: findings, clock: clock) {
            AppTheme { CheckoutScreen(state: state) }
        }
    }
    #expect(await findings.settled().isEmpty)
    withExtendedLifetime(screen) {}
}
```

`HostedView`, and pictures of the same states, are in [the testing guide](/docs/guides/testing).

## 12. Pitfalls {#pitfalls}

- **`PantrixTestTheme` in a preview.** It is in `PantrixTesting`, which is for test targets. An app that links it to use
  it in a preview ships it.
- **The environment inside the theme.** `\.locale` set on the screen itself, inside `PantrixPreviewTheme`, reaches the
  screen's own texts and not the components' words: the theme read it before. Set it outside.
- **`\.colorScheme` and `.preferredColorScheme(.dark)`** do not make a Pantrix screen dark inside this theme.
  `dark: true` does.
- **A preview is no test.** It shows a mistake to who looks at it. Nobody looks at all of them after every change.

## 13. What holds this {#verification}

- `ThemeTests`: that the preview's theme does not move and shows the darkness, the window and the clock it is given, and
  that a theme inside another keeps what it is not given.
- The library's own previews, beside the components in `Sources`, in `PantrixPreviewTheme`.
- The demo's page "Nested theme", its example "A preview's theme".
