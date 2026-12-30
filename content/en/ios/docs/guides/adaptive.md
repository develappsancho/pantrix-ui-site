---
title: Fitting the window
description: An app for iPhone and iPad is drawn in windows of very different sizes, and a window changes its size while the app runs. This guide says what Pantrix tells a view about its window, which components arrange themselves by it, and how a product sets its own limits.
---

## 1. The problem {#problem}

A layout wants to know three things: how much room there is, whether a fold divides it, and when either of them changes.
SwiftUI alone answers in parts:

- `horizontalSizeClass` has two values. It is `.regular` for an iPad mini held upright, 744 points wide, and for a
  13-inch iPad on its side, 1366 points wide. One has room for a list, the other for a list, a detail and a third pane.
- `GeometryReader` measures one view and takes all the room it is offered. It does not say how large the window is.
- `UIScreen.main` and `userInterfaceIdiom` tell of the device. An app on an iPad may have a window as narrow as a
  phone's.
- The fold of an iPhone Duo is read with calls that exist from iOS 27.1 on, and each view would ask for it by itself.

Pantrix reads the window once, in the theme, and gives it to every view as one value: a `PantrixWindow`.

:::sketch adaptive
:::

## 2. The window the theme gives {#the-window-the-theme-gives}

There is nothing to set up. The outermost `PantrixTheme`, the one around the content of a `WindowGroup`, reads the
window it is drawn in. A view inside takes it from the environment:

```swift
struct OrderCards: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow) private var window
    let orders: [Order]

    var body: some View {
        let gutter = theme.layout(for: window).gutter
        let columns = window.byWidth(compact: 1, medium: 2, expanded: 3)
        LazyVGrid(columns: Array(repeating: GridItem(spacing: gutter), count: columns), spacing: gutter) {
            ForEach(orders) { OrderCard(order: $0) }
        }
    }
}
```

:::table
| Property | What it says |
| :--- | :--- |
| `widthClass`, `heightClass` | How wide and how tall the window is, in steps |
| `isNarrow`, `isShort` | Whether the width class, or the height class, is `compact` |
| `size` | The size in points, with the room under the status bar and the home indicator |
| `isSizeKnown` | Whether the size has been read |
| `posture` | How the screen is folded (section 6) |
| `verticalBar` | The column the system keeps along one side for bars, or nil (section 6) |
| `breakpoints` | The widths and the heights the classes start at (section 10) |
:::

The size is there before the first picture is drawn. SwiftUI makes the content once before that, though, and in that
moment `isSizeKnown` is false and both classes read `compact`. A layout does not notice. A decision that is made once
and kept, such as the page an app starts on, waits for `isSizeKnown`.

## 3. The classes {#the-classes}

:::table
| Width class | From | Where it is seen |
| :--- | :--- | :--- |
| `compact` | 0 | An iPhone held upright, the outer screen of an iPhone Duo, an iPad window made narrow |
| `medium` | 600 points | An iPad mini held upright, half of a 13-inch iPad on its side |
| `expanded` | 840 points | Most iPhones on their side, an iPad mini on its side, the inner screen of an iPhone Duo |
| `large` | 1200 points | A 13-inch iPad on its side |
| `extraLarge` | 1600 points | A window on an external display |
:::

:::table
| Height class | From | Where it is seen |
| :--- | :--- | :--- |
| `compact` | 0 | An iPhone on its side |
| `medium` | 480 points | Most iPhones held upright, an iPad mini on its side |
| `expanded` | 900 points | An iPad held upright |
:::

The width chooses the layout. The height says whether there is room to stack bars. An iPhone on its side shows why both
are needed: a window of 874 × 402 points is `expanded` in width and `compact` in height.

The classes are in order, so "from this width on" is a comparison: `window.widthClass >= .expanded`.

## 4. Choosing by the window {#choosing-by-the-window}

Three functions pick a value. A class that is left out takes the value of the class below it, and a posture that is left
out takes the value of `flat`. `paneCount` says how many panes have room side by side.

```swift
let columns = window.byWidth(compact: 2, medium: 4)  // 2, 4, 4, 4, 4
let barHeight = window.byHeight(compact: 44.0, medium: 56.0)
let halves = window.byPosture(flat: 1, book: 2, tabletop: 2)
let panes = window.paneCount(maxPanes: 3)  // 1, 1, 2, 3, 3, and 2 at the least in a book
```

A value that several views need gets a name in an extension of `PantrixWindow`, and is read by that name:

```swift
extension PantrixWindow {
    /// How many columns a form has.
    var formColumns: Int { byWidth(compact: 1, medium: 2, large: 3) }

    /// Whether the board has room for its third column. No class starts at 1000 points.
    var fitsThirdColumn: Bool { size.width >= 1000 }
}

struct AddressForm: View {
    @Environment(\.pantrixWindow.formColumns) private var formColumns

    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: formColumns)) { AddressFields() }
    }
}
```

The name also decides how often the view is drawn. A view that reads `\.pantrixWindow` as a whole is drawn again at
every size while somebody drags the edge of an iPad window. One that reads `\.pantrixWindow.widthClass` or
`\.pantrixWindow.formColumns` is drawn again only when that value changes.

## 5. The window is not the device {#the-window-is-not-the-device}

On an iPad the person who uses the app decides how large its window is: in Split View, in Stage Manager, or by dragging
the corner of the window. The same iPad then has several answers:

:::table
| A 13-inch iPad on its side | Width of the window | Class |
| :--- | :--- | :--- |
| The app has the whole screen | 1366 points | `large` |
| The app has half of it | About 680 points | `medium` |
| The app has a narrow strip beside another app | Under 600 points | `compact` |
:::

What follows from it:

- **The answer changes while the app runs.** The theme follows the window through every size, and what reads it is drawn
  again. Nothing has to be observed.
- **Each window has its own.** `WindowGroup` makes its content anew for each window of the app, the theme with it. Two
  windows of one app beside one another may be of different classes.
- **iPadOS puts its buttons over the app.** From iPadOS 26 on, a window smaller than the screen has buttons in the upper
  corner where a line of text starts. `PantrixTopBar`, `PantrixNavigationRail`, `PantrixSidebar`, sheets and the command
  palette keep clear of them. A bar of your own has to do so itself.
- **The app has to allow it.** An iPad app that declares all four orientations and leaves `UIRequiresFullScreen` out of
  its `Info.plist` can be resized. From iOS 27 on the system resizes an app that declares that key as well.

## 6. The iPhone Duo: folds and postures {#the-iphone-duo-folds-and-postures}

The iPhone Duo has an outer screen and an inner one that folds. The theme reads the fold from iOS 27.1 on. Under an
earlier iOS and on every other device the window is flat, so nothing in a layout needs a version check.

:::table
| How it is held | `posture` | What it means for a layout |
| :--- | :--- | :--- |
| Closed | `folds` is empty | A narrow window, 466 × 678 points, with a column for bars |
| Opened flat | One fold, `separatingFold` is nil | One piece, 951 × 669 points. Content may lie over the fold |
| Half open, the fold upright | `isBook` | Two halves side by side |
| Half open, the fold lying across | `isTabletop` | The upper half is looked at, the lower half is touched |
:::

A `PantrixWindowFold` has the line itself in `bounds` and the strip to keep free around it in `clearance`. On the iPhone
Duo the strip is 20 points on each side. `isSeparating` says whether the fold divides the window, `isHalfOpened` whether
the screen is held half open, and `isOccluding` whether the fold hides what is drawn under it.

`posture` is measured from the corner of the window. A view that wants to know where the fold crosses the view itself
asks `PantrixFoldsReader`, which measures from the view's own corner and leaves out a fold that does not cross it:

```swift
struct RouteScreen: View {
    var body: some View {
        PantrixFoldsReader { folds in
            let fold = folds.first { $0.isSeparating && $0.orientation == .horizontal }
            VStack(spacing: fold?.clearance.height ?? 0) {
                RouteMap().frame(height: fold?.clearance.minY)
                RouteSteps().frame(maxHeight: .infinity)
            }
        }
    }
}
```

Two components do this for the usual cases: `PantrixTwoPane` parts two panes at the fold, and `PantrixTabletopLayout`
puts what is looked at above it and the controls below. `keepClearOfFolds()` moves a view to the larger side of a fold
that hides what is under it, and does nothing at a fold that hides nothing.

**The column for bars.** On the outer screen the system keeps a column along one side: the status bar stands at its top,
and an app's bars go below it. The window tells of it in `verticalBar`, and the safe area keeps content out of it.
`PantrixScaffold` puts its navigation there, and the buttons of a `PantrixTopBar` inside it. It does so while the window
is taller than wide and has no fold. In any other window it leaves the column to the status bar. A view of your own
finds the column with `PantrixVerticalBarReader`.

The column has the room of an icon button, and a button with words is cut in it. What is given to a `PantrixTopBar` reads
`\.pantrixBarUpright` and gives its icon there; the actions of a `PantrixPageScaffold` do so by themselves.

## 7. The measures of a page {#the-measures-of-a-page}

`theme.layout(for: window)` gives the measures of a page for the class of the window:

:::table
| Class | `margin` | `gutter` | `columns` | `maxContentWidth` |
| :--- | :--- | :--- | :--- | :--- |
| `compact` | 16 | 16 | 4 | nil |
| `medium` | 24 | 16 | 8 | nil |
| `expanded` | 24 | 24 | 12 | nil |
| `large`, `extraLarge` | 32 | 24 | 12 | 1040 |
:::

```swift
ScrollView {
    ArticleText()
        .maxContentWidth(alignment: .center)
        .padding(.horizontal, theme.layout(for: window).margin)
}
```

- `margin` is the room at the sides of the page, and `gutter` the room between columns and between panes. The density of
  the theme scales both. It does not scale the number of columns or the widest content.
- `maxContentWidth()` keeps text from running across a large screen. Where the class has no limit it changes nothing.
- `spanWidth(available:span:)` of the layout is the width of a part that spans some of the columns, with the gutters
  between them.
- `PantrixPageScaffold` and `PantrixLazyPageScaffold` take the margin by themselves. They are as wide as the page unless
  told otherwise: `width: .content` or `width: .centered` keeps them to `maxContentWidth`.

## 8. A part of the screen has its own room {#a-part-of-the-screen-has-its-own-room}

A component does not know where it will stand. A table in the narrow pane of a wide window has little room, whatever the
window says. `PantrixWindowReader` tells its content the room it is given, as a `PantrixWindow`, so a component asks its
room what a screen asks the window:

```swift
struct OrdersTable: View {
    let orders: [Order]

    var body: some View {
        PantrixWindowReader { room in
            if room.isNarrow {
                OrderRows(orders: orders)
            } else {
                OrderGrid(orders: orders, showsDate: room.widthClass >= .expanded)
            }
        }
    }
}
```

- The room is classed by the breakpoints of the window around, unless the reader is given `breakpoints` of its own.
- The reader is a `GeometryReader` underneath: it fills the room it is offered. In a `ScrollView` it needs a height.
- The room has no fold and no column for bars. For the fold, ask `PantrixFoldsReader`.
- Inside the reader `\.pantrixWindow` is still the window. Hand the room on with `.environment(\.pantrixWindow, room)`
  where everything inside is to go by it.

The panes of `PantrixListDetailScaffold`, `PantrixSupportingPaneScaffold`, `PantrixTwoPane` and `PantrixTabletopLayout`
do that last step themselves: what stands in a pane reads the size of the pane as its window. The posture stays that of
the whole window.

## 9. The components that arrange themselves {#the-components-that-arrange-themselves}

These need no `if` in the app. The second column says what a component asks.

:::table
| Component | Asks | What it does |
| :--- | :--- | :--- |
| `PantrixScaffold` with a `navigation` | Its own width, the fold, the column | Bottom under 600 points, leading edge from there on; bottom at any width where a fold lies across it; the column of an outer screen |
| `PantrixSidebar` | The width of the window, or of the scaffold or the pane it stands in | A rail of icons where less than 840 points would be left beside it |
| `PantrixPageScaffold` | Its own width | Actions as icons in `compact`, written out from `medium` on; with `titlePlacement: .adaptive` the title over the content from `expanded` on |
| `PantrixListDetailScaffold` | Its own room, the fold | One pane, two from `expanded` on, three from `large` on with an `extra`; two at the fold of a book, and on a folding iPhone opened flat. `besideFrom` starts the two in a narrower class |
| `PantrixSupportingPaneScaffold` | Its own room, the fold | A sheet from the bottom, a sheet from the side in `medium`, a pane beside from `expanded` on; parted at any fold |
| `PantrixShowcaseScaffold` | Its own width, the fold | The form alone, with the showcase from `expanded` on, in a card from `large` on |
| `PantrixTwoPane`, `PantrixTabletopLayout` | The fold | Two parts, parted at the fold |
| `PantrixDataTable` | Its own width | A list of records under 600 points |
| `PantrixDiffView` | Its own width | One column in `compact`, the two texts side by side from `medium` on |
| `PantrixMenu`, date and time fields | The window's width | A sheet in `compact`, a popover from `medium` on |
:::

`PantrixPopover`, `PantrixSelect` and `PantrixMultiSelect` are popovers in every window until they are given
`presentation: .adaptive`. `pantrixSheet(edge: .adaptive)` comes from the bottom in a narrow window and from the end in
a wider one, and `pantrixCommandPalette(presentation: .adaptive)` fills a narrow window. Each of these asks the window
as it opens and stays as it is until it closes, even if the window is resized meanwhile.

The scaffold chooses the place of the navigation, and the app says what stands there: its `navigation` closure is given
`.bottom`, `.start` or `.verticalBar`, and draws a `PantrixNavigationBar`, a `PantrixNavigationRail` or an upright bar.
Whole screens with these components are in [the usage guide](/docs/guides/adaptive-usage).

**Overlays at a fold.** While a fold divides the window, an overlay stays in one half of it. No parameter is needed:

:::table
| Overlay | The fold upright, like a book | The fold lying across, on a table |
| :--- | :--- | :--- |
| Dialog | The half that was pressed last, or the half where text starts | The half that was pressed last, or the lower half |
| Sheet from the bottom | The half that was pressed last, as wide as it | The lower half |
| Sheet from a side | The whole half at that side | The lower half |
| Command palette | The half that was pressed last, or the half where text starts | The upper half |
| Popover, menu, tooltip, list of a select | The half its control is in | The half its control is in |
| Snackbar | The half at the end for `.bottomEnd`, the other half elsewhere | Its usual place |
:::

An overlay of your own reads the same facts from `\.pantrixOverlayWindow`: its `folds`, and `openedFrom()`, the place of
the last press.

## 10. Limits of your own {#limits-of-your-own}

A product whose layouts change at other widths has several places to say so. They are separate:

:::table
| What changes | Where it is said |
| :--- | :--- |
| Where the classes start | `PantrixTheme(breakpoints:)`, a `PantrixBreakpoints` |
| The margins, gutters and columns of a page | `PantrixTheme(layouts:)` |
| The width from which navigation stands at the side | `sideNavigationMinWidth` of `PantrixScaffoldStyle` |
| The class a list and its detail stand side by side from | `besideFrom` of `PantrixListDetailScaffoldStyle` |
| The width under which a table is a list | `compactWidth` of `PantrixDataTableStyle` |
:::

**A preset does not change the breakpoints.** A `PantrixDesignPreset` holds colours, type, corners and changes to the
styles of the components. It reaches the widths that are part of a style, by their path:

```swift
struct Brand: PantrixDesignPreset {
    let name = "Brand"

    func colors(dark: Bool) -> PantrixColors { dark ? .dark : .light }

    func componentOverrides() -> PantrixComponentTokenOverrides {
        PantrixComponentTokenOverrides(dimensions: ["scaffold.sideNavigationMinWidth": 640])
    }
}
```

**The theme changes them.** Give the outermost theme the app's own:

```swift
struct RootView: View {
    var body: some View {
        PantrixTheme(preset: Brand(), breakpoints: PantrixBreakpoints(medium: 640, expanded: 900)) {
            AppFrame()
        }
    }
}
```

The size, the folds and the column stay those of the real window. The widths have to rise, and so do the heights:
`PantrixBreakpoints` stops the app otherwise. A theme further in that is given `breakpoints` changes them for its part of
the screen, and for what opens over it. `PantrixTheme(window:)` is another thing: it takes a whole window and fixes its
size as well, which only a preview or a test wants.

Everything inside that asks for a class follows: the helpers, `theme.layout(for:)`, `PantrixWindowReader`, the panes, the
pages, and the menus, dialogs and sheets. Two things go by a width of their own:

- **The navigation of the scaffold** changes sides at `sideNavigationMinWidth` of its style, 600 points. Change that as
  well, as `Brand` does.
- **The table** becomes a list under `compactWidth` of its style, 600 points too.

A width that one screen alone cares about is no breakpoint. Give it a name, as in section 4.

## 11. Previews and tests {#previews-and-tests}

A `PantrixWindow` is a value, so a window that is not at hand is made by hand:

```swift
extension PantrixWindow {
    /// The inner screen of an iPhone Duo, held half open like a book.
    static var book: PantrixWindow {
        let size = CGSize(width: 951, height: 669)
        let line = CGRect(x: size.width / 2, y: 0, width: 0, height: size.height)
        let fold = PantrixWindowFold(
            bounds: line,
            orientation: .vertical,
            isHalfOpened: true,
            isSeparating: true,
            isOccluding: false,
            clearance: line.insetBy(dx: -20, dy: 0)
        )
        return PantrixWindow(size: size, posture: PantrixWindowPosture(folds: [fold]))
    }
}

#Preview("Book") {
    PantrixPreviewTheme(window: .book) { InboxScreen() }
        .frame(width: 951, height: 669)
}
```

The window tells the screen where it is, and `frame` gives it that room. Both are needed: the scaffolds measure their
own room. `PantrixPreviewTheme` and `PantrixTestTheme` put the screen in a `PantrixWindowFrame`, which can also stand by
itself around a part of a screen. A fold is then measured from the corner of the frame, and an overlay opened inside
covers the frame.

What an app picks by the window is tested without drawing. `boardColumns` is a name of the app's own, as in section 4:

```swift
@Test func `the board has two columns in half of an iPad`() {
    let half = PantrixWindow(size: CGSize(width: 678, height: 1024))
    #expect(half.boardColumns == 2)
}
```

A test of a whole screen gives its window to the test theme, `PantrixTestTheme(window:)`, and does not depend on the
simulator it runs on. The rest is in [the testing guide](/docs/guides/testing) and [the previews guide](/docs/guides/previews).

## 12. Pitfalls {#pitfalls}

These are about where a value comes from. What a layout should do with it is in
[the adaptive rules](/docs/guides/adaptive-rules).

- **The window and the room differ on an iPhone on its side.** The window of 874 points is `expanded`, and `paneCount()`
  says two. The list and detail scaffold counts the room between the safe areas, which is under 840 points, and shows
  one pane. In a pane, ask what the scaffold tells: `isSinglePane`, `supportingPlace`.
- **The posture in a pane.** `\.pantrixWindow` in a pane has the size of the pane and the folds of the window. In a
  book, `paneCount()` says two there although the pane is one half. Use `PantrixFoldsReader` in a pane.
- **The sheet of a scaffold.** An extra or a supporting pane that is shown in a sheet reads the room of the sheet. In
  `pantrixSheet` it is the window: that sheet stands over all of it.
- **UIKit around SwiftUI.** In a `UIHostingController` that has a part of a screen, and in the system's own `.sheet` on
  an iPad, the window is larger than the content. Put a `PantrixWindowReader` round the content and hand its room on.

## 13. What holds this {#verification}

:::table
| Tests | What they hold |
| :--- | :--- |
| `WindowTests` | The classes and their limits, the values by class and posture, the number of panes, the measures of a page |
| `ThemeTests` | The window a theme gives, and the one it is given |
| `InteractionTests` | A fold and the column measured from a view's own corner, `keepClearOfFolds()`, `maxContentWidth()`, the room of a reader |
| `ContainerLogicTests` | Panes beside and at a fold, where a supporting pane stands, the room for the buttons of an iPad window |
| `ContainerTests` | The place of the scaffold's navigation, one pane and two, the sheet of a supporting pane, the title of a page |
| `ResizeTests` | What a screen remembers stays while its window grows and shrinks |
| `OverlayLogicTests` | The two halves of a fold, and the half a modal stands in |
:::

These tests give a view its window. Reading the fold and the column from the system has no test of its own.

In the demo, the pages under Adaptive show this at work: `Demo/PantrixDemo/Samples/Adaptive`. Most of their examples
have a choice of windows, so a wide window, a book or a table can be seen on any device.
