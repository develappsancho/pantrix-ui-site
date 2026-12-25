---
title: The rules of an adaptive interface
description: An app that keeps these twelve rules works in every window: on an iPhone held either way, on both screens of an iPhone Duo, and in an iPad window of any size.
---

In the code, `theme` is `@Environment(\.pantrixTheme)`, `window` is `@Environment(\.pantrixWindow)` and `typeSize` is
`@Environment(\.dynamicTypeSize)`.

## 1. Ask the window, not the device {#ask-the-window-not-the-device}

An iPad window can be as narrow as a phone's, and the screen of an iPhone Duo changes while the app runs. The kind of
device says nothing of the room there is.

```swift
// Wrong
if UIDevice.current.userInterfaceIdiom == .pad { OrderBoard(columns: 3) }

// Right
if window.widthClass >= .expanded { OrderBoard(columns: 3) }
```

:::sketch adaptive-rules
:::

## 2. Ask for the class, not for the size {#ask-for-the-class-not-for-the-size}

A number that is written in every screen is soon another number in one of them. A view that reads the size is also drawn
again at every step of a window that is being resized. Read `\.pantrixWindow.widthClass` where the class is all you
need.

```swift
// Wrong
if window.size.width >= 840 { OrderFilters() }

// Right
if window.widthClass >= .expanded { OrderFilters() }
```

## 3. Let a component ask its own room {#let-a-component-ask-its-own-room}

A screen asks the window. A component does not know where it will stand: in the narrow pane of a wide window it has
little room, whatever the window says.

```swift
// Wrong, in a component
if window.isNarrow { OrderRows() } else { OrderTable() }

// Right
PantrixWindowReader { room in
    if room.isNarrow { OrderRows() } else { OrderTable() }
}
```

## 4. Make what is in both layouts in one place {#make-what-is-in-both-layouts-in-one-place}

To SwiftUI, content that is written in two branches is two views. When the class changes one of them goes, and the text
that was typed, the selection and the place in a list go with it.

```swift
// Wrong
if window.isNarrow {
    VStack { SearchField(); OrderFilters() }
} else {
    HStack { SearchField(); OrderFilters() }
}

// Right
let arrangement = window.isNarrow ? AnyLayout(VStackLayout()) : AnyLayout(HStackLayout())
arrangement {
    SearchField()
    OrderFilters()
}
```

A part that has nothing to remember, such as a banner, may come and go with an `if`.

## 5. Keep above a part what has to outlive it {#keep-above-a-part-what-has-to-outlive-it}

A supporting pane is made anew when it goes from beside the main content into a sheet, and a detail when another item is
opened. What was typed there stays only if the screen keeps it.

```swift
// Wrong: the draft is gone as soon as the pane becomes a sheet.
struct OwnDraftPane: View {
    @State private var draft = ""

    var body: some View { PantrixTextArea(text: $draft, label: String(localized: "Comment"), tagKey: "comment") }
}

// Right: the screen has the draft in its `@State`.
struct CommentPane: View {
    @Binding var draft: String

    var body: some View { PantrixTextArea(text: $draft, label: String(localized: "Comment"), tagKey: "comment") }
}
```

## 6. Do not keep an answer of the window {#do-not-keep-an-answer-of-the-window}

The answer is true for one moment. Kept in `@State` it is wrong after the first turn of the device.

```swift
// Wrong
OrderBoard(columns: columns)
    .onAppear { columns = window.byWidth(compact: 1, expanded: 3) }

// Right
OrderBoard(columns: window.byWidth(compact: 1, expanded: 3))
```

## 7. Take the measures of the page from the theme {#take-the-measures-of-the-page-from-the-theme}

The margin that suits a phone is too narrow on an iPad, and a line of text that runs across a large screen is hard to
read. The theme has a margin, a gutter and a widest content for each class.

```swift
// Wrong
ArticleText().padding(.horizontal, 20)

// Right
ArticleText()
    .maxContentWidth()
    .padding(.horizontal, theme.layout(for: window).margin)
```

## 8. Keep content off a fold that divides the window {#keep-content-off-a-fold-that-divides-the-window}

While an iPhone Duo is half open, what lies on the fold is hard to read and hard to press. Two halves of a view meet in
its middle, which need not be where the fold is. `PantrixTwoPane` parts its panes at the fold and leaves its strip
empty. For something to look at and its controls, `PantrixTabletopLayout` does the same.

```swift
// Wrong
HStack(spacing: 0) {
    OrderRows()
    OrderDetail()
}

// Right
PantrixTwoPane {
    OrderRows()
} second: {
    OrderDetail()
}
```

A fold that is opened flat divides nothing, and content may lie over it.

## 9. Stack no bars in a short window {#stack-no-bars-in-a-short-window}

An iPhone on its side is wide and only some 400 points tall. A bar at the top and one at the bottom leave little between
them. The main action goes up into the header there.

```swift
// Wrong
OrderRows()
    .safeAreaInset(edge: .top) { OrderHeader(hasPayButton: false) }
    .safeAreaInset(edge: .bottom) { PayBar() }

// Right
OrderRows()
    .safeAreaInset(edge: .top) { OrderHeader(hasPayButton: window.isShort) }
    .safeAreaInset(edge: .bottom) { if !window.isShort { PayBar() } }
```

## 10. Move what has no room, do not take it away {#move-what-has-no-room-do-not-take-it-away}

Whoever makes the window narrower still wants to export. What does not fit goes into a menu, a second line or a page of
its own. The bar of a `PantrixPageScaffold` does it by itself: an action there is no room for stands in the menu of the
bar, and in a narrow bar so does one without an icon.

```swift
// Wrong
HStack {
    ShareButton()
    if !window.isNarrow { ExportButton() }
}

// Right
PantrixPageScaffold(
    String(localized: "Orders"),
    actions: [
        PantrixPageAction(key: "share", label: String(localized: "Share"), icon: .share),
        PantrixPageAction(key: "export", label: String(localized: "Export"))
    ],
    onAction: run
) {
    OrderRows()
}
```

## 11. Leave the sides to the safe area {#leave-the-sides-to-the-safe-area}

The two sides of a window are seldom the same. The column for bars on the outer screen of an iPhone Duo stands at one
side only. The safe area knows each side. Let a ground reach the edge, and keep the content inside.

```swift
// Wrong
OrderRows()
    .padding(.horizontal, 60)
    .ignoresSafeArea()

// Right
OrderRows()
    .background { theme.colors.surface.ignoresSafeArea() }
```

## 12. Look at the text size too {#look-at-the-text-size-too}

The class says how much room there is, not how much text fits in it. At an accessibility size, two columns on a narrow
iPad window have room for little more than a word a line.

```swift
// Wrong
OrderBoard(columns: window.byWidth(compact: 1, medium: 2))

// Right
OrderBoard(columns: typeSize.isAccessibilitySize ? 1 : window.byWidth(compact: 1, medium: 2))
```

## 13. The rules in one table {#the-rules-in-one-table}

:::table
| Rule | Use | Instead of |
| :--- | :--- | :--- |
| 1. The window, not the device | `widthClass`, `isNarrow` | `userInterfaceIdiom`, `UIScreen.main` |
| 2. The class, not the size | `widthClass >= .expanded`, `byWidth` | `size.width >= 840` |
| 3. A component asks its room | `PantrixWindowReader` | `\.pantrixWindow` in a component |
| 4. One place for what is in both layouts | `AnyLayout`, a value that changes | The same content in two branches |
| 5. What must stay is kept above | `@Binding` from the screen | `@State` in a pane |
| 6. No kept answers | The environment, each time | `@State` filled in `onAppear` |
| 7. The measures of the theme | `layout(for:)`, `maxContentWidth()` | Numbers of your own |
| 8. Nothing on a fold that divides | `PantrixTwoPane`, `PantrixTabletopLayout` | `HStack` with two halves |
| 9. No stacked bars in a short window | `isShort` | A bar at the bottom of every window |
| 10. Move, do not take away | The menu of a bar | `if !window.isNarrow` round an action |
| 11. Each side its own safe area | `.ignoresSafeArea()` on a ground alone | One number for both sides |
| 12. The text size as well | `isAccessibilitySize` | The class alone |
:::

A preview for each kind of window shows quickly which rule a screen breaks. How a preview and a test are given a window
is in [section 11 of the adaptive guide](/docs/guides/adaptive).

## 14. What holds this {#verification}

No check of the library finds a broken rule in an app. `ResizeTests` holds the library's own side of rule 4: what stands
in its scaffolds, pages and panes keeps what it remembers while the window goes from the width of a phone to 1700 points
and back. A supporting pane is the exception, which is why rule 5 is there.

In the demo, the page Show and hide under Adaptive has a counter written both ways of rule 4, and the page Table has one
component in two rooms, as in rule 3: `Demo/PantrixDemo/Samples/Adaptive`.
