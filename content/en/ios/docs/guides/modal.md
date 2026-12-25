---
title: What opens over a screen
description: This guide is about what stands over a page for a while: a dialog, a sheet, a popover, a menu, a tooltip, a snackbar, and a layer an app draws itself. It says when to use which, where they are drawn, how they go together with SwiftUI's own sheet and fullScreenCover, how they close, what becomes of the keyboard and of VoiceOver meanwhile, and how all of it is tested.
---

## 1. The problem {#problem}

SwiftUI has `alert`, `sheet`, `popover` and `Menu`. They look like iOS, and an app with a design of its own soon wants
something they do not give:

- An `alert` holds a title, a message, buttons and text fields. A list of choices or a picture does not go in it.
- A `popover` is a sheet on an iPhone unless it is told otherwise.
- A layer an app draws in a `ZStack` ends where that view ends: the tab bar and a sheet that is open stand over it.
- Whoever draws a layer has to write the rest as well: the scrim, the way it comes and goes, Escape, keeping VoiceOver
  inside, taking the keyboard from the page and giving it back.

:::sketch modal
:::

## 2. Which one, and when {#which-one-and-when}

:::table
| Component | What it is for | The page under it | What closes it |
| :--- | :--- | :--- | :--- |
| `pantrixDialog` | A decision, or news that must not go unseen | Out of reach, under a scrim | Its buttons, the scrim, Escape |
| `pantrixSheet` | A short task of this screen: sorting, a field or two, details | Out of reach, under a scrim | The same, a drag, and the cross of a side sheet |
| `pantrixModal` | A layer the app draws: a search, a large picture | Out of reach, under a scrim | The scrim, Escape, and what the app puts in it |
| `pantrixCommandPalette` | Every command of the app, found by its name | Out of reach, under a scrim | The same |
| `PantrixPopover` | More about one thing, beside it | In view. The first press outside only closes | A press outside, Escape |
| `PantrixMenu` | The actions of one thing | In view. The first press outside only closes | A choice, a press outside, Escape |
| `PantrixTooltip` | The name of a control that shows only an icon | Goes on working | The next press, Escape, the pointer leaving |
| `PantrixSnackbarHost` | What the app has just done, with one action at most | Goes on working | Its time, its action, a swipe |
:::

- **Ask only where there is something to decide.** "Saved" is a snackbar. A dialog for it stops the person for nothing.
- **What can be undone needs no question.** Do it, and show a snackbar with "Undo".
- **What is wrong with the page stays on the page.** That is a `PantrixAlert` in the content, not a layer.
- **In a narrow window** a menu is a sheet from the bottom, unless `presentation` says otherwise. A popover stays a
  popover, and is a sheet with `presentation: .adaptive`. A sheet with `edge: .adaptive` fills a phone and stands at the
  side of a wider window.
- **SwiftUI's `sheet` and `fullScreenCover`** are for a screen of its own, with its own `NavigationStack`, and for what
  the system presents. Section 5 has both together.

## 3. Opening one {#opening-one}

Whether a layer is open is the app's state, handed over as a binding. A layer that belongs to the whole screen is a
modifier of the view it is opened from:

```swift
struct DeleteOrder: View {
    @State private var isAsking = false
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Delete"), variant: .outline, tagKey: "delete") { isAsking = true }
            .pantrixDialog(
                visible: $isAsking,
                title: String(localized: "Delete this order?"),
                message: String(localized: "It cannot be brought back."),
                tagKey: "delete"
            ) {
                PantrixButton(String(localized: "Cancel"), variant: .text, tagKey: "cancel") { isAsking = false }
                PantrixButton(String(localized: "Delete"), variant: .destructive, tagKey: "confirm") {
                    isAsking = false
                    delete(order)
                }
            }
    }
}
```

What stands beside a control is a view, with the control in it: `PantrixPopover`, `PantrixTooltip` and `PantrixMenu`,
which section 4 shows. A snackbar is not drawn but asked for, and answers how it left:

```swift
struct ArchiveButton: View {
    @Environment(\.pantrixSnackbars) private var snackbars
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Archive"), variant: .outline, tagKey: "archive") {
            order.isArchived = true
            Task {
                let result = await snackbars?.show(String(localized: "Archived"), actionLabel: String(localized: "Undo"))
                if result == .actionPerformed { order.isArchived = false }
            }
        }
    }
}
```

A `PantrixScaffold` that is given its `snackbars` puts the host over the page and the queue in the environment.

## 4. Where they are drawn {#where-they-are-drawn}

Each layer is a view of its own on the app's window, over everything that is there as it opens. It is not presented by
UIKit, and it is not another `UIWindow`. A snackbar is the exception: it stands in its host, which is part of the page.

- **Nothing on the page is over it.** Tab bars, navigation bars, `clipped()` and `zIndex` around the opener do not
  count.
- **The environment goes along.** The layer has the theme, the language, the tags' scope and the app's own objects of
  the view it was opened from. A dialog opened from a dark part of a light page is dark.
- **It can be used where its opener cannot.** A button that is disabled under it does not disable the layer.
- **It lives with its opener.** Closed by its binding, a layer leaves with the theme's motion. If the view that carries
  it is taken off the screen, the layer is gone at once.
- **`dismiss` is not its own.** SwiftUI's `@Environment(\.dismiss)` inside a layer is the page's, and closes the page.
  Set the binding instead.

So a layer hangs on a view that stays: the screen, not a row of a lazy list that can scroll away, and not a row of a
menu that leaves as it is chosen. The menu's row sets the state, and the dialog stands outside the menu (its second
button is left out here):

```swift
struct OrderMenu: View {
    @State private var isOpen = false
    @State private var isAsking = false

    var body: some View {
        PantrixMenu(visible: $isOpen, tagKey: "order") {
            PantrixIconButton(.moreHorizontal, accessibilityLabel: String(localized: "More"), tagKey: "more") {
                isOpen = true
            }
        } content: {
            PantrixMenuItem(String(localized: "Delete"), destructive: true, tagKey: "delete") { isAsking = true }
        }
        .pantrixDialog(visible: $isAsking, title: String(localized: "Delete this order?"), tagKey: "delete") {
            PantrixButton(String(localized: "Cancel"), variant: .text, tagKey: "cancel") { isAsking = false }
        }
    }
}
```

## 5. Together with SwiftUI's own sheets {#together-with-swiftui-s-own-sheets}

What opens later stands over what is there:

:::table
| What is open | What opens then | What is seen |
| :--- | :--- | :--- |
| A `sheet` of SwiftUI's | A Pantrix layer, from the sheet or from the page | The layer over the sheet, its scrim over the whole window |
| A Pantrix layer | A `sheet` of SwiftUI's or the share sheet | The system's sheet over the layer |
:::

SwiftUI hands the environment to its own sheets, so the theme and the language are there without a second
`PantrixTheme`. One thing is not: the library does not know that such a sheet is open. `PantrixModalLayer` tells it.

```swift
struct AddressButton: View {
    @State private var isPicking = false

    var body: some View {
        PantrixButton(String(localized: "Choose an address"), tagKey: "address") { isPicking = true }
            .sheet(isPresented: $isPicking) {
                PantrixModalLayer {
                    NavigationStack { AddressPage() }
                }
            }
    }
}
```

- With it, what stands under the sheet draws no focus ring, shows no tooltip, and reads `isUnderPantrixModal` as true. A
  page turns its own shortcuts off by that: [Keyboard shortcuts](/docs/guides/keyboard-shortcuts), section 9.
- Hang `sheet` on a view of the page, not on what a Pantrix layer holds. A layer's content stands in a controller that
  is in no other one, and presenting from there is not covered by any test.
- On an iPad a sheet is narrower than the window. `pantrixWindow` in it is still the window. What has to follow the
  sheet's own width is measured with a `PantrixWindowReader`: [Fitting the window](/docs/guides/adaptive).

## 6. Closing, and asking before it {#closing-and-asking-before-it}

A layer that can be dismissed sets its binding to `false`. What stands in it does only what its own action does: a
button that ends the layer sets the binding itself.

- `dismissible: false` turns the scrim, Escape, a drag and VoiceOver's own way out off, all at once. Then every way out
  is a control in the layer, one for "no" among them. For `pantrixModal` the two are apart: `dismissOnScrimClick` and
  `dismissOnBack`.
- To hear that a person closed a layer, give it a binding that says so in its `set`. There is no `onDismiss`.
- The same binding can say no. A sheet with something unsaved in it stays, and asks:

```swift
struct EditNote: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isEditing = false
    @State private var isAsking = false
    @State private var draft = ""
    @State private var saved = ""

    /// Closes the sheet where nothing is lost by it, and asks otherwise.
    private var isShown: Binding<Bool> {
        Binding {
            isEditing
        } set: { isShown in
            if isShown || draft == saved { isEditing = isShown } else { isAsking = true }
        }
    }

    var body: some View {
        PantrixButton(String(localized: "Edit the note"), tagKey: "edit") { isEditing = true }
            .pantrixSheet(visible: isShown, title: String(localized: "Note"), tagKey: "note") {
                VStack(alignment: .leading, spacing: theme.spacing.md) {
                    PantrixTextArea(text: $draft, label: String(localized: "Note"), tagKey: "note")
                    PantrixButton(String(localized: "Save"), tagKey: "save") {
                        saved = draft
                        isEditing = false
                    }
                }
                .padding(.horizontal, theme.spacing.lg)
            }
            .pantrixDialog(visible: $isAsking, title: String(localized: "Discard the changes?"), tagKey: "discard") {
                PantrixButton(String(localized: "Keep editing"), variant: .text, tagKey: "keep") { isAsking = false }
                PantrixButton(String(localized: "Discard"), variant: .destructive, tagKey: "discard") {
                    draft = saved
                    isAsking = false
                    isEditing = false
                }
            }
    }
}
```

A sheet that was dragged down and is kept goes back to its place. The dialog opens later and stands over the sheet. For
a page the same question goes with `swipeBackDisabled(_:)`, and for a sheet of SwiftUI's with
`interactiveDismissDisabled(_:)`.

## 7. The keyboard {#the-keyboard}

- As a layer opens, a field on the page puts its keyboard away. As it closes, the field has the focus again. A tooltip
  and a snackbar change nothing.
- No field in a dialog, a sheet or a modal takes the focus by itself. A `@FocusState` set by the app does it where the
  field is the whole layer.
- The content keeps clear of the keyboard. A sheet that is half open opens fully as something in it is typed in.
- Escape, or `⌘.` on an iPad, closes the topmost layer. In a menu and in a select's list the arrows walk the rows.
- What puts the keyboard away inside a layer is in [Putting the keyboard away](/docs/guides/keyboard-dismissal), section 8.

## 8. VoiceOver {#voiceover}

- **It is kept inside.** VoiceOver moves into the layer as it opens and does not reach the page. That holds for popovers
  and menus too.
- **It hears a name.** The `title` is the layer's name and a heading. A `pantrixModal` has no title, and takes its name
  from `paneTitle`.
- **There is a way out.** The scrim is one "Close" button, read after the content. A popover and a menu have no scrim:
  the escape gesture, two fingers drawn as a Z, closes them, and it closes the others too.
- **The order is the one it is written in.** Write "Cancel" before "Delete".
- **A tooltip is not read.** The control has to say the same words in its `accessibilityLabel`.
- **After it.** VoiceOver goes back to what it stood on as the layer opened, which is the button that opened it. If the
  button is gone by then, it starts at the top of the screen.

## 9. One over another {#one-over-another}

- **The topmost first.** Escape and a press outside close the layer on top. A menu opened in a dialog closes before the
  dialog does.
- **Each knows whether something is over it.** `isUnderPantrixModal` is false in the topmost layer, and true below it.
- **A snackbar stands under the layers.** Its host belongs to the page, and a dialog's scrim covers it. Close the layer
  first and show the snackbar then. What is wrong inside the layer is said inside it, by a field's error or a
  `PantrixAlert`.
- **One tooltip at a time.** A new one takes the one before away, and so does a hint of the app's own that says it came
  up with `pantrixTransient`.
- **Two levels are enough.** A menu in a dialog, or a question over a sheet. A third layer means that the second should
  have been a page.

## 10. A layer of the app's own {#a-layer-of-the-app-s-own}

`pantrixModal` is what the dialog and the palette stand on. It brings the scrim, the motion, the closing, the keyboard
and VoiceOver, and draws nothing round the content: the fill, the corners and the width are the app's.

```swift
struct PageSearch: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isSearching = false

    var body: some View {
        PantrixButton(String(localized: "Search"), variant: .outline, tagKey: "search") { isSearching = true }
            .pantrixModal(
                visible: $isSearching,
                position: .top,
                paneTitle: String(localized: "Search"),
                tagKey: "search"
            ) {
                PantrixSurface(shape: theme.shapes.lg, elevation: 8) {
                    SearchPanel { isSearching = false }
                }
                .frame(maxWidth: 560)
            }
    }
}
```

- `position: .top` keeps the search field where it is while the results under it grow and shrink. `.center` is the
  dialog's place.
- `margin` is the room between the content and the window's safe area, the theme's `xl` unless given. It is part of the
  scrim: a press in it closes the modal.
- `margin: EdgeInsets()`, content that fills itself, and `scrimColor: theme.colors.background` make it a page on a
  phone.
- The content is as tall as it wants to be. What can get longer than the window, with large type or in a phone held
  sideways, goes in a `ScrollView`.
- Where a fold divides the window, a layer keeps to one half of it. The [Fitting the window](/docs/guides/adaptive) guide has the rules.

Where the app presents a layer itself, in a `fullScreenCover` or in a `ZStack` over everything, its content goes in a
`PantrixModalLayer`. That says only that it is there: the scrim, Escape and the rest are the app's then.

## 11. Testing {#testing}

A layer is found by its tag, wherever it was opened from:

:::table
| Tag | What it is |
| :--- | :--- |
| `Dialog_delete`, `Sheet_note`, `Modal_search`, `Popover_…` | The layer with that `tagKey` |
| `SheetClose_note` | The cross of a side sheet |
| `Menu_order.MenuItem_delete` | A row, named inside its menu |
| `Snackbar_…`, `SnackbarAction_…`, `SnackbarClose_…` | A snackbar, its action and its cross |
:::

```swift
import XCTest

@MainActor
final class DeleteOrderTests: XCTestCase {
    func testAnOrderStaysUntilItsDeletionIsConfirmed() {
        let app = XCUIApplication()
        app.launch()
        let dialog = app.descendants(matching: .any)["Dialog_delete"]
        app.buttons["Button_delete"].tap()
        XCTAssertTrue(dialog.waitForExistence(timeout: 5))
        app.typeKey(".", modifierFlags: .command)
        XCTAssertTrue(dialog.waitForNonExistence(timeout: 5))
        app.buttons["Button_delete"].tap()
        app.buttons["Button_confirm"].tap()
        XCTAssertTrue(dialog.waitForNonExistence(timeout: 5))
    }
}
```

- Wait for a layer to come and to go: it does both with a motion.
- XCUITest does not deliver Escape. `⌘.` does what Escape does.
- The scrim is a button with the theme's word for closing, "Close" in English.
- How a layer was closed is in the analytics. `PantrixRecordingAnalytics` keeps the events, and
  `events(of: "Dialog").last?.props["via"]` is `scrim` or `back`. `back` is Escape, `⌘.` and VoiceOver's gesture. A
  sheet has `drag` and `close` as well. The event says that a person asked: a binding that keeps the layer open does not
  take it back.

## 12. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| A dialog, a modal, a sheet, a menu, a popover and a palette open, answer and go, with their events | `OverlayTests` |
| The keyboard comes back to a field once a dialog goes, and not once a select does | `OverlayTests` |
| Which half of a fold a layer takes, on which side a popover stands, when a dragged sheet closes, the queue of snackbars | `OverlayLogicTests` |
| What is under a modal knows it, and one hint takes away the other | `InteractionTests` |
| `⌘.` closes a dialog, a sheet and a menu | `KeyTests` (`UITests`) |
| A sheet is pulled down, and a half open one is opened by its content | `TouchTests` (`UITests`) |
| A dialog opens over a `sheet` of SwiftUI's own | `TouchTests` (`UITests`) |
| VoiceOver reads a dialog alone, with its way out at the end, and goes back to where it stood | `VoiceOverTests` (`UITests`) |
| How each looks, in the light and the dark theme | `ScreenshotTests` |
:::

The demo has a page for each component in its Overlays
section. "Your own layer" on the Building blocks page is a `fullScreenCover` whose content stands in a
`PantrixModalLayer`, and "In a dialog" on the Menu page a menu over a dialog.
