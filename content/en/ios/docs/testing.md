---
title: Testing
description: How an app's tests find Pantrix's components by their tags, draw a screen the same on every run, keep the system's services out of it, and reach the app from outside with the same tags.
section: Getting started
---

## Tags, not texts {#tags}

Every component carries a tag built from its name and the `tagKey` it is given, the same in every language: its accessibility identifier. A test or a Maestro flow finds it by that, and does not break when a word is translated.

:::table How a tag is made
| Written | Its tag |
| --- | --- |
| `PantrixButton("Pay", tagKey: "pay") { … }` | `Button_pay` |
| `PantrixTestScope("Checkout") { … }` | `Checkout.Button_pay`, and sections nest: `Checkout.Payment.Button_pay` |
| `form.field("email", …)` | `TextField_email`: a bound component is tagged by the field's `id` |
| `PantrixSelect(…, tagKey: "country")` | `Select_country.SelectOption_tr`: a control's parts are named inside its tag |
:::

## A test {#test}

The helpers are the product `PantrixTesting`, for test targets alone. SwiftUI builds the tree a test reads only for a screen reader or an automation tool, so a test needs a window that turns it on: [`HostedView.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/1.0.0/Tests/Support/HostedView.swift), one file of the library's own tests, which the app copies into its unit test target.

```swift CheckoutScreenTests.swift
import PantrixFoundation
import PantrixTesting
import Testing

@MainActor
struct CheckoutScreenTests {
    @Test func `paying reports the press and the screen has no findings`() async throws {
        let findings = PantrixFindings()
        let analytics = PantrixRecordingAnalytics()
        let screen = try await HostedView {
            PantrixTestTheme(findings: findings, analytics: analytics) { CheckoutScreen() }
        }
        #expect(await findings.settled().isEmpty)

        try await screen.activate("Button_pay")
        #expect(analytics.events(of: "Button").map(\.testTag) == ["Button_pay"])
    }
}
```

:::rows
- **The target**: The unit test target's **Host Application** is the app, and its **Default Actor Isolation** `MainActor`, as a new Xcode project has it. The test runs in the app, on a simulator.
- **A press**: `activate(_:)` presses by the tag, as VoiceOver does. Whether a finger reaches the button, a UI test says.
- **Waiting**: `settle(until:)` waits for what a `Task` does after a press, two seconds at the most.
:::

## The same screen on every run {#theme}

`PantrixTestTheme` fixes what a screen would take from the device: light or dark, the language, the density, the type size, motion. It takes the stand-ins for the system's services as parameters.

:::table The stand-ins
| Given | What it does |
| --- | --- |
| `PantrixRecordingAnalytics()` | The components' events, in order |
| `PantrixRecordingHaptics()` | The haptics played |
| `PantrixTestClipboard()` | What the screen copied, and what it reads |
| `PantrixTestFilePicker(files:)` | Answers every pick with the files given |
| `PantrixTestFileSaver()`, `PantrixTestShareSheet()` | What was saved and what was shared, with no window of the system's |
| `PantrixTestClock(now:utcOffset:)` | The screen's clock, which moves only when the test moves it |
| `PantrixFindings()` | What the diagnostics found |
:::

:::callout
**A date is read at two offsets.** A test of a screen that shows a date gives it a `PantrixTestClock` and reads it at two offsets from UTC: one alone may be the computer's own.
:::

## Another window in a test {#platforms}

`HostedView` shows the screen in a window of the size it is given, so that an iPad's two panes and an iPhone's one are two tests on one simulator.

```swift InboxTests.swift
@Test func `an iPad shows the list beside the message`() async throws {
    let screen = try await HostedView(size: CGSize(width: 1376, height: 1032)) {
        PantrixTestTheme { InboxScreen() }
    }
    _ = try screen.element(tagged: "ListItem_order_2048")
    _ = try screen.element(tagged: "Button_reply")
}
```

## From outside {#device}

XCUITest finds the same tags as identifiers, `app.buttons["Button_pay"]`, and a Maestro flow as `id`. An `id` is a regular expression there: the point after a section is written `\\.`.

```yaml checkout.yaml
appId: ${APP_ID}
---
- launchApp
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "invoice"
- tapOn:
    id: "Checkout\\.Button_pay"
```

## Where next {#next}

:::cards
- [Testing a screen](/docs/guides/testing): Every helper, and why a test changes from one run to the next.
- [Previews](/docs/guides/previews): The same states in Xcode's canvas and in a test.
- [Runtime diagnostics](/docs/guides/diagnostics): Flaws seen only on a running screen.
- [Lint rules for your app](/docs/guides/lint): The mistakes a machine can find.
:::
