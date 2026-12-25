---
title: The system’s bars
description: iOS draws over every app: the clock and the battery at the top, a line at the foot, and on some devices more. An app draws beneath all of it, to the edges of the screen, and has to do two things right. What is read and pressed stays clear of the system's parts, and the system's text can be read on what the app draws there. This guide says which of it the library does by itself, and what an app does.
---

`PantrixStatusBar` is something else: a component, the strip at the foot of a work window.

## 1. What the system draws {#what-the-system-draws}

:::table
| Part | Where | Who keeps clear of it |
| :--- | :--- | :--- |
| Status bar | At the top; at the top of the column on an iPhone Duo's outer screen | The safe area |
| The camera | At the top, and at one side of a phone on its side | The safe area |
| Home indicator | At the foot of a device without a home button | The safe area |
| Keyboard | From the foot, over the app's own bottom bar | The safe area |
| The buttons of a window | In the upper leading corner of an iPad window that does not fill the screen, from iOS 26 on | The components in section 7 |
| The column for bars | Along one side of an iPhone Duo's outer screen, from iOS 27.1 on | The safe area, and `PantrixScaffold` |
:::

The safe area answers "what must not be covered". It says nothing of colour. That is the other half of this guide.

:::sketch system-bars
:::

## 2. Light and dark {#light-and-dark}

The status bar's text is black or white. It follows the **appearance of the window**, and not what is drawn under it.
The keyboard and the system's own sheets follow it too.

With SwiftUI alone this shows as soon as an app has a dark mode switch of its own. The app turns its colours dark, the
window is still light, and the clock is black on a dark ground.

The outermost `PantrixTheme` tells the window. Give it the choice of the person as `darkTheme`:

```swift
@main
struct ShopApp: App {
    @AppStorage("appearance") private var appearance = Appearance.system

    var body: some Scene {
        WindowGroup {
            PantrixTheme(darkTheme: appearance.isDark) { AppFrame() }
        }
    }
}

enum Appearance: String, CaseIterable {
    case system, light, dark

    /// Nil leaves the choice to the device.
    var isDark: Bool? {
        switch self {
        case .system: nil
        case .light: false
        case .dark: true
        }
    }
}
```

:::table
| The outermost theme | The app's colours | Status bar, keyboard, system sheets |
| :--- | :--- | :--- |
| No `darkTheme` | As the device is | As the device is |
| `darkTheme: true` or `false` | Dark or light | The same |
| `darkTheme:` with `followSystemBars: false` | Dark or light | As the device is, or as the app says around the theme |
| `colors: .dark` alone | Dark | Dark |
| A preset that is always dark, alone | Dark | As the device is: the clock cannot be read |
:::

- The last row is the trap. A preset whose colours are dark in both appearances makes a dark theme, but it does not tell
  the window. Give `darkTheme: true` with it.
- A theme inside another leaves the window alone. A dark card on a light screen changes nothing in the status bar.

## 3. A coloured bar at the top {#a-coloured-bar-at-the-top}

The fill of a `PantrixTopBar` runs behind the status bar, so the clock stands on that fill. Which fills it can be read
on follows from the rule above: light ones in a light theme, and dark ones in a dark theme. In Pantrix's own colours:

:::table
| Fill of the bar | In a light theme | In a dark theme |
| :--- | :--- | :--- |
| `surface`, which is the default, or `background` | Light: reads | Dark: reads |
| A role's soft fill, `primary.container` | Light: reads | Dark: reads |
| A role's strong fill, `primary.color` | Dark: black text on a strong colour | Light: white text on a pale colour |
| A brand colour that is dark in both | Black text on a dark colour | Dark: reads |
:::

Take the soft fill of a role for a bar in the brand's colour. The bar writes its title in the colour that goes with it:

```swift
PantrixTopBar(
    String(localized: "Orders"),
    colors: PantrixTopBarColors(container: theme.colors.primary.container)
)
```

An app whose bar is dark in both themes, a navy one, sets the window's appearance itself. It takes that from the theme
and gives it **around** the theme:

```swift
@main
struct HarbourApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme(darkTheme: false, followSystemBars: false) { AppFrame() }
                // White text in the status bar over the navy bar.
                .preferredColorScheme(.dark)
        }
    }
}
```

- The app's own colours stay light: `darkTheme: false` says so to the theme.
- The keyboard and the system's sheets are dark as well. They follow the same setting, and there is no other for the
  status bar alone.
- `.preferredColorScheme` on a screen inside the theme does nothing. The outermost theme writes that preference itself,
  with nil where it has nothing to say, and SwiftUI takes the outer one.

## 4. Fills behind the bars {#fills-behind-the-bars}

The components with a place at an edge fill it by themselves. A top bar's fill runs behind the status bar, a navigation
bar's behind the home indicator, a rail's and a sidebar's behind both, and the `containerColor` of a `PantrixScaffold`
behind everything. What they hold stays in the safe area.

For a bar of your own, how the fill is written decides whether it reaches the edge:

:::table
| Fill | Behind the system's bars |
| :--- | :--- |
| `.background(theme.colors.surface)` | Yes: a colour runs into the safe area it touches |
| `.background(theme.colors.surface, in: shape)` | No: a shape is as large as the view |
| `.background { SomeView() }` | No, unless the view has `.ignoresSafeArea()` |
| `PantrixSurface` | No: it is clipped to its shape |
:::

```swift
struct PayBar: View {
    @Environment(\.pantrixTheme) private var theme
    let total: String

    var body: some View {
        HStack {
            PantrixText(total, style: theme.typography.title)
            Spacer()
            PantrixButton(String(localized: "Pay"), tagKey: "pay") { pay() }
        }
        .padding(theme.spacing.lg)
        // A colour: it runs on behind the home indicator.
        .background(theme.colors.surface)
        .overlay(alignment: .top) { PantrixDivider() }
    }
}
```

In the `bottomBar` of a scaffold, or in `.safeAreaInset(edge: .bottom)` on a page, the bar stands at the foot, and the
page ends above it. More on that is in [the scroll padding guide](/docs/guides/scroll-padding).

## 5. A screen without a top bar {#a-screen-without-a-top-bar}

A page with its title in the content, a chat, a feed: nothing stands behind the status bar, and rows scroll beneath the
clock. Put a fill there that has no height of its own:

```swift
ScrollView {
    LazyVStack { ForEach(messages) { MessageRow(message: $0) } }
}
.overlay(alignment: .top) {
    // It begins at the safe area's edge and runs up from there.
    Color.clear.frame(height: 0).background(theme.colors.background, ignoresSafeAreaEdges: .top)
}
```

`titlePlacement: .content` on a page is such a screen, and `.adaptive` is one from 840 points on.

## 6. Full-screen content {#full-screen-content}

A photo, a film, a map. The picture ignores the safe area and what is pressed does not:

```swift
struct PhotoScreen: View {
    @Environment(\.dismiss) private var dismiss
    @State private var isBare = false

    var body: some View {
        ZStack(alignment: .topLeading) {
            Color.black.ignoresSafeArea()
            Image(decorative: "Harbour").resizable().scaledToFit()
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .ignoresSafeArea()
                .onTapGesture { isBare.toggle() }
            if !isBare {
                // In the safe area: clear of the clock and the camera.
                PantrixIconButton(
                    .close,
                    accessibilityLabel: String(localized: "Close"),
                    colors: PantrixButtonColors(container: .clear, content: .white),
                    tagKey: "close_photo"
                ) {
                    dismiss()
                }
            }
        }
        .statusBarHidden(isBare)
        .persistentSystemOverlays(isBare ? .hidden : .automatic)
        .preferredColorScheme(.dark)
    }
}
```

- Show it with `.fullScreenCover`. In a scaffold the app's bars are in the safe area too: a picture that ignores it runs
  beneath the navigation bar, and the bar stays.
- In a cover `preferredColorScheme` is the cover's own, so the clock is white over the black ground and the app's window
  is left as it is.
- `persistentSystemOverlays(.hidden)` asks iOS to put the home indicator away. iOS decides when it comes back.
- Hide the status bar only while a person looks at a picture. The safe area still keeps clear of the camera without it.

## 7. The buttons of an iPad window {#the-buttons-of-an-ipad-window}

An app on an iPad can stand in a window. The buttons that close and resize it lie over the app's upper leading corner,
where a bar has its way back. `PantrixTopBar`, the rail, the sidebar, the top bar of `PantrixShowcaseScaffold`, the
title of a sheet and the command palette move aside for them. In a window that fills the screen they keep all their
room.

A bar of your own in that corner does the same with SwiftUI's `containerCornerInsets` of a `GeometryProxy`, from iOS 26
on. Or put it in the `title` slot of a `PantrixTopBar`, and the bar does it.

## 8. The column of an iPhone Duo {#the-column-of-an-iphone-duo}

On the outer screen iOS keeps a column along one side. The status bar is at its top, and there is none over the content.
`PantrixScaffold` puts the navigation at the column's foot and the buttons of the top bar under the clock; the app draws
an upright bar for `.verticalBar`. The code is in [the usage guide](/docs/guides/adaptive-usage), and what the window says of
the column in [the adaptive guide](/docs/guides/adaptive).

## 9. Sheets and dialogs {#sheets-and-dialogs}

Pantrix's overlays stand on the app's own window. The status bar over them is the app's, light or dark as section 2
says.

:::table
| Sheet | At the top | At the foot |
| :--- | :--- | :--- |
| `pantrixSheet` | Under the status bar; a strip of the page stays in view over the tallest one | Its fill runs behind the home indicator; what it holds ends above it and above the keyboard |
| `fullScreen: true` | As tall as the window under the status bar | The same |
| `fullScreen: true, coverStatusBar: true` | Its fill runs behind the status bar; its handle and its title stay below | The same |
| `edge: .end` or `.start` | Its fill runs behind the status bar; its title stays below | The same |
:::

- Nothing is written in the content for any of this.
- `statusBarHidden` and `persistentSystemOverlays` inside a Pantrix sheet do not reach the window. Put them on the
  screen that opens it.
- The system's own `.sheet` and `.fullScreenCover` take the theme along, and follow the appearance of the window.

## 10. Pitfalls {#pitfalls}

- **A number for the status bar.** 20, 44, 47, 59 and 62 points have all been the room at the top of an iPhone, and on
  an iPhone Duo there may be none over the content. Read `safeAreaInsets` where a number is needed.
- **`ignoresSafeArea()` on a whole screen.** It is meant for a colour or a picture. On the screen it puts the title
  under the clock and the last row behind the home indicator. Give it to the background alone.
- **A bar in a `PantrixSurface`.** It ends above the home indicator, and the page shows in the strip under it. Give the
  bar a colour as its background.
- **Two themes at the root.** Only the outermost one tells the window. `darkTheme` on a second theme inside changes the
  colours and leaves the clock.

## 11. Trying and testing it {#trying-and-testing-it}

The four cases to look at are the app light and dark on a device that is light and dark:

```bash
xcrun simctl ui booted appearance dark
xcrun simctl ui booted appearance light
```

Then look at the app on its side, at a screen without a top bar scrolled halfway, at a field with its keyboard open, and
on an iPad in a small window.

- **A preview** with `PantrixPreviewTheme(dark:)` shows the app's colours in both. For the clock on them, look at the
  simulator.
- **Where the edges are** can be stood in for anywhere with `.safeAreaPadding(.top, 47)`: a fill that runs behind the
  status bar runs into it, and what is to stay clear stays below.
- **A UI test** cannot read the colour of the clock. It can compare a frame with another, as in
  [the scroll padding guide](/docs/guides/scroll-padding).

## 12. What holds this {#verification}

- `ThemeTests`: a theme that is told to be dark is dark on a light device, and so is the colour scheme inside it.
- `ContainerLogicTests`: a bar gives way to the buttons of a window, and not to a rounded corner.
- `ContainerTests`: on the outer screen of an iPhone Duo the navigation and the buttons of the bar stand in the column.
- `OverlayLogicTests`: a modal keeps clear of the edges it does not stand at.
- `ThemeTests`: the window the system draws its bars in is as dark as a theme that was told, and as the device
  otherwise.
- `ScreenshotTests`: scaffolds and pages with a safe area at both ends, light and dark.

No test reads the status bar or the keyboard themselves: that they follow the window is looked at on a device or in the
simulator. In the demo, "The window's safe area" on the page "Scaffold", "The room the bar keeps clear" on "Top Bar",
and "The dark the reader chose" on "Nested theme" show the parts of this guide.
