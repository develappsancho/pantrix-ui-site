---
title: Connecting events to analytics
description: This guide is about an app's usage data: what Pantrix's components report of a press or a change, how an app listens, and how it connects all of it to an analytics product in one place. It also says what must never be sent, and how each of these decisions is tested.
---

## 1. The problem {#problem}

SwiftUI tells nobody what a person did. An app that counts presses writes a call of its product's SDK into each button's
action, and there the same questions are answered again and again:

- **Under which name.** `Save button`, or `profile_saved`? The product's reports keep the name for years. It must not
  change with the button's text, or with the language the app is in.
- **With what.** A text somebody typed, a row whose key is a person's name. What was sent once cannot be taken back.
- **Whether at all.** Nothing may be collected before the person said yes, and nothing after they said no.
- **When.** A request at each press costs battery. What still waits when the app leaves the screen may be lost.

:::sketch analytics
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| Name | Module | What it is |
| :--- | :--- | :--- |
| `PantrixUIEvent` | `PantrixFoundation` | What a component says of a press or a change |
| `PantrixAnalytics` | `PantrixFoundation` | The protocol of whoever listens. It has one method, `track(_:)` |
| `PantrixTheme(analytics:)`, `theme.analytics` | `PantrixFoundation` | Where the events go, and the same place for the app's own |
| `tagKey` on each component, `PantrixTestScope` | The components, `PantrixFoundation` | What tells one button from another in every language |
| `PantrixRecordingAnalytics` | `PantrixTesting` | Keeps the events for a test to read |
:::

The library sends nothing anywhere, and its privacy manifest names no data that is collected. Without `analytics` the
events are dropped. Everything between an event and a product is the app's.
[`Samples/PantrixAnalytics`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/README.md) is a whole app of it: a checkout, its tracking
plan, the consent, the queue and their tests.

## 3. What an event says {#what-an-event-says}

A press on "Pay" in the section "Checkout" is this event:

:::table
| Field | What it is | Here |
| :--- | :--- | :--- |
| `component` | The component's name without `Pantrix` | `Button` |
| `action` | What happened | `click` |
| `testTag` | The component's automation tag, or `nil` without a `tagKey` | `Checkout.Button_pay` |
| `screen` | The `PantrixTestScope` it stands in, or `nil` outside one | `Checkout` |
| `props` | What more there is to say, as text | `["variant": "Solid"]` |
:::

- **It says who and what, and no text.** The word on the button is not in it, nor is what stands in a field. It has no
  time either: whoever listens stamps it.
- **It is told on the main actor.** `track(_:)` takes the event and returns. A button tells its press before it runs its
  action, so what takes long in `track(_:)` is felt under the finger.
- **The words are the same in every language.** The Compose Multiplatform library has the same names, tags and choices,
  so an app that has both needs one plan.

## 4. Listening {#listening}

A listener is a class that conforms to `PantrixAnalytics`. This one writes each event to the console while the app is
developed:

```swift
import OSLog

final class EventLog: PantrixAnalytics {
    private let log = Logger(subsystem: "com.example.shop", category: "Analytics")

    func track(_ event: PantrixUIEvent) {
        let props = event.props.sorted { $0.key < $1.key }.map { "\($0.key)=\($0.value)" }.joined(separator: ", ")
        log.debug("\(event.component) \(event.action) \(event.testTag ?? "-") \(event.screen ?? "-") \(props)")
    }
}
```

The app makes one, keeps it, and gives it to its theme:

```swift
@main
struct ShopApp: App {
    @State private var analytics = EventLog()

    var body: some Scene {
        WindowGroup {
            PantrixTheme(analytics: analytics) { ContentView() }
        }
    }
}
```

- **One object, kept.** A listener that is made in `body` is another one each time, and the theme then draws everything
  inside it again. The app keeps it, and not a window: two windows on an iPad report to one listener.
- **A theme inside another** reports to the outer one's listener unless it is given its own.
- **A part that is to stay silent** gets a theme of its own: `PantrixTheme(analytics: .noOp) { HealthQuestions() }`.

The app's own events go the same way, through the `theme` of the environment. That something was paid for is known to
the app, and not to the button:

```swift
PantrixButton(String(localized: "Pay"), tagKey: "pay") {
    Task {
        try await pay()
        theme.analytics.track(PantrixUIEvent(component: "Checkout", action: "paid", screen: "Checkout"))
    }
}
```

## 5. Which button, on which screen {#which-button-on-which-screen}

- **Give a `tagKey` to what is counted.** Without one `testTag` is `nil`, and two buttons of a screen send the same
  event. `pantrix-lint` finds the controls that have none: [the lint guide](/docs/guides/lint).
- **The key makes the tag.** `tagKey: "pay"` inside `PantrixTestScope("Checkout")` is `Checkout.Button_pay`.
- **A release build may hide its tags.** `PantrixTheme(testTagPolicy: .off)` keeps them out of the accessibility tree.
  The events carry them all the same.

A `PantrixTestScope` is a screen's name. A `PantrixPageScaffold`, a `PantrixLazyPageScaffold` and a
`PantrixShowcaseScaffold` with a `tagKey` name what they hold in the same way, and also say when they are shown:

:::table
| What happens on `PantrixPageScaffold(…, tagKey: "orders")` | `component` | `action` | `testTag` | `screen` |
| :--- | :--- | :--- | :--- | :--- |
| The page appears | `PageScaffold` | `show` | `PageScaffold_orders` | The scope around the page, or `nil` |
| Its button `"export"` is pressed | `Button` | `click` | `orders.Button_export` | `orders` |
:::

`show` is the screen view of a product. It comes each time the page appears, so also when a person comes back to it.

## 6. What each component reports {#what-each-component-reports}

The name in the first column is the event's `component` too, unless the second says another. A component that is not
here reports nothing itself. A button inside it reports as a button does.

:::table
| Component | `component` | `action` | `props` |
| :--- | :--- | :--- | :--- |
| `PantrixButton`, `PantrixIconButton`, `PantrixCard` | | `click` | `variant` |
| `PantrixLink`, `PantrixListItem`, `PantrixTag` | | `click` | The link: `external` |
| `PantrixChip`, `PantrixChoiceChip` | `Chip` | `click`, `toggle`, `remove`; the second `select` | `selected` |
| `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixSwitchButton` | The first two: `Checkbox` | `toggle` | `state`; the switch `checked` |
| `PantrixRadioButton`, `PantrixRadioGroup`, `PantrixSegmentButton` | | `select` | The group `index`, the segments `segment` |
| Text fields and text areas | | `focus`, `clear`, `submit`; a password also `toggle` | `revealed` |
| Fields for a date or a time | | As a text field, and `open`, `select` | |
| `PantrixDatePicker`, `PantrixTimePicker`, `PantrixElasticDatePicker` | | `select`; the first also `years`, the last `open`, `refresh`, `autoRefresh` | The first two: `part` |
| `PantrixFileDrop` | | `browse`, `drop`, `files` | `count`, `rejected`, `via` |
| `PantrixSelect`, `PantrixMultiSelect` | Their search field: `SelectSearch`, `MultiSelectSearch` | `open`, `select`; the second `toggle` | `option`, `selected` |
| `pantrixDialog`, `pantrixSheet`, `pantrixModal` | `Dialog`, `Sheet`, `Modal` | `open`, `dismiss`; a modal only `dismiss` | `via` |
| `PantrixMenu`, `PantrixPopover` | An item: `MenuItem` | `open`, `dismiss`; an item `click` | An item: `destructive` |
| A snackbar | `Snackbar` | `open`, `action`, `dismiss` | `action`, `duration`, `tone`, `via` |
| `pantrixCommandPalette` | `CommandPalette` | `open`, `run`, `dismiss` | `command`, `via` |
| `PantrixAlert` | | `dismiss` | `tone`, `variant` |
| `PantrixAccordion` | | `expand`, `collapse` | `section` |
| `PantrixTabs` | | `select` | `index`, `via` |
| `PantrixBreadcrumb` | | `select` | `page`, `folded` |
| `PantrixNavigationBar`, `PantrixNavigationRail`, `PantrixSidebar` | | `select`; the last also `expand`, `collapse` | `destination`, `reselected`; the last `collapsed`, `section` |
| `PantrixCarousel` | | `change`, `pause`, `play` | `page`, `via` |
| `PantrixPagination`, `PantrixPageJump`, `PantrixPageSize` | | `select` | `page`, `via`; `page`; `size` |
| `PantrixDataTable` | | `sort`, `select`, `selectAll`, `expand`, `collapse`, `open` | `column`, `direction`, `row`, `selected`, `rows` |
| `PantrixTreeView`, `PantrixLazyTreeView` | | `select`, `check`, `uncheck`, `expand`, `collapse`, `action` | `node` |
| `PantrixGraph` | | `select`, `expand`, `collapse`, `zoom` | `node`, `to` |
| `PantrixJsonView`, `PantrixCodeBlock` | | `copy`; the first also `select`, `expand`, `collapse` | `copied`, `level` |
| `PantrixDiffView` | | `expand`, `change` | `lines`, `index` |
| The charts with axes | `Chart`, `ScatterChart` | `select`, `toggle`, `zoom`, `export` | `series`, `shown`, `to`, `format` |
| The other charts | Such as `PieChart`, `Gantt` | The same, as far as each has them | The key of the part (section 7), `shown`, `to`, `format` |
:::

Some come without a person having pressed anything: `open` of an overlay the app opened itself, `show` of a page,
`change` of a carousel with `via=auto`, `dismiss` of a snackbar with `via=timeout`, and `autoRefresh`. Leave them out of
a report of what people do.

## 7. What must never be sent {#what-must-never-be-sent}

**Text that was typed is in no event.** A field reports that it was entered, cleared, submitted or shown, and nothing of
what stands in it. A calendar says which `part` was chosen, and not which day.

What the app itself put in is in the events, and only the app knows whether it is personal data:

:::table
| Key | Component | Its value |
| :--- | :--- | :--- |
| `row`, `column` | `PantrixDataTable` | The row's and the column's key |
| `option` | `PantrixSelect`, `PantrixMultiSelect` | The option's key |
| `segment` | `PantrixSegmentButton` | The option's `tagKey`, or its place |
| `node` | The trees, `PantrixGraph`, `PantrixSankeyChart` | The node's key; a flow is `source>target` |
| `command`, `destination`, `section` | The command palette, the navigation, the accordion | The key of each |
| `page` | `PantrixBreadcrumb` | The page's key. In a carousel and a pagination it is a number |
| `series`, `slice`, `stage`, `task`, `tile` | The charts | The key of the part that was pressed |
:::

- **A key can be a person.** A table that keys its customers by their e-mail address tells an address at each press on a
  row. Key them by a number that says nothing outside the app, or keep `row` out of what is sent (section 8).
- **A `tagKey` can be one too.** It is in `testTag`, and the tag is what every report is told apart by. Never make a
  `tagKey` or a scope's name of a person's data: `tagKey: "call"`, not `"call_\(customer.name)"`.

Apple asks for two things that the library cannot do for an app:

- **The privacy manifest and the App Store's privacy details.** An app that sends events collects product interaction,
  for analytics. It says so in App Store Connect and in its own `PrivacyInfo.xcprivacy`, with the type
  `NSPrivacyCollectedDataTypeProductInteraction` and the purpose `NSPrivacyCollectedDataTypePurposeAnalytics`.
- **App Tracking Transparency.** iOS's question is about following a person across other companies' apps and sites. An
  app that does not do that does not ask it, and a yes to it is not the yes of section 9.

## 8. One connector, with a tracking plan {#one-connector-with-a-tracking-plan}

The connector is the one class that calls the product's SDK, and it is given to the theme. What it sends is decided by a
tracking plan: a list of the events the product has a name of its own for, and of the values that go with each.

```swift
struct PlannedEvent {
    let tag: String
    let action: String
    let name: String
    /// The keys of `props` that go with it. Each one here was looked at: it is no personal data.
    var keeps: Set<String> = []
}

struct ProductEvent: Sendable {
    let name: String
    let properties: [String: String]
    let at: Date
}

struct TrackingPlan {
    let events: [PlannedEvent]

    func productEvent(of event: PantrixUIEvent, at moment: Date) -> ProductEvent {
        if let planned = events.first(where: { $0.tag == event.testTag && $0.action == event.action }) {
            let kept = event.props.filter { planned.keeps.contains($0.key) }
            return ProductEvent(name: planned.name, properties: kept, at: moment)
        }
        var properties = ["ui_component": event.component, "ui_action": event.action]
        properties["ui_screen"] = event.screen
        properties["ui_tag"] = event.testTag
        return ProductEvent(name: "ui_interaction", properties: properties, at: moment)
    }
}
```

The plan of a checkout, with its tags made as the components make them:

```swift
extension TrackingPlan {
    static let checkout = TrackingPlan(events: [
        PlannedEvent(tag: tag("Button", "pay"), action: "click", name: "checkout_pay_tapped", keeps: ["variant"]),
        // `standard` or `express`: the app's own words, and nobody's data.
        PlannedEvent(tag: tag("SegmentButton", "shipping"), action: "select", name: "shipping_set", keeps: ["segment"])
    ])

    private static func tag(_ component: String, _ key: String) -> String {
        pantrixTestTagOf(component, tagKey: key, scope: "Checkout")
    }
}
```

- **What the plan does not name goes as one event,** `ui_interaction`, without its `props`. Products limit how many
  names an app may have, and one name for all the rest leaves the limit to the plan.
- **A value goes because somebody said so.** What is missing in `keeps` stays in the app. A new key in a later version
  of the library, or of a table, is not sent by accident.
- **The sample's plan is stricter.** It tells the library's own words, such as `variant`, from the app's keys, sends
  them with `ui_interaction` too, and stops the app where a plan is written that mixes the two up:
  [`TrackingPlan.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/TrackingPlan.swift).

The connector asks for the consent, makes the product's event and hands it over. Most SDKs keep a queue of their own,
and then this is all there is to it:

```swift
enum Consent { case unknown, granted, denied }

@Observable
final class ProductAnalytics: PantrixAnalytics {
    var consent = Consent.unknown { didSet { sdk.collects(consent == .granted) } }
    private let plan: TrackingPlan
    private let sdk: ProductSDK

    init(plan: TrackingPlan, sdk: ProductSDK) {
        self.plan = plan
        self.sdk = sdk
    }

    func track(_ event: PantrixUIEvent) {
        guard consent == .granted else { return }
        sdk.log(plan.productEvent(of: event, at: .now))
    }
}
```

`ProductSDK` stands for the product's own type here. Look up how long its names and values may be: a tag in several
scopes can be longer than a product takes, and such a component gets a name in the plan.

## 9. Consent, sending and the background {#consent-sending-and-the-background}

- **Unknown is no.** Until the person said yes nothing is kept, not even for later. The answer stays a switch in the
  app's settings.
- **A no after a yes** drops what still waits. A batch that is on its way then and fails is not tried again.

An app that sends to a server of its own needs the queue that an SDK has. The sample's
[`ProductAnalytics.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/ProductAnalytics.swift) has one. Its
`SendPolicy` holds the numbers, and these are the ones it has unless it is given others:

:::table
| Question | The sample's answer |
| :--- | :--- |
| When does a batch go? | When it is full (20 events), when its first event waited 30 seconds, and when the app calls `flush()` |
| On which actor? | The queue is the main actor's. The transport is called off it, with values alone |
| What if there is no network? | The batch goes back to the front of the queue, and is tried again after 1 second, then 2, 4 and so on, 5 minutes at the most |
| How much is kept? | 500 events in memory. Past that the oldest is dropped, and logged |
| In which order do they arrive? | As they happened: one batch is on its way at a time |
:::

iOS stops an app within seconds of its leaving the screen. The sample sends what waits when the `scenePhase` of its
`App` is `.background`, which it is once all windows are. It asks for the time with `beginBackgroundTask(withName:)` and
gives it back when `flush()` returns:
[`AnalyticsSampleApp.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/AnalyticsSampleApp.swift).

## 10. Testing {#testing}

The plan needs no screen. It is a function from one value to another:

```swift
@Test func `a customer's key stays in the app`() {
    let press = PantrixUIEvent(component: "DataTable", action: "open", props: ["row": "ada@example.com"])
    let sent = TrackingPlan.checkout.productEvent(of: press, at: .now)
    #expect(sent.name == "ui_interaction")
    #expect(!sent.properties.values.contains("ada@example.com"))
}
```

What a screen reports is read out of `PantrixRecordingAnalytics`. `HostedView`, which shows the screen and presses it,
is described in [the testing guide](/docs/guides/testing):

```swift
@Test @MainActor func `paying is told under the tag the plan names`() async throws {
    let analytics = PantrixRecordingAnalytics()
    let screen = try await HostedView {
        PantrixTestTheme(analytics: analytics) { CheckoutScreen() }
    }
    try await screen.activate("Checkout.Button_pay")
    let press = try #require(analytics.events(of: "Button").first)
    #expect(TrackingPlan.checkout.productEvent(of: press, at: .now).name == "checkout_pay_tapped")
}
```

- **Type a word and look for it.** Put the connector under the screen, type a word nobody else would write into each
  field, press everything, and check that nothing that is sent holds the word.
- **Do not wait for a timer.** A queue that is given its clock is tested on time that stands still:
  [`TestTime.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalyticsTests/TestTime.swift).

## 11. Pitfalls {#pitfalls}

- **A press is not what came of it.** A button tells its press before its action runs, and one that was given a `form`
  with errors in it does not run it at all. `checkout_pay_tapped` is not a payment: the app tells that itself (section
  4).
- **A key that is renamed silences the plan.** `pay` becomes `pay_now`, and the product hears `ui_interaction`. A test
  that presses what the plan names finds it.
- **Work in `track(_:)`.** It runs on the main actor within the press. Encode and send in a task of its own.

## 12. What holds this {#verification}

- `ButtonTests`, `SelectionTests`, `TextFieldTests`, `DatePickerTests`, `ContainerTests`, `NavigationTests`,
  `OverlayTests` and `DataTests` press the components and compare what they told. `DatePickerTests` also looks that no
  chosen day is in an event, and `TextFieldTests` that nothing that was typed is.
- `ThemeTests`: a theme inside another tells the outer one's listener. `TestingTests`: `PantrixRecordingAnalytics`.
- The sample's `ProductAnalyticsTests` and `TrackingPlanTests` hold the decisions one by one, and its
  `SampleScreenTests` types a promo code and looks that it is in nothing that is sent.
- The demo's pages "Analytics" and "Analytics connector", and their flows in `Demo/Maestro/flows/platform`.
