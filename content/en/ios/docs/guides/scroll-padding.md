---
title: Where a list ends
description: A list on an iPhone runs behind things: the app's bars, the home indicator, a floating button, the keyboard. While it scrolls that is what is wanted. At its end it is not: the last row has to stand above all of them, or nobody can press it. This guide says what covers a list, how the scaffolds of the library tell their content, and what is left to do in a scroll view of your own.
---

## 1. What covers the end {#what-covers-the-end}

:::table
| What | Who tells the list | What you write |
| :--- | :--- | :--- |
| The home indicator | iOS, by the safe area | Nothing |
| A bottom bar or a top bar in a `PantrixScaffold` | The scaffold, by the safe area | Nothing |
| The bar of a `PantrixPageScaffold` | It is above the list and covers nothing | Nothing |
| The large title of a collapsing bar | The bar's state | `topBarScroll(_:)` on the list, or `largeTitle` on a page |
| The keyboard | iOS, by the safe area | Nothing |
| A floating button, a bar of your own over the list | Nobody, unless you say it | `safeAreaInset(edge:)` |
| A snackbar | Nobody: it is over the content while it is shown | Nothing |
:::

There is one answer to all of it: **the safe area**. A `ScrollView` and a `List` draw behind whatever is in the safe
area and leave room for it at their ends. So a thing that covers a list belongs in the safe area, and once it is there,
no number is passed from one view to another.

:::sketch scroll-padding
:::

## 2. The problem with SwiftUI alone {#the-problem-with-swiftui-alone}

A bar that is laid over a screen with a `ZStack` or an `overlay` is not in the safe area. The usual mend is a padding
under the last row, as tall as the bar:

```swift
ZStack(alignment: .bottom) {
    ScrollView {
        LazyVStack { ForEach(orders) { OrderRow(order: $0) } }
            // WRONG: the bar is 64 points today, on this phone, in this text size.
            .padding(.bottom, 64)
    }
    TabsOfMyOwn()
}
```

It goes wrong in four places. The bar grows with the text size, and the number does not. The keyboard lifts the bar,
which then covers what is left of the list. The scroll indicator runs down behind the bar. And a keyboard's focus or
VoiceOver may bring a row to the edge of the list, which is behind the bar.

`safeAreaInset(edge:)` mends these, but not inside a `NavigationStack`. A stack hears of the window's own safe area, and
the inset of a view around it does not reach its pages: a page ends behind the bar.

## 3. What the scaffold tells its content {#what-the-scaffold-tells-its-content}

`PantrixScaffold` puts its top and bottom bars in the safe area of its content. The list is written as if there were no
bars:

```swift
struct OrdersScreen: View {
    let orders: [Order]
    @Binding var destination: String

    var body: some View {
        PantrixScaffold {
            List(orders) { OrderRow(order: $0) }
        } topBar: {
            PantrixTopBar(String(localized: "Orders"))
        } bottomBar: {
            PantrixNavigationBar(items: destinations, selected: $destination, tagKey: "main")
        }
    }
}
```

- The first row begins under the top bar, the rows pass beneath both bars, and the last one ends above the bottom bar.
  What does not scroll stands between the bars.
- The scaffold that takes `navigation` does the same, wherever it stands the navigation. Beside a rail or a sidebar
  there is nothing at the foot but the home indicator.
- **Navigation stacks.** The scaffold hands the room of its bars to the `NavigationStack` or `NavigationSplitView` in
  it. A page that is pushed ends above the bar as the first one does.
- **What the system presents** over the app, a `.sheet` or a `fullScreenCover`, covers the bars. It is told nothing of
  them, and needs nothing.
- **Snackbars** stand between the bars too, over the content, and take no room from it.

To see what is taken, read it: `GeometryReader { place in … }` in the content has it in `place.safeAreaInsets`.

## 4. A page {#a-page}

`PantrixPageScaffold` and `PantrixLazyPageScaffold` scroll what they hold and keep the page's margins round it. In a
scaffold they end above its bar, with no parameter for it:

```swift
PantrixLazyPageScaffold(String(localized: "Orders"), tagKey: "orders") {
    ForEach(orders) { OrderRow(order: $0) }
}
```

For a page whose content scrolls by itself, a `List`, a table, a list of your own, give it `scroll: .none`:

```swift
PantrixPageScaffold(String(localized: "Orders"), scroll: .none, tagKey: "orders") {
    ScrollView {
        LazyVStack(spacing: 0) { ForEach(orders) { OrderRow(order: $0) } }
    }
}
```

The page's margins are then in the safe area as well. The list runs to the edges of the page, and its rows keep the
margins, the last one at the foot too.

## 5. A scroll view of your own {#a-scroll-view-of-your-own}

Leave the scroll view as large as its room, and put the margins where they belong:

:::table
| Modifier | On | What it does at the end |
| :--- | :--- | :--- |
| `.padding()` | The content in the scroll view | Room after the last row. The indicator runs to the edge |
| `.safeAreaPadding()` | The scroll view | Room after the last row and for the indicator. The rows pass through it |
| `.contentMargins(…, for: .scrollContent)` | The scroll view | Room after the last row, and none for the indicator |
| `.padding()` | The scroll view | The scroll view gets smaller, and the rows are cut at its edge |
| `.ignoresSafeArea()` | The scroll view | Takes the room away: the last row ends behind the bar |
:::

```swift
struct Feed: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow) private var window
    let orders: [Order]

    var body: some View {
        ScrollView {
            LazyVStack(spacing: theme.spacing.md) { ForEach(orders) { OrderRow(order: $0) } }
                .padding(.vertical, theme.spacing.lg)
        }
        // The rows keep the page's margins, and the indicator stays at the edge.
        .contentMargins(.horizontal, theme.layout(for: window).margin, for: .scrollContent)
    }
}
```

A picture that is to run behind the bars stands in the `background` of the scroll view with `.ignoresSafeArea()` of its
own. The scroll view keeps its safe area.

## 6. A floating button {#a-floating-button}

The library has no component for it: it is an icon button, and `safeAreaInset` puts it in the safe area. The list passes
beneath the button, and its last row ends above it:

```swift
PantrixLazyPageScaffold(String(localized: "Orders"), tagKey: "orders") {
    ForEach(orders) { OrderRow(order: $0) }
}
.safeAreaInset(edge: .bottom, alignment: .trailing, spacing: 0) {
    PantrixIconButton(
        .plus,
        accessibilityLabel: String(localized: "New order"),
        variant: .solid,
        size: .large,
        tagKey: "new_order"
    ) {
        startOrder()
    }
    .padding(theme.spacing.lg)
}
```

- Put it on the page and not on the scaffold. On the page it stands above the bottom bar, and goes with the page.
- Presses beside the button reach the list: the inset is as wide as the button and its padding.
- It rises with the keyboard. Where a page has text fields, leave the button out while one has the focus.
- In an `overlay` the same button would cover the last row.

A bar of your own, a total with a button that pays, is the same with `alignment: .center` and a fill that runs behind
the home indicator. How such a fill is given is in [the system bars guide](/docs/guides/system-bars).

## 7. The keyboard {#the-keyboard}

- iOS adds the keyboard to the safe area. A scroll view ends above it, whoever wrote it.
- In a `PantrixScaffold` the keyboard comes over the bottom bar, and the content ends at whichever of the two is higher.
  The bar's room is not left above the keyboard. A rail or a sidebar stays where it is.
- `PantrixShowcaseScaffold` does the same with its `bottomBar`.
- SwiftUI brings the line that is typed into view, and the keyboard may still cover the edge of the box and the message
  under it. A Pantrix text field scrolls its scroll view on, so that the whole field is seen. The field has to stand in
  a scroll view for that.
- A form that is submitted with an error puts the focus on the first field that is wrong and brings it into view.

How the keyboard is put away is in [the keyboard dismissal guide](/docs/guides/keyboard-dismissal).

## 8. The top end {#the-top-end}

A bar with a collapsing title stands over the content while it is open, so the list needs room above its first row. Its
state tells it:

```swift
struct OrderList: View {
    let orders: [Order]
    @State private var bar = PantrixTopBarState()

    var body: some View {
        VStack(spacing: 0) {
            PantrixTopBar(String(localized: "Orders"), state: bar)
            List(orders) { OrderRow(order: $0) }.topBarScroll(bar)
        }
    }
}
```

`topBarScroll(_:)` leaves the room of the large title above the first row, and closes the title as the list scrolls. A
page does both with `largeTitle: true`.

Under a bar that does not collapse, a line parts it from the rows that pass beneath it: `scrolled: true` on
`PantrixTopBar`. A page draws that line by itself.

## 9. Focus beneath a bar {#focus-beneath-a-bar}

With a keyboard attached and Full Keyboard Access on, Tab moves the focus down a list. SwiftUI brings what takes the
focus into the safe area of the scroll view. The bars of a scaffold are part of that, so the focus stops above the bar
and not behind it.

A focus ring is drawn outside its control. Leave the first and the last row the room of a ring, or it is cut at the bar:

```swift
ScrollView {
    LazyVStack(spacing: theme.spacing.sm) {
        ForEach(orders) { order in
            PantrixButton(order.title, variant: .outline, tagKey: "order_\(order.id)") { open(order) }
        }
    }
    .padding(.vertical, theme.platform.focusRingReach)
}
```

## 10. In a sheet {#in-a-sheet}

A `pantrixSheet` scrolls what it holds and keeps it above the home indicator and the keyboard. Nothing is written for
it. A `List` in a sheet scrolls itself: `scrollContent: false` gives it the height that is left under the title.

```swift
struct CustomerChoice: ViewModifier {
    @Binding var isOpen: Bool
    let customers: [Customer]

    func body(content: Content) -> some View {
        content.pantrixSheet(
            visible: $isOpen,
            title: String(localized: "Choose a customer"),
            fullScreen: true,
            scrollContent: false,
            tagKey: "customers"
        ) {
            List(customers) { CustomerRow(customer: $0) }
        }
    }
}
```

## 11. Pitfalls {#pitfalls}

- **A bar in the page.** A `VStack` with a scroll view and a bar under it leaves nothing covered, and is right for a bar
  that hides what is behind it. The bar is then above the keyboard too, which the bar of a scaffold is not.
- **`ignoresSafeArea()` for a colour.** Put on the whole screen to fill the edges with a colour, it takes the room away
  from every list inside. Give the colour alone to `background`, or to the scaffold as `containerColor`.
- **The room twice.** A padding as tall as the bar, left from before a scaffold was there, adds to what the scaffold
  says. Take it out.
- **A list in a page that scrolls.** The list has no height there, and only one of the two should end above the bars.
  Use `scroll: .none` on the page, or make the rows part of the page with `PantrixLazyPageScaffold`.

## 12. Testing it {#testing-it}

What counts is where the last row stands, and not that it exists. A UI test scrolls to the end and compares two frames:

```swift
@MainActor
final class OrderListTests: XCTestCase {
    func testTheLastRowStandsAboveTheBar() {
        let app = XCUIApplication()
        app.launch()
        let last = app.staticTexts["Order 1001"]
        for _ in 0..<20 where !last.isHittable { app.swipeUp(velocity: .fast) }
        app.swipeUp()
        let bar = app.descendants(matching: .any)
            .matching(hasPantrixTag("NavigationBar", tagKey: "main")).firstMatch
        XCTAssertLessThanOrEqual(last.frame.maxY, bar.frame.minY)
    }
}
```

By hand, try the end of each list with the largest text size, with the keyboard open, on an iPhone with a home button
and on one without, and on its side.

## 13. What holds this {#verification}

- `ScaffoldStackTests`: a page in a `NavigationStack`, the first one and a pushed one, is told the same room at its foot
  as a page without a stack.
- `ContainerTests`: the bars of a scaffold and what it holds, and a page with `scroll: .none` that gives its content the
  room that is left.
- `ContainerLogicTests`: the title of a collapsing bar goes from its band into the row as the content scrolls.
- `ScreenshotTests`: a scaffold and a page with a safe area at both ends.
- `TouchTests`, in `UITests`: the keyboard comes over the bar at a scaffold's foot, and the field that is typed into stands
  over it.

No test of the library moves the focus down a list with keys. That is tried by hand: the demo's page "Scaffold" has "Focus in a list that scrolls beneath the bars" and "The window's safe area", and
its page "Page Scaffold" has a list with `scroll: .none`.
