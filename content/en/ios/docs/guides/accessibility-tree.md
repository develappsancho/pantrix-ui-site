---
title: The accessibility tree
description: This guide is about what iOS knows of a screen without seeing it: the elements a screen reader stops at, their names, values, traits and tags. It says what a screen written with Pantrix puts there, how a view of your own does the same, how to look at the tree, and why something a test looks for is not in it.
---

## 1. What it is {#what-it-is}

Beside what a screen draws, iOS keeps a tree of what is on it. VoiceOver, Voice Control and Switch Control read that
tree, and so do the Accessibility Inspector, XCUITest and Maestro. A button that is wrong in the tree is a button a
blind person cannot use and a test cannot find.

SwiftUI fills the tree from the views, and three things go wrong in every app:

- A row of four texts is four stops for VoiceOver, where a person sees one thing.
- An icon button without a name says nothing, or the name of the picture.
- An identifier on a stack is copied to everything in the stack, and a test finds five elements by one tag.

An element holds:

:::table
| What | What it says | Who uses it |
| :--- | :--- | :--- |
| Label | The name: "Pay", "Email, Required" | VoiceOver reads it first, Voice Control is told it |
| Value | What it is set to now: "On", "ada@example.com" | VoiceOver, tests |
| Traits | Its kind and its state: a button, a header, a picture, selected, disabled | VoiceOver, and XCUITest for the kind of element |
| Hint | What more there is to know, said after a pause | VoiceOver |
| Actions | What it can do besides being pressed, and whether it can be adjusted | VoiceOver, Voice Control, Switch Control |
| Identifier | The automation tag. Nobody is read it | Tests |
| Frame | Where it stands on the screen | All of them |
:::

:::sketch accessibility-tree
:::

## 2. What a Pantrix screen puts there {#what-a-pantrix-screen-puts-there}

A component is in the tree as what it is to a person, not as what it is drawn of:

:::table
| Component | In the tree |
| :--- | :--- |
| A button, a chip, a link | One element, named by its text or its `accessibilityLabel`. One that loads is disabled, with the value "Loading" |
| A checkbox, a switch | One element with its label and the text under it, and the value "On" or "Off", with "Invalid input" after it where it is wrong |
| A text field | One element: the label, then "Required" or the message of its error. The value is what was typed |
| A segment button, tabs, a radio group, a navigation bar | A container with a tag, and one element for each option. The chosen one is selected |
| `PantrixListItem` | One element with all its texts. What stands in its `trailing` and `supportingLeading` slots is an element of its own. One with `checked` is a switch that says whether it is on |
| `PantrixDataTable` | A container, and an element for each cell, read with its column's name after it. Rows that are pressed are one element each, and their cells are left out |
| `PantrixCard` | A container of what it holds. With an `action` it is one button |
| A chart | The plot by its name, and an element for each place: "Feb", with its values. The legend and the tooltip have their own |
| A dialog, a sheet, a menu | Containers on the window, over the screen. VoiceOver stays inside until they close |
| An icon, a picture, an avatar, a badge | An element where it has an `accessibilityLabel`, and nothing where it has none |
:::

The words the components say by themselves, "On", "Loading", "Close", are in the theme's language.

The order is the order of the views, with the parts of a screen put where a person expects them. In a `PantrixScaffold`
that is a navigation at the side, the top bar, the content, the bottom bar and then the snackbar.

## 3. Names {#names}

- **A text names its control.** `PantrixButton(String(localized: "Pay"))` needs nothing more. Give an
  `accessibilityLabel` where the text is not enough to somebody who does not see what is around it: "Edit" beside an
  address, read alone, is "Edit the delivery address".
- **An icon has to be told.** `PantrixIconButton` takes an `accessibilityLabel` and has no default for it.
- **`nil` says that it is decoration.** The view is left out of the tree, and its tag with it. That is right for an icon
  beside a word that means the same. It is wrong for a button: nobody finds it.
- **A blank name is a mistake.** The diagnostics report it: section 7.
- **A heading says that it is one.** `PantrixText(_:role:)` with `.heading(level: 1)` lets VoiceOver go from one heading
  to the next. `.decorative` leaves a text out.

```swift
VStack(alignment: .leading, spacing: theme.spacing.md) {
    PantrixText(String(localized: "Orders"), style: theme.typography.headline, role: .heading(level: 1))
    HStack(spacing: theme.spacing.sm) {
        // Beside a word that says the same: decoration.
        PantrixIcon(.calendar)
        PantrixText(String(localized: "This week"))
        // By itself: it needs a name.
        PantrixIconButton(.share, accessibilityLabel: String(localized: "Share the orders"), tagKey: "share") { share() }
    }
}
```

## 4. Tags {#tags}

A component given a `tagKey` has the tag `Component_key` as its accessibility identifier, with the scopes it stands in
before it. [The testing guide](/docs/guides/testing) has the rule and the tags of the parts. For the tree, three things matter:

- **A component without a key has no identifier.** Its name, value and traits are there all the same.
- **An `accessibilityIdentifier` of the app's own on a component** takes the place of the component's.
- **`PantrixTheme(testTagPolicy: .off)` takes the tags out of the tree**, and nothing else. An identifier the app sets
  itself stays, and the analytics events still carry the tags.

## 5. A view of your own {#a-view-of-your-own}

A row the app draws itself takes part by the same rules: it is one container with a tag, and a button in it is tagged
after it.

```swift
struct PriceRow: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixTestScope) private var scope
    let label: String
    let amount: String
    let tagKey: String
    let edit: () -> Void

    var body: some View {
        HStack(spacing: theme.spacing.md) {
            // The name and its value are one stop: "Total, TRY 1,240".
            HStack(spacing: theme.spacing.sm) {
                PantrixText(label)
                PantrixText(amount)
            }
            .accessibilityElement(children: .combine)
            PantrixButton(String(localized: "Edit"), tagKey: derivedTagKey(tagKey, part: "edit")) { edit() }
        }
        .accessibilityElement(children: .contain)
        .pantrixTestTag(pantrixTestTagOf("PriceRow", tagKey: tagKey, scope: scope))
    }
}
```

- **`.contain` before the tag.** Without it SwiftUI writes the row's identifier on everything in the row, over the
  button's own.
- **`.combine` for what is one thing.** Merge what is short: a line, a name and its value. A whole card of texts merged
  is one long speech, and a button inside is no longer a stop of its own.
- **`.accessibilityHidden(true)` for what repeats** what is said beside it.
- **`derivedTagKey(_:part:)`** makes the key of a part: `total` and `edit` are `total_edit`.

A control that is none of the library's says its value and how it is adjusted:

```swift
struct Rating: View {
    @Environment(\.pantrixTheme) private var theme
    @Binding var stars: Int

    var body: some View {
        HStack(spacing: theme.spacing.xs) {
            ForEach(1...5, id: \.self) { star in
                PantrixIcon(star <= stars ? .starFilled : .star)
                    .minTouchTarget(theme.platform.minTouchTarget)
                    .onTapGesture { stars = star }
            }
        }
        .accessibilityElement()
        .accessibilityLabel(String(localized: "Rating"))
        .accessibilityValue(String(localized: "\(stars) of 5"))
        .accessibilityAdjustableAction { stars = min(5, max(1, stars + ($0 == .increment ? 1 : -1))) }
        .pantrixTestTag(pantrixTestTagOf("Rating", tagKey: "order"))
    }
}
```

VoiceOver reads it as "Rating, 3 of 5, adjustable", and a swipe up or down changes it.

## 6. Looking at the tree {#looking-at-the-tree}

### 6.1. The Accessibility Inspector

It comes with Xcode: **Xcode → Open Developer Tool → Accessibility Inspector**. Choose the simulator or the connected
device at the top left, turn the pointer on and move it over the screen. It shows the element under it with its label,
value, traits, identifier, hint and actions, and what it stands in. Its audit looks over the whole screen for names that
are missing, targets that are small and colours that do not read.

### 6.2. From a test

Inside the app, [the testing guide](/docs/guides/testing)'s `HostedView` gives the elements in the order VoiceOver comes to
them:

```swift
let screen = try await HostedView { PantrixTestTheme { OrdersScreen() } }
for element in screen.elements { print(element.tag, element.label, element.value, separator: " | ") }
```

From outside, XCUITest prints the tree and runs Apple's own audit:

```swift
import XCTest

@MainActor
final class OrdersAccessibilityTests: XCTestCase {
    func testTheOrdersCanBeReached() throws {
        let app = XCUIApplication()
        app.launch()
        print(app.debugDescription)
        try app.performAccessibilityAudit(for: [.sufficientElementDescription, .hitRegion])
    }
}
```

`performAccessibilityAudit` fails the test for each problem it finds. A closure given to it returns `true` for one that
is to be let through. Maestro prints the same tree with `maestro hierarchy`.

### 6.3. VoiceOver itself

The tree says what there is, and VoiceOver how it sounds. Go through each new screen once on a device with the screen
curtain on. From iOS 27 on a UI test can turn VoiceOver on and hear it:

```swift
if #available(iOS 27, *) {
    let voice = XCUIDevice.shared.voiceOverService
    try voice.enable()
    let first = try voice.currentSpeech().utterance
    let second = try voice.moveForward().utterance
    try voice.disable()
    XCTAssertTrue(first.contains("Orders") && second.contains("This week"), "\(first), \(second)")
}
```

VoiceOver adds words of its own, such as "Button". Look for the words the screen gives, and not for the whole speech.

## 7. What the diagnostics find {#what-the-diagnostics-find}

A theme with `diagnostics: .log`, or with a `PantrixFindings`, looks over the running screen. Four of its checks are
about what this guide is about:

:::table
| `PantrixCheck` | What is wrong | Reported after |
| :--- | :--- | :--- |
| `missingName` | A name is there and is blank | 1.5 seconds |
| `duplicateTestTag` | Two views of the window carry one tag | 1.5 seconds |
| `smallTouchTarget` | A control is pressed in less than 44 points | Half a second |
| `lowContrast` | A text or a mark is hard to tell from what it stands on | At once |
:::

The others are `noStringsForLanguage`, `shadowedShortcut` and `graphCycle`. The times leave out what lasts only as long
as one page takes to give way to another.

They look at Pantrix's components. A control of the app's own is looked at where it says so:

```swift
Swatch(color: color)
    .checkName("Swatch", name: name)
    .checkTouchTarget(min: theme.platform.minTouchTarget, beyond: .zero)
    .accessibilityLabel(name)
    .pantrixTestTag(pantrixTestTagOf("Swatch", tagKey: "accent"))
```

Two things they do not see: a control whose name is `nil`, which counts as decoration, and a name that says the wrong
thing. [The diagnostics guide](/docs/guides/diagnostics) has the rest.

## 8. Common surprises {#common-surprises}

:::table
| What happens | Why | What to do |
| :--- | :--- | :--- |
| `app.staticTexts["Ada Lovelace"]` finds nothing, and the name is on the screen | The row is one element, and its label has all of its texts | Look for the row by its tag, or for a label that contains the name |
| A cell's tag is not found in a table whose rows are pressed | The row reads its cells' texts. A cell the app draws without giving the column's text stays | Look at the row's label |
| A row far down is not found | A `PantrixLazyPageScaffold`, a table and a `List` build the rows near the screen | Scroll to it first |
| A button is found and cannot be tapped | A page that is not lazy has all of its elements in the tree, those off the screen too. `exists` is true and `isHittable` is not | Scroll until it is hittable |
| One tag finds five elements | It is on a stack that is no element of its own | `.accessibilityElement(children: .contain)` before the tag |
| A field's label is not "Email" | It says what the field needs and what is wrong too: "Email, Required" | Look for the field by its tag |
| There is a button called "Close" that nobody drew | It is the dimmed ground of a dialog or a sheet, read last: the way out for a screen reader | Nothing. Look for your own buttons by their tags |
| The tree is empty | SwiftUI builds it for a screen reader or an automation tool. A test inside the app is neither | `HostedView`, from the testing guide |
| An icon button is not found by its tag | Its `accessibilityLabel` is `nil` | Give it a name |
:::

## 9. Keeping it small {#keeping-it-small}

A tree is read as it is asked for, and a long one makes a person swipe for minutes and a UI test wait.

- **Build what is near the screen.** `PantrixLazyPageScaffold` for a page of many rows, `PantrixDataTable` for a table,
  a `LazyVStack` in a scroll view of your own.
- **Merge what is one thing.** Three texts of a line are one stop.
- **Leave out what is drawn for the eye.** A line, a background picture, an arrow at a row's end.

## 10. Testing it {#testing-it}

What a screen reader is told is worth a test where a person depends on it: the total of a checkout, the state of an
order. This one is about a screen with the `PriceRow` of section 5:

```swift
@Test @MainActor func `the total is read as one thing`() async throws {
    let screen = try await HostedView { PantrixTestTheme { CheckoutScreen() } }
    #expect(screen.elements.contains { $0.label == "Total, TRY 1,240" })
    #expect(try screen.element(tagged: "Button_total_edit").traits.contains(.button))
    #expect(screen.elements.filter { $0.tag == "PriceRow_total" }.count == 1)
}
```

## 11. What holds this {#verification}

- `HostedViewTests`: that a container keeps its tag to itself. `InteractionTests`: that a tag follows the policy, and
  what the view holds stays.
- `ElementTests`, `ButtonTests`, `SelectionTests`, `TextFieldTests`, `ContainerTests`, `DataTests`, `OverlayTests` and
  `ChartViewTests`: the names, values and traits of the components, each read out of the tree.
- `DataTests`: that a table of ten thousand rows builds the ones in view.
- `DiagnosticsTests`: each check, and when it stays silent.
- `VoiceOverTests`, in `UITests`: what VoiceOver says of a chart, a calendar, tabs, a tree, a graph and a dialog.
- The demo's pages "Accessibility", "Test tags" and "Diagnostics", and their flows in `Demo/Maestro/flows/platform`.
