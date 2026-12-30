---
title: Testing a screen
description: This guide is about testing screens that are written with Pantrix: how a test finds a button in every language, how a screen is the same on every run, what stands in for the clipboard, the files and the clock, and how the same tags serve a test inside the app, a UI test and a flow of Maestro.
---

## 1. The problem {#problem}

A test of a SwiftUI screen breaks for reasons that are not in the screen:

- It looks for a button by its text, and the text changes with the wording and with the language.
- The simulator is in dark mode, in Turkish or set to a large type size, and the screen is not the one of yesterday.
- A press on "Copy" writes on the device's clipboard, and the next test reads it. A press on "Choose a file" opens a
  window of iOS's, which waits for a person.
- A calendar marks today. The test passes in October and fails in November.
- A test that shows a view inside the app gets an empty accessibility tree, and finds nothing to press.

:::sketch testing
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| What | Module | What it is for |
| :--- | :--- | :--- |
| `tagKey` on each component, `PantrixTestScope`, `pantrixTestTagOf(_:tagKey:scope:)` | The components, `PantrixFoundation` | A name that is the same in every language, and the rule it is made by |
| `PantrixTestTheme` | `PantrixTesting` | A theme that is the same on every run |
| `PantrixTestClock` and the other stand-ins, `PantrixRecordingAnalytics`, `PantrixRecordingHaptics` | `PantrixTesting` | What a test sets, and what it reads |
| `settled()` on `PantrixFindings` | `PantrixTesting` | What the diagnostics found, once they had their time |
| `hasPantrixTag(_:tagKey:scope:)` | `PantrixTesting` | A predicate for a query of XCUITest |
:::

A test inside the app, with Swift Testing, shows what a screen does, says and reports, in many languages and sizes. It
does not show whether a finger reaches a button. A test from outside, with XCUITest or Maestro, does, and has the
keyboard and the system's own windows. It is slower, and cannot read what the components reported.

## 3. Setting up {#setting-up}

- Make a unit test target whose **Host Application** is the app. A test without an app has no scene, and so no window to
  show a screen in. The app starts for each run, and what it loads as it starts is loaded then too.
- Add the product `PantrixTesting` to the test targets, and to them alone. The app itself never links it.
- Write `@MainActor` on the test types, or make the main actor the target's default isolation. Views, the findings and
  all stand-ins but the clock belong to it.

## 4. Tags {#tags}

A component that is given a `tagKey` carries the tag `Component_key` as its accessibility identifier. The component's
name is written without `Pantrix`, and `PantrixTestScope` puts the section's name in front.

```swift
struct CheckoutForm: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var acceptsTerms = false
    let pay: () -> Void

    var body: some View {
        PantrixTestScope("Checkout") {
            VStack(alignment: .leading, spacing: theme.spacing.lg) {
                // Checkout.Checkbox_terms
                PantrixCheckbox(checked: $acceptsTerms, label: String(localized: "I accept the terms"), tagKey: "terms")
                // Checkout.Button_pay
                PantrixButton(String(localized: "Pay"), tagKey: "pay") { pay() }
            }
        }
    }
}
```

- **Without a key there is no tag.** `pantrix-lint` finds the controls that have none: [the lint guide](/docs/guides/lint). A
  field bound to a form has its form field's `id` for a key.
- **A key is written in small letters and digits.** Everything else becomes `_`, and it is cut after 32 letters. The
  keys `"Save draft"` and `"save_draft"` are one tag. Write keys in English: of `"Ödeme"` only `deme` is left.
- **Scopes join.** A scope inside another is `Checkout.Payment.Button_pay`. A scope's name is written as it is.
- **A page is a scope.** What a `PantrixPageScaffold` with `tagKey: "orders"` holds is tagged `orders.Button_save`. Two
  pages stand side by side while one gives way to the other, and scopes tell their buttons apart.

A part of a component has a tag of its own under the component's, after a point:

:::table
| Part | Tag |
| :--- | :--- |
| An option of a segment button; without a key, its place from nought | `SegmentButton_sort.Segment_newest`, `SegmentButton_sort.Segment_0` |
| A tab, an item of the navigation bar, an action of a page | `Tabs_orders.Tab_open`, `NavigationBar_main.Item_home`, `PageScaffold_orders.Action_export` |
| A row of a table, a cell of it | `DataTable_guests.Row_Ada`, `DataTable_guests.Cell_Ada/city` |
| A day of a calendar | `DatePicker_arrival.Day_2026_10_24` |
| A place on a chart, the plot itself | `Chart_visits.Point_2`, `Chart_visits.Plot` |
:::

A table's row is named by the data's own key, as it is written: `Row_Ada`, not `Row_ada`. Look for it by the whole
identifier. The other tags a test makes with the components' own function:

```swift
let pay = pantrixTestTagOf("Button", tagKey: "pay", scope: "Checkout")
let express = pantrixTestTagOf("Segment", tagKey: "express", scope: "Checkout.SegmentButton_shipping")
#expect(pay == "Checkout.Button_pay")
#expect(express == "Checkout.SegmentButton_shipping.Segment_express")
```

How a view of the app's own gets a tag is in [the accessibility tree guide](/docs/guides/accessibility-tree).

## 5. The test theme {#the-test-theme}

`PantrixTestTheme` goes round the screen, with the app's own theme inside it or without. A theme inside another keeps
what the outer one sets, unless it sets it itself.

:::table
| Parameter | Unless given | What it sets |
| :--- | :--- | :--- |
| `dark` | `false` | The light or the dark theme, whatever the simulator is set to |
| `locale` | `.english` | The components' own words, and the side a line starts at |
| `density` | `.comfortable` | How much air the interface has |
| `dynamicTypeSize` | `.large` | The person's type size |
| `window` | The one the screen is drawn in | The window the screen is told it is in: its size and its folds |
| `findings` | Findings go to the log | Gathers what the diagnostics find |
| `analytics`, `haptics` | Nobody hears them | Take the events and the haptics |
| `clipboard`, `filePicker`, `fileSaver`, `shareSheet` | Stand-ins of the theme's own | Section 7 |
| `clock` | The device's | The time the screen reads: section 8 |
:::

Nothing of the library's moves in it: a dialog is there at once. The language is the components'. The app's own texts,
`String(localized: "Pay")`, are in the language of the run. Find things by their tags, and it does not matter. A test
that reads the app's words sets the language in its test plan, or with
`xcodebuild test -testLanguage en -testRegion US`.

## 6. A test inside the app {#a-test-inside-the-app}

A screen is shown in a window and pressed through the accessibility tree, as VoiceOver presses it. SwiftUI builds that
tree only for a screen reader or an automation tool. The library's own tests turn on what such a tool turns on, a switch
Apple has not made public, in [`HostedView.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Tests/Support/HostedView.swift). Copy that file into your test
target, as the analytics sample's tests take it. It is not part of `PantrixTesting`, so that no app ships the switch. A
version of iOS may take it away: `HostedView` then throws as it starts, and what it tested is left to UI tests.

```swift
import PantrixTesting
import Testing

@MainActor
struct CheckoutTests {
    @Test func `paying is told, and nothing is wrong with the screen`() async throws {
        let analytics = PantrixRecordingAnalytics()
        let findings = PantrixFindings()
        let screen = try await HostedView {
            PantrixTestTheme(findings: findings, analytics: analytics) { CheckoutScreen() }
        }
        #expect(await findings.settled().isEmpty)
        try await screen.activate("Checkout.Button_pay")
        #expect(analytics.events(of: "Button").map(\.action) == ["click"])
        try await screen.settle { screen.elements.contains { $0.tag == "Text_receipt" } }
    }
}
```

:::table
| Member of `HostedView` | What it does |
| :--- | :--- |
| `elements`, `element(tagged:)` | What a screen reader would find, each with its `tag`, `label`, `value`, `traits` and `frame` |
| `activate(_:)` | Presses the element with a tag, and lets SwiftUI draw |
| `settle()` | Lets SwiftUI draw what changed: after each text that is typed, or the next press finds the old value |
| `settle(until:)` | Waits until something holds, two seconds at the most: for what a `Task` does after a press |
| `adjust(_:larger:)`, `act(_:on:)`, `escape()` | A step of a slider, one of an element's actions, the way out of an overlay |
| `fields`, `inputs` | The text fields, of one line and of any: `becomeFirstResponder()`, `insertText("ada@example.com")`, `settle()` |
| `resize(to:)` | Gives the window another size |
:::

- **The library's dialogs, menus and sheets** are in `elements` too. They stand on the window, over the screen.
- **An activation is no touch.** It reaches a button that something lies over. Whether a finger does is for a UI test.
- **Keep the screen.** The window goes with the last use of `screen`. Where a test ends with something else, write
  `withExtendedLifetime(screen) {}` as its last line.
- **A tag is not found.** `pantrixTags(in: screen.elements.map(\.tag))` lists the library's tags on the screen.

## 7. What stands in for the services {#what-stands-in-for-the-services}

Inside `PantrixTestTheme` no window of iOS's opens, and the device's clipboard is not touched. A test that wants to read
what happened gives a stand-in of its own:

:::table
| Stand-in | What it does | What a test reads |
| :--- | :--- | :--- |
| `PantrixTestClipboard` | Keeps what is copied and gives it back. `putText(_:)` is another app's copy | `texts`, `text` |
| `PantrixTestFilePicker` | Gives those of its `files` that the request takes, one where one is asked for | `requests` |
| `PantrixTestFileSaver`, `PantrixTestShareSheet` | Keep what they are given and answer with their `result` | `files`; `shared`, `sharedFiles` |
| `PantrixRecordingAnalytics`, `PantrixRecordingHaptics` | Keep each event, and each haptic without playing it | `events`, `played` |
:::

```swift
let picker = PantrixTestFilePicker(files: [PantrixFile(name: "receipt.pdf", data: Data())])
let saver = PantrixTestFileSaver(result: .failed)
let screen = try await HostedView {
    PantrixTestTheme(filePicker: picker, fileSaver: saver) { ReceiptScreen() }
}
try await screen.activate("Button_attach")
try await screen.settle { !picker.requests.isEmpty }
```

Test the answers that are rare on a device: a picker with no files is a person who closed the window. A screen that
calls `UIPasteboard.general` itself, and not the environment's clipboard, writes on the device's in a test too. More on
each: [the clipboard](/docs/guides/clipboard), [Picking, dropping and saving files](/docs/guides/files), [Sharing](/docs/guides/sharing), [Connecting events to analytics](/docs/guides/analytics).

## 8. A clock that stands still {#a-clock-that-stands-still}

A screen that shows a date is given a clock. This one stands at noon on 24 October 2026:

```swift
let clock = PantrixTestClock(now: Date(timeIntervalSince1970: 1_792_843_200))
let screen = try await HostedView { PantrixTestTheme(clock: clock) { BookingScreen() } }
#expect(try screen.element(tagged: "Text_today").label == "2026-10-24")

clock.advance(by: 24 * 60 * 60)
NotificationCenter.default.post(name: UIApplication.significantTimeChangeNotification, object: nil)
try await screen.settle { screen.elements.contains { $0.label == "2026-10-25" } }
```

- The date pickers' today, `PantrixToday` and `@Environment(\.pantrixClock)` read this clock. `PantrixDate.today()` and
  `Date()` read the device's: keep them out of a screen that is to be tested.
- Moving the clock draws nothing by itself. `PantrixToday` looks at it again when iOS says that the time changed, which
  is what the notification does here.
- The clock is on UTC unless it is given an offset, `utcOffset: { _ in 3 * 60 * 60 }`. Try one that is not your
  computer's own, or a mistake with time zones does not show. The rest is in [the date and time guide](/docs/guides/date-time).

## 9. The same screen in other conditions {#the-same-screen-in-other-conditions}

What breaks a layout is rarely the light, English, medium one. Swift Testing runs one test over all of them:

```swift
@Test(arguments: [DynamicTypeSize.large, .accessibility3], [PantrixLocale.english, .arabic]) @MainActor
func `the button is on the screen`(typeSize: DynamicTypeSize, locale: PantrixLocale) async throws {
    let screen = try await HostedView {
        PantrixTestTheme(dark: true, locale: locale, dynamicTypeSize: typeSize) { CheckoutScreen() }
    }
    let button = try screen.element(tagged: "Checkout.Button_pay")
    #expect(CGRect(x: 0, y: 0, width: 402, height: 874).contains(button.frame))
}
```

- **Dark.** `dark: true`. An app theme built on a preset turns with it. One that names its `colors` outright does not.
- **From the right.** `.arabic` changes the components' words and the direction. The direction alone is changed by
  `PantrixLocale("en", layoutDirection: .rightToLeft)`.
- **Another window.** `HostedView(size: CGSize(width: 1180, height: 820))` gives the screen the room, and the theme
  reads it. `resize(to:)` shows whether what was typed stays. Change the height with the width: a window that no scene
  resizes tells its theme only of that.
- **A fold.** `PantrixTestTheme(window:)` tells the screen a window without giving it the room, for what a size does not
  say. [The previews guide](/docs/guides/previews) builds one that is held open like a book.

## 10. Pictures {#pictures}

A test that compares pictures finds a colour, a shadow or a text that is cut. `ImageRenderer` draws a view for it:

```swift
@Test(arguments: [false, true]) @MainActor func `an order's card`(dark: Bool) throws {
    let phone = PantrixWindow(size: CGSize(width: 402, height: 874))
    let card = PantrixTestTheme(dark: dark, window: phone) { OrderCard() }.frame(width: 360)
    let picture = try #require(ImageRenderer(content: card).uiImage?.pngData())
    Attachment.record(picture, named: dark ? "OrderCardDark.png" : "OrderCard.png")
}
```

- **Tell it the window.** `ImageRenderer` has none, and a screen that knows no size lays itself out for a narrow one.
- **Text fields and scroll views need a window.** They are UIKit's, and `ImageRenderer` does not draw them.
- **Fix the day** where the view shows a date, and stay on one simulator and one version of iOS.
- **Compare with any tool.** `PantrixTesting` has none. The library's own is
  [`Picture.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Tests/Screenshots/Picture.swift), which lets a colour differ by two steps of 256.

## 11. UI tests with XCUITest {#ui-tests-with-xcuitest}

A UI test cannot hand the app an object. It says what it wants in the launch's arguments, which iOS puts among the user
defaults, and the app reads them: `.environment(\.pantrixClock, .ofTheLaunch)` round its theme.

```swift
extension PantrixClock {
    /// The device's clock, or in a debug build one that stands where a launch says: `-now 2026-10-24T12:00:00Z`.
    static var ofTheLaunch: PantrixClock {
        #if DEBUG
            let given = UserDefaults.standard.string(forKey: "now")
            if let moment = given.flatMap({ try? Date($0, strategy: .iso8601) }) {
                return PantrixClock(now: { moment }, utcOffset: { _ in 0 })
            }
        #endif
        return .system
    }
}
```

The test finds the same tags:

```swift
import PantrixTesting
import XCTest

@MainActor
final class CheckoutUITests: XCTestCase {
    func testPayingEndsAtTheReceipt() {
        let app = XCUIApplication()
        app.launchArguments = ["-now", "2026-10-24T12:00:00Z"]
        app.launch()
        let terms = hasPantrixTag("Checkbox", tagKey: "terms", scope: "Checkout")
        app.descendants(matching: .any).matching(terms).firstMatch.tap()
        app.buttons["Checkout.Button_pay"].tap()
        XCTAssertTrue(app.staticTexts["Text_receipt"].waitForExistence(timeout: 5), app.debugDescription)
    }
}
```

- **Any kind of element.** `descendants(matching: .any)` finds a component whatever XCUITest takes it for. Without a
  `tagKey` the predicate finds every component of the kind in the scope.
- **Waiting for animations.** Wait for what comes, with `waitForExistence(timeout:)`, `waitForNonExistence(timeout:)` or
  an `XCTNSPredicateExpectation` over a label, and never for a time. An app whose theme is given
  `PantrixMotion(reduceMotion: true)` for such a launch has nothing of the library's to wait for. What iOS moves itself
  still moves, and a snackbar stays as long as it always does.
- **Other conditions.** `XCUIDevice.shared.appearance = .dark` and `orientation = .landscapeLeft` before the launch. As
  arguments, `["-AppleLanguages", "(tr)", "-AppleLocale", "tr_TR"]` is the language and
  `["-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityL"]` the type size.

## 12. Flows for Maestro {#flows-for-maestro}

A flow finds a component by `id`, which on iOS is the accessibility identifier: the tag.

```yaml
appId: com.example.shop
---
- launchApp:
    arguments:
      now: "2026-10-24T12:00:00Z"
- scrollUntilVisible:
    element:
      id: "Checkout\\.Button_pay"
    centerElement: true
- waitForAnimationToEnd
- tapOn:
    id: "Checkout\\.Button_pay"
- extendedWaitUntil:
    visible:
      id: "Text_receipt"
    timeout: 5000
```

- **`id` is a regular expression.** Write the point of a scope as `\\.`.
- **What is on.** A segment, a chip and a tab have `selected: true`. A switch and a checkbox say it by their value:
  `text: "1|On"` beside the `id`, with the word of each language the app is tested in.
- **Before a tap.** The first tap on a page that still slides only stops it, and what lies behind a bar counts as
  visible. `waitForAnimationToEnd` and `centerElement` are for these two. The demo's flows share such steps:
  [`Demo/Maestro`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Demo/Maestro/config.yaml).

## 13. Pitfalls {#pitfalls}

- **The app's own theme wins.** `analytics`, `diagnostics` or `testTagPolicy: .off` given to a theme inside
  `PantrixTestTheme` stand before the test's. Let the app's theme take them as parameters.
- **What is set outside the test theme is lost.** It sets the clipboard, the files, the share sheet and the type size
  itself. Give them as parameters.
- **Two elements with one tag.** `element(tagged:)` and `firstMatch` take the first, and `findings.settled()` reports
  it.
- **A finding takes time.** `findings.all`, read right after the screen opened, lacks the slower ones. `settled()` waits
  a little over a second and a half, longer than the slowest check.

## 14. What holds this {#verification}

- `TestingTests`: the test theme, the stand-ins, the clock, the predicate and the list of tags. `HostedViewTests`:
  finding a view by its tag, reading and pressing it.
- `InteractionTests` and `ServiceTests`: the policy, the scopes, and how a key is written into a tag.
  `DiagnosticsTests`: the checks. `ScreenshotTests`: every component's picture, light and dark.
- `TouchTests`, `KeyTests`, `PointerTests` and `VoiceOverTests`, in `UITests`: the library pressed from outside.
- `SampleScreenTests`, in the analytics sample: a whole screen in `PantrixTestTheme`, pressed by its tags.
- The demo's page "Test tags", and its flow `Demo/Maestro/flows/platform/test-tags.yaml`.
