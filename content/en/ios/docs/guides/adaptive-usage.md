---
title: Recipes for whole screens
description: This guide is for the moment you have a screen to build and it has to work on an iPhone, on an iPad whose window is dragged narrower, and on a folding iPhone. Each section takes one kind of screen, says which part of the library lays it out, and shows the code.
---

## 1. Which recipe {#which-recipe}

First decide what you are writing:

- **A screen** has the whole window, or the place a scaffold gives it. It asks the window: `\.pantrixWindow`.
- **A component** does not know where it will be put. It asks for its own room, with `PantrixWindowReader`.

:::table
| The screen | Take | Section |
| :--- | :--- | :--- |
| The app's frame and its main destinations | `PantrixScaffold` with `navigation` | 2 |
| A list, and the item opened in it | `PantrixListDetailScaffold` | 3 |
| Main content, and something that helps with it | `PantrixSupportingPaneScaffold` | 4 |
| Two things that are always both in view | `PantrixTwoPane` | 5 |
| A form with a picture or a welcome beside it | `PantrixShowcaseScaffold` | 6 |
| Records in columns | `PantrixDataTable` | 7 |
| A part that is there in some windows only | an `if`, or a value by the window | 8 |
| Something to look at, and the controls for it | `PantrixTabletopLayout` | 9 |
:::

With SwiftUI alone each of these screens becomes an `if` over two trees of views. That has two costs. The views in one
tree are not the views in the other, so what a person typed or scrolled to is gone when the window changes. And the fold
of an iPhone Duo is one more branch in every screen. The components above keep the same views in every layout and know
the fold by themselves.

:::sketch adaptive-usage
:::

## 2. The app's frame {#the-app-s-frame}

`PantrixScaffold` decides where the navigation stands and tells you, as `placement`. You draw the same destinations for
each place:

```swift
struct AppFrame: View {
    @Environment(\.pantrixWindow.widthClass) private var widthClass
    @State private var destination: String? = "orders"
    @State private var openSections: Set<String> = []

    var body: some View {
        PantrixScaffold {
            DestinationScreen(key: destination)
        } navigation: { placement in
            switch placement {
            case .bottom:
                PantrixNavigationBar(items: destinations, selected: $destination, tagKey: "main")
            case .start where widthClass >= .large:
                PantrixSidebar(groups: groups, selected: $destination, expanded: $openSections, tagKey: "main")
            case .start:
                PantrixNavigationRail(items: destinations, selected: $destination, tagKey: "main")
            case .verticalBar:
                PantrixNavigationBar(
                    items: destinations,
                    selected: $destination,
                    orientation: .vertical,
                    tagKey: "main"
                )
            }
        }
    }
}
```

:::table
| `placement` | When |
| :--- | :--- |
| `.bottom` | The scaffold is narrower than 600 points, or it runs across the fold of a device that stands on a table |
| `.start` | The scaffold is 600 points wide or wider |
| `.verticalBar` | The scaffold reaches the column iOS keeps for bars on the outer screen of an iPhone Duo |
:::

- The width is the scaffold's own. To move the navigation at another width, give the scaffold
  `PantrixScaffoldStyle(sideNavigationMinWidth: 700)`, or put the style in the theme for every scaffold.
- A `PantrixSidebar` can stand alone in place of the rail. While less than 840 points of the scaffold are left beside it,
  it is a rail of icons by itself; at its usual 248 points it is open in a scaffold of 1088 points and wider.
- The screen in the scaffold stays the same view as the navigation moves. A text that is half written stays.
- `\.pantrixWindow` inside the scaffold is still the whole window, not the room beside a sidebar. The scaffolds below
  measure their own room. A layout of your own does it with `PantrixWindowReader`.

How a list ends above the bottom bar is in [the scroll padding guide](/docs/guides/scroll-padding).

## 3. A list and its detail {#a-list-and-its-detail}

An inbox, settings, contacts, files. Where there is room the list and the detail stand side by side. Where there is not,
the detail slides in over the list.

```swift
struct InboxScreen: View {
    let mails: [Mail]
    @State private var inbox = PantrixListDetailState()

    var body: some View {
        PantrixListDetailScaffold(
            state: inbox,
            listTitle: String(localized: "Inbox"),
            detailTitle: { mail($0)?.subject ?? "" },
            tagKey: "inbox"
        ) { _ in
            PantrixLazyPageScaffold(String(localized: "Inbox")) {
                ForEach(mails) { mail in
                    PantrixListItem(
                        mail.from,
                        supportingText: mail.subject,
                        selected: mail.id == inbox.selectedKey,
                        tagKey: "mail_\(mail.id)"
                    ) {
                        inbox.select(mail.id)
                    }
                }
            }
        } detail: { id, scaffold in
            if let mail = mail(id) {
                // The way back is there only while the detail is in the list's place.
                PantrixPageScaffold(mail.subject, onBack: scaffold.isSinglePane ? { inbox.back() } : nil) {
                    PantrixText(mail.body)
                }
            }
        } emptyDetail: { _ in
            PantrixEmptyState(String(localized: "Pick a message to read"), icon: .inbox)
        }
    }

    private func mail(_ id: String) -> Mail? { mails.first { $0.id == id } }
}
```

:::table
| Room of the scaffold | Panes |
| :--- | :--- |
| Under 840 points | One: the list, or the detail over it |
| From 840 points | Two |
| From 1200 points, where `extra` is given | Three |
| Any width, held like a book | Two at the least; they meet at the fold |
:::

- In one pane a swipe from the detail's leading edge, Escape and VoiceOver's escape gesture go back. In two panes back is
  the app's own.
- `emptyDetail` is made only while two panes are there and no item is open. Settings open their first section there:
  `Color.clear.onAppear { settings.select("general") }`. On a phone it never runs, and the list shows first.
- `extra` is a third pane for the open item. `showExtra()` on the state opens it: beside the detail where there is room
  for three, and in a sheet over it elsewhere. What closes the detail in one pane closes the sheet first.
- `resizable: true` puts a handle between the panes. The width is the state's `listWidth`.
- An app that opens where it was left keeps the key itself, in `@SceneStorage`, and gives it back as
  `PantrixListDetailState(initialSelectedKey:)`.

## 4. Main content and what supports it {#main-content-and-what-supports-it}

A document and its comments, a chart and its filters. The main content is the screen; the other pane comes and goes.

```swift
struct ReportScreen: View {
    @State private var comments = PantrixSupportingPaneState()
    // Kept with the screen: the pane is made anew as it goes from beside the report into a sheet.
    @State private var draft = ""

    var body: some View {
        PantrixSupportingPaneScaffold(
            state: comments,
            mainTitle: String(localized: "Quarterly report"),
            supportingTitle: String(localized: "Comments"),
            tagKey: "report"
        ) { scaffold in
            Report(areCommentsShown: scaffold.isSupportingShown) {
                if scaffold.isSupportingShown { comments.hide() } else { comments.show() }
            }
        } supporting: { scaffold in
            // In the sheet the title and the close button are the scaffold's.
            Comments(draft: $draft, hasOwnTitle: scaffold.supportingPlace != .sheet)
        }
    }
}
```

:::table
| Room of the scaffold | `presentation: .sheet` | `presentation: .pane` |
| :--- | :--- | :--- |
| Under 600 points | A sheet from the bottom | In the main content's place |
| 600 to 839 points | A sheet from the side | In the main content's place |
| From 840 points | Beside the main content | Beside the main content |
| Held like a book | Either side of the fold | Either side of the fold |
| Half open on a table | Under the fold | Under the fold |
:::

- In a wide room the pane is open from the start, unless the state is made with `initiallyShownBeside: false`. In a
  narrow one it is closed until `show()`.
- A window that gets narrower does not open the sheet. A sheet that is open goes beside the content as the window grows.
- `PantrixSupportingPaneScaffoldStyle` sets which `side` the pane stands at, how wide it is, and from which class on it
  stands beside: `besideFrom: .medium` keeps it there on an iPad held upright.

## 5. Two panes {#two-panes}

`PantrixTwoPane` always draws both panes. It is for a text and its translation, an editor and its preview, a before and
an after. Let the window choose how they stand, and make the panes once:

```swift
struct CompareScreen: View {
    @Environment(\.pantrixWindow) private var window
    @State private var share = PantrixPaneSize.fraction(0.5)

    var body: some View {
        PantrixTwoPane(
            // One call, and a value that changes: the panes stay the same views.
            orientation: window.paneCount() >= 2 ? .sideBySide : .stacked,
            firstSize: $share,
            tagKey: "compare"
        ) {
            DocumentText(.before)
        } second: {
            DocumentText(.after)
        }
    }
}
```

- `window.paneCount()` is 1 under 840 points, 2 from there on, and at least 2 for a device held like a book.
- The first pane takes a share, `.fraction(0.4)`, or points, `.fixed(320)`. A binding brings a handle to drag; a plain
  value does not.
- Where a fold runs between the panes, they take its two sides and neither the size nor the gap counts.
- What stands in a pane reads the pane's size as its `\.pantrixWindow`, as it does in the scaffolds above.

## 6. A form beside a picture {#a-form-beside-a-picture}

Signing in, signing up, a first run. `PantrixShowcaseScaffold` shows the form alone in a narrow room, and the picture
beside it from 840 points on:

```swift
struct SignInScreen: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixShowcaseScaffold(title: String(localized: "Sign in"), scrim: .full, tagKey: "signIn") { _ in
            SignInForm()
        } showcase: {
            PantrixText(String(localized: "Get on the same page as your team"), style: theme.typography.headline)
        } showcaseBackground: {
            Image(decorative: "Welcome").resizable().scaledToFill()
        } header: { showcaseShown in
            // The picture has the logo where it is shown.
            if !showcaseShown { Logo() }
        }
    }
}
```

From 1200 points on, the two stand in a card in the middle; `frame: .edge` keeps them at the edges of the window. The
form scrolls where it does not fit and stays clear of the keyboard.

Where you lay such a screen out by hand, one thing matters more than the sizes. SwiftUI ties `@State` to the place a
view is made in:

```swift
VStack {
    // WRONG: the form is made in two places. The email that was typed is gone when the phone is turned.
    if window.isNarrow {
        SignInForm()
    } else {
        HStack {
            Welcome()
            SignInForm()
        }
    }

    // RIGHT: the form is one view in every layout. What comes and goes stands beside it.
    HStack {
        if !window.isNarrow { Welcome() }
        SignInForm()
    }
}
```

## 7. A table that becomes cards {#a-table-that-becomes-cards}

`PantrixDataTable` does it by itself. Narrower than 600 points it is a list of records, each value after its column's
name:

```swift
PantrixDataTable(
    rows: orders,
    columns: [
        .text(key: "number", header: String(localized: "Order"), pin: .start) { "#\($0.id)" },
        .text(key: "customer", header: String(localized: "Customer")) { $0.customer },
        .text(key: "date", header: String(localized: "Date"), showInList: false) { $0.date },
        .text(key: "total", header: String(localized: "Total"), alignment: .trailing) { $0.total }
    ],
    rowKey: { $0.id },
    tagKey: "orders"
)
```

The width it goes by is its own, so a table in a narrow pane of a wide window is a list as well. The limit is the
style's `compactWidth`, `layout: .table` or `.list` keeps it one of the two, and `listContent` draws a record your own
way.

A component of your own does the same with `PantrixWindowReader`. Behind the content, the reader has the content's size
and does not make it taller:

```swift
struct OrderOverview: View {
    let orders: [Order]
    // Kept above the two views, which are not the same view.
    @Binding var selection: String?
    @State private var widthClass = PantrixWindowWidthClass.compact

    var body: some View {
        Group {
            if widthClass == .compact {
                OrderCards(orders: orders, selection: $selection)
            } else {
                OrderGrid(orders: orders, selection: $selection, showsDate: widthClass >= .expanded)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .background {
            PantrixWindowReader { room in
                Color.clear.onChange(of: room.widthClass, initial: true) { widthClass = room.widthClass }
            }
        }
    }
}
```

## 8. Showing, hiding and changing {#showing-hiding-and-changing}

An extra that has nothing to remember comes and goes with an `if`:

```swift
VStack {
    if window.isNarrow { AddToCartBar() }
    if window.widthClass >= .expanded { OrderSummary() }
    // A phone on its side: wide enough, but not tall enough.
    if !window.isShort { Benefits() }
    // In both layouts: one button, and a value that changes.
    PantrixButton(String(localized: "Continue"), fullWidth: window.isNarrow, tagKey: "continue") { goOn() }
}
```

A part that is hidden takes no room, is not read by VoiceOver, and loses its `@State`. Where the same content is in both
layouts, keep what it remembers in one of three ways, the first one first:

:::table
| Way | When |
| :--- | :--- |
| Make it in one place and change the value it is given | Its size, its label or what stands beside it changes |
| Keep the state above the `if` and hand it down as a binding | Two different views show the same thing, as in section 7 |
| Change what is around it with `AnyLayout` | The content goes from under one another to side by side |
:::

```swift
struct Totals: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow.isNarrow) private var isNarrow

    var body: some View {
        let layout =
            isNarrow
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: theme.spacing.sm))
            : AnyLayout(HStackLayout(spacing: theme.spacing.md))
        // The same two views in both arrangements.
        layout {
            TotalCard(period: .week)
            TotalCard(period: .month)
        }
    }
}
```

## 9. On a table {#on-a-table}

An iPhone Duo stands half open on a table with its fold lying across. What is looked at belongs above the fold, and what
is touched below it:

```swift
PantrixTabletopLayout(flatControls: .overlay, tagKey: "player") { _ in
    Film()
} controls: { arrangement in
    // On a table the controls have the whole lower half.
    PlayerControls(isLarge: arrangement == .tabletop)
}
```

- `arrangement` is `.tabletop` on a table, `.book` for a device held like a book, with the content before the fold and
  the controls past it, and `.flat` everywhere else.
- Flat, the controls stand under the content, or over its lower edge with `flatControls: .overlay`.
- Both parts stay the same views as the posture changes: a film goes on from where it was.
- The layout looks for the fold in its own room. It needs the place the fold runs through: give it the screen.

A scaffold's navigation goes to the bottom on a table by itself, and a supporting pane goes under the fold.

## 10. What opens near a fold {#what-opens-near-a-fold}

Pantrix's overlays keep off a fold without being told. While a half-open device parts the window in two, a dialog, a
bottom sheet or a popover opens in one half of it: the one that was pressed last, or the one its control is in. On a
table a sheet takes the lower half and the command palette the upper one. The whole list is in
[the adaptive guide](/docs/guides/adaptive).

An overlay of your own places itself by the same facts, from `\.pantrixOverlayWindow`:

```swift
/// The part of the window a panel of the app's own opens in. Asked once, as the panel opens.
@MainActor
func part(of window: CGRect, for overlay: PantrixOverlayWindow) -> CGRect {
    guard let fold = overlay.folds.first(where: { $0.isSeparating && $0.orientation == .vertical }) else {
        return window
    }
    // The clearance is the strip iOS asks an app to keep free around the fold.
    let (left, right) = window.divided(atDistance: fold.clearance.minX - window.minX, from: .minXEdge)
    let isOnTheLeft = (overlay.openedFrom()?.x ?? 0) < fold.bounds.midX
    return isOnTheLeft ? left : right.divided(atDistance: fold.clearance.width, from: .minXEdge).remainder
}
```

The folds and `openedFrom()` are in SwiftUI's `global` space, so they compare directly. A view on the page that lies
over a fold which hides what is under it is kept clear with `.keepClearOfFolds()`.

## 11. Trying it {#trying-it}

:::table
| Where | What to do | What to look at |
| :--- | :--- | :--- |
| An iPhone in Device Hub | **Controls → Rotate Left** | The rail in place of the bottom bar; a text typed before is still there |
| An iPad in Device Hub | In its Settings, **Multitasking & Gestures**, turn on windowed apps, and drag the corner of the window | Each limit: 600, 840 and 1200 points |
| An iPhone Duo with iOS 27.1 or later | **Closed**, **Partially Open** and **Open** under the device; partially open, turn it as well | The column for bars outside, the panes at the fold inside |
| A preview in Xcode | `PantrixPreviewTheme(window:)` in a frame of the same size | A window you have no device for |
| The library's demo | The window selector on the card of an example | A wide window on a phone, and a fold on any device |
:::

The demo opens on a page by its link:

```bash
xcrun simctl openurl booted "pantrixui-ios://page/adaptive-list-detail"
```

A preview needs both the window and the frame. The window says how the screen is folded, and the scaffolds measure the
room they really have. A window made by hand, a folded one too, is in [the adaptive guide](/docs/guides/adaptive), and the rest
of the previews in [the previews guide](/docs/guides/previews).

## 12. Testing it {#testing-it}

A decision by the window is a value and is tested without a screen: `window.paneCount()`, or a name you gave to a
`byWidth`. A whole screen is told its window by `PantrixTestTheme(window:)`, in a frame of that size; how it is shown
and read is in [the testing guide](/docs/guides/testing).

What turning the phone does to a text is a test from outside, with XCUITest. It is worth one test in every screen with a
form:

```swift
@MainActor
final class SignInTests: XCTestCase {
    func testWhatIsTypedStaysAsThePhoneIsTurned() {
        let app = XCUIApplication()
        app.launch()
        let email = app.descendants(matching: .any)
            .matching(hasPantrixTag("TextField", tagKey: "email", scope: "signIn")).firstMatch
        email.tap()
        email.typeText("ada@example.com")
        XCUIDevice.shared.orientation = .landscapeLeft
        XCTAssertEqual(email.value as? String, "ada@example.com")
        XCUIDevice.shared.orientation = .portrait
    }
}
```

## 13. Pitfalls {#pitfalls}

- **A scaffold in a `ScrollView`.** The scaffolds fill the room they are given, and a scroll view has no height to give.
  Give a scaffold the screen, and let its panes scroll.
- **A phone on its side.** The two scaffolds with panes count the room between the safe areas. A window of 874 points is
  `expanded` and still leaves them less than 840: one pane. Ask `isSinglePane` and `supportingPlace`, not the window.
- **State in a pane that is made anew.** The detail is new for each item that is opened. A supporting pane and an
  `extra` are new as they go from beside the others into a sheet and back. Keep what they remember with the screen.
- **A stack in the narrow window only.** An app that has a `NavigationStack` there and none in a wide window makes its
  screens anew as the window crosses the limit. Keep the open page and the selection above that `if`.

## 14. What holds this {#verification}

In the library's tests:

- `WindowTests` for the classes and the count of panes, `InteractionTests` for folds, the vertical bar and
  `keepClearOfFolds()`.
- `ContainerLogicTests` and `OverlayLogicTests` for where panes and overlays stand, at a fold too.
- `ContainerTests` for the app's frame, the list and detail and the showcase in a narrow and in a wide window, for the
  supporting pane in its sheet, and for the tabletop layout on a table.
- `ResizeTests`: what a screen remembers stays as its window grows and shrinks, in the scaffolds above and in the
  tabletop layout.
- `TouchTests`, from outside: a pane is dragged wider, and a detail is swiped back to its list before the page is left.

The demo has a page for each recipe, with the code beside it. Under Adaptive: "List and detail", "Supporting pane", "Two
panes", "Sign-in screen", "Table", "Show and hide", "Tabletop" and "Overlays on a fold". The frame of an app is on
"Scaffold", and the ready-made sign-in screen on "Showcase Scaffold".
