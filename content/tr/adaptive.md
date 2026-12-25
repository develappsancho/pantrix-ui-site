---
title: Uyarlanabilir arayüz
description: Bir Pantrix ekranının her pencereye, katlanan bir cihazınkine de nasıl uyduğu.
---

## Uyarlanabilir sayfanın kodu {#code}

Sayfanın kodu, bölümlerinin gösterdiği gibi.

### Koddaki pencere {#window}

```kotlin
val window = PantrixTheme.window

window.widthClass              // Compact … ExtraLarge
window.heightClass             // Compact, Medium, Expanded
window.posture.isBook          // yarı açık, menteşe dik
window.posture.isTabletop      // yarı açık, menteşe yatay
window.paneCount()             // yan yana 1, 2 ya da 3

PantrixTheme.layout.margin     // 16, 24 ya da 32dp
PantrixTheme.layout.gutter     // 16 ya da 24dp

val columns = window.byWidth(compact = 2, medium = 4)
val panes = window.byPosture(flat = 1, book = 2)
if (window.widthClass >= WindowWidthClass.Expanded) DetailPane()
```

### İskelet {#scaffold}

```kotlin
PantrixScaffold(navigation = { placement, insets ->
    when (placement) {
        ScaffoldNavigationPlacement.Bottom -> PantrixNavigationBar(items, selected, onSelect, insets = insets)
        else -> PantrixNavigationRail(items, selected, onSelect, insets = insets)
    }
}) { padding -> Content(Modifier.padding(padding)) }
```

### Liste ve ayrıntı {#list-detail}

```kotlin
val inbox = rememberListDetailState()
PantrixListDetailScaffold(
    state = inbox,
    list = { Messages(onOpen = { id -> inbox.select(id) }) },
    detail = { id -> Message(id) },
    extra = { id -> History(id) },
    resizable = true
)
```

### Destek bölmesi {#supporting}

```kotlin
val comments = rememberSupportingPaneState()
PantrixSupportingPaneScaffold(
    state = comments,
    main = { Document(onComments = { comments.show() }) },
    supporting = { Comments() },
    supportingTitle = stringResource(Res.string.comments),
    presentation = SupportingPanePresentation.Sheet
)
```

### Masa duruşu {#tabletop}

```kotlin
PantrixTabletopLayout(
    content = { Video(player) },
    controls = { PlayerControls(player, large = arrangement == TabletopArrangement.Tabletop) },
    flatControls = TabletopControls.Overlay
)
```

### Sütunlar {#columns}

```kotlin
val layout = PantrixTheme.layout
Row(Modifier.maxContentWidth(), horizontalArrangement = Arrangement.spacedBy(layout.gutter)) {
    Article(Modifier.width(layout.spanWidth(maxWidth, span = 8)))
    Related(Modifier.width(layout.spanWidth(maxWidth, span = 4)))
}
```

### Bileşenin kendi yeri {#own-box}

```kotlin
BoxWithPantrixWindow(modifier) { box ->
    if (box.isNarrow) OrderList(orders)
    else OrderGrid(orders, showDate = box.widthClass >= WindowWidthClass.Expanded)
}
```

### Kendi başına bir pencere {#frame}

```kotlin
val book = PantrixWindow(
    DpSize(951.dp, 669.dp),
    posture = WindowPosture(listOf(WindowFold(
        bounds = hinge, orientation = FoldOrientation.Vertical,
        isHalfOpened = true, isSeparating = true,
        isOccluding = false, clearance = strip
    )))
)
PantrixWindowFrame(book, Modifier.size(951.dp, 669.dp)) { InboxScreen() }
```

## Sayfanın kodu Swift'te {#swift}

Aynı kod, SwiftUI ile yazılan bir uygulama için.

### Koddaki pencere, Swift'te {#window-swift}

```swift
@Environment(\.pantrixTheme) private var theme
@Environment(\.pantrixWindow) private var window

window.widthClass                 // .compact … .extraLarge
window.heightClass                // .compact, .medium, .expanded
window.posture.isBook             // yarı açık, menteşe dik
window.posture.isTabletop         // yarı açık, menteşe yatay
window.paneCount()                // yan yana 1, 2 ya da 3

theme.layout(for: window).margin  // 16, 24 ya da 32 punto
theme.layout(for: window).gutter  // 16 ya da 24 punto

let columns = window.byWidth(compact: 2, medium: 4)
let panes = window.byPosture(flat: 1, book: 2)
if window.widthClass >= .expanded { DetailPane() }
```

### İskelet, Swift'te {#scaffold-swift}

```swift
PantrixScaffold {
    Content()
} navigation: { placement in
    switch placement {
    case .bottom: PantrixNavigationBar(items: items, selected: $selected)
    case .start: PantrixNavigationRail(items: items, selected: $selected)
    case .verticalBar: PantrixNavigationBar(items: items, selected: $selected, orientation: .vertical)
    }
}
```

### Liste ve ayrıntı, Swift'te {#list-detail-swift}

```swift
@State private var inbox = PantrixListDetailState()

PantrixListDetailScaffold(state: inbox, resizable: true, tagKey: "inbox") { _ in
    Messages(onOpen: { inbox.select($0) })
} detail: { id, scaffold in
    Message(id: id, onBack: scaffold.isSinglePane ? { inbox.back() } : nil)
} extra: { id, _ in
    History(id: id)
}
```

### Destek bölmesi, Swift'te {#supporting-swift}

```swift
@State private var comments = PantrixSupportingPaneState()

PantrixSupportingPaneScaffold(
    state: comments,
    supportingTitle: String(localized: "Comments"),
    presentation: .sheet
) { _ in
    Document(onComments: { comments.show() })
} supporting: { _ in
    Comments()
}
```

### Masa duruşu, Swift'te {#tabletop-swift}

```swift
PantrixTabletopLayout(flatControls: .overlay) { _ in
    Video(player: player)
} controls: { arrangement in
    PlayerControls(player: player, isLarge: arrangement == .tabletop)
}
```

### Sütunlar, Swift'te {#columns-swift}

```swift
let layout = theme.layout(for: window)
let room = window.size.width - 2 * layout.margin
HStack(spacing: layout.gutter) {
    Article().frame(width: layout.spanWidth(available: room, span: 8))
    Related().frame(width: layout.spanWidth(available: room, span: 4))
}
.maxContentWidth()
```

### Bileşenin kendi yeri, Swift'te {#own-box-swift}

```swift
PantrixWindowReader { room in
    if room.isNarrow {
        OrderList(orders: orders)
    } else {
        OrderGrid(orders: orders, showsDate: room.widthClass >= .expanded)
    }
}
```

### Kendi başına bir pencere, Swift'te {#frame-swift}

```swift
let book = PantrixWindow(
    size: CGSize(width: 951, height: 669),
    posture: PantrixWindowPosture(folds: [
        PantrixWindowFold(
            bounds: hinge, orientation: .vertical,
            isHalfOpened: true, isSeparating: true,
            isOccluding: false, clearance: strip
        )
    ])
)
PantrixWindowFrame(book) { InboxScreen().frame(width: 951, height: 669) }
```
