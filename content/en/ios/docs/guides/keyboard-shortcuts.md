---
title: Keyboard shortcuts
description: This guide is about an attached keyboard: the one of an iPad, or one that is connected to an iPhone. It says how a screen hears a shortcut, how the shortcuts of a whole app are kept in one list, how they are shown, which component has the keys at a time, and what becomes of a shortcut while somebody types or while a dialog is open.
---

## 1. The problem {#problem}

SwiftUI has two ways to hear a key, and each leaves something out:

- `keyboardShortcut(_:modifiers:)` belongs to a control. A shortcut with no button of its own needs one that is drawn
  nowhere, is not read by VoiceOver and takes no press.
- `onKeyPress` hears a key only while the view has the focus. On a touch screen a press on a button gives it no focus,
  so on most screens nothing has it.
- Two views can bind the same keys. SwiftUI runs the first one it finds and says nothing about the other.
- The keys are written by hand in a menu, a tooltip and a help page, and are changed in one of them alone.
- A page's shortcut goes on being bound while a dialog asks something over it.

:::sketch keyboard-shortcuts
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| Name | What it does |
| :--- | :--- |
| `PantrixShortcut` | A key and what is held with it: Command, Shift, Option |
| `PantrixShortcut(character:)` | A character that is typed, whichever key has it: `?` |
| `onShortcut(_:title:enabled:onTrigger:)` | Runs something as the keys are pressed, wherever the focus is |
| `commandShortcuts(_:onRun:)` | Does that for every `PantrixCommand` of a list that has a shortcut |
| `pantrixCommandPalette(…)` | Lists the same commands, finds them by their names and runs them |
| `PantrixKeycaps` | Draws a shortcut as the caps of its keys |
| `written()`, `keys()` | The shortcut as text, `⇧⌘K`, and key by key |
| `isPressed(by:)` | Whether a press that `onKeyPress` heard is the shortcut |
:::

`PantrixShortcut` and `onShortcut` are in `PantrixFoundation`, the commands and the caps in `PantrixComponents`.

## 3. A screen's shortcut {#a-screen-s-shortcut}

```swift
struct NotePage: View {
    private static let saveKeys = PantrixShortcut("s", command: true)

    @State private var note = ""

    var body: some View {
        PantrixTextArea(text: $note, label: String(localized: "Note"), tagKey: "note")
            .onShortcut(Self.saveKeys, title: String(localized: "Save the note")) {
                save(note)
            }
    }
}
```

- **While the view is on the screen.** The shortcut comes and goes with the view it is written on. One that belongs to a
  page goes on the page, and one of the whole app on its root.
- **Wherever the focus is.** It is heard with nothing in focus, and while somebody types in a field.
- **`title` is for the system's list.** iOS lists the shortcuts of a screen to somebody who holds Command down. Without
  a title the list has no name for this one.
- **`enabled: false` takes it away.** The keys are bound to nothing then, and the list does not have them.
- **Under a layer it waits.** A dialog, a sheet or a menu takes the keys while it is open: section 9.

**A mark that stands on another key of each keyboard** is bound by the character that is typed. `?` is Shift and `/` on an
English keyboard, and Shift and `*` on a Turkish one: `PantrixShortcut("/", shift: true)` would be another key there.

```swift
.onShortcut(PantrixShortcut(character: "?")) { hasHelp.toggle() }
```

- **Where nothing takes it.** A field that has the focus writes the mark, and the shortcut does not run. A list that is
  walked by what is typed walks, and a view whose own `onKeyPress` gives `.handled` has the key alone.
- **The inner one runs**, of two views with the same character. The system's list has neither.

## 4. The shortcuts of an app {#the-shortcuts-of-an-app}

An app with more than a few shortcuts keeps them in one list of commands. The palette shows the list, the keyboard runs
it, and the two cannot come apart:

```swift
struct OrdersRoot: View {
    @State private var isOpen = false

    private var commands: [PantrixCommand] {
        [
            PantrixCommand(
                key: "new_order",
                label: String(localized: "New order"),
                icon: .plus,
                shortcut: PantrixShortcut("n", command: true, shift: true)
            ),
            PantrixCommand(
                key: "search",
                label: String(localized: "Search the orders"),
                icon: .search,
                shortcut: PantrixShortcut("f", command: true)
            )
        ]
    }

    var body: some View {
        OrdersPage()
            .onShortcut(PantrixShortcut("k", command: true), title: String(localized: "Commands")) { isOpen = true }
            .commandShortcuts(commands) { run($0.key) }
            .pantrixCommandPalette(visible: $isOpen, commands: commands, tagKey: "app") { command in
                isOpen = false
                run(command.key)
            }
    }
}
```

- A command's `label` is the `title` iOS lists.
- A command with `enabled: false` is not heard. The palette lists it, faint, and the arrows pass it by.
- Choosing a command does not close the palette: `onRun` does.
- In the palette the arrows move the highlight, Page Up and Page Down move it by five, return runs the command, and
  Escape closes the palette. The search field keeps the focus all the while.

## 5. Showing the keys {#showing-the-keys}

A shortcut nobody sees is not used. `written()` gives it as Apple writes it: Option, Shift, Command, then the key.

:::table
| Shortcut | `written()` |
| :--- | :--- |
| `PantrixShortcut("k", command: true)` | `⌘K` |
| `PantrixShortcut("k", command: true, shift: true, alt: true)` | `⌥⇧⌘K` |
| `PantrixShortcut(.return, command: true)` | `⌘↩` |
| `PantrixShortcut(.escape)` | `⎋` |
:::

`PantrixKeycaps` draws each key on a cap: `.medium` for a list of shortcuts, `.small` for the end of a row or a tooltip.

```swift
struct ShortcutList: View {
    @Environment(\.pantrixTheme) private var theme
    let commands: [PantrixCommand]

    var body: some View {
        VStack(alignment: .leading, spacing: theme.spacing.sm) {
            ForEach(commands) { command in
                if let shortcut = command.shortcut {
                    HStack(spacing: theme.spacing.md) {
                        PantrixText(command.label).frame(maxWidth: .infinity, alignment: .leading)
                        PantrixKeycaps(shortcut: shortcut)
                    }
                }
            }
        }
    }
}
```

A row of a menu takes the shortcut as text. It shows the keys and binds nothing: that stays with `onShortcut`.

```swift
PantrixMenuItem(
    String(localized: "Rename"),
    shortcut: PantrixShortcut("r", command: true, shift: true).written(),
    tagKey: "rename"
) {
    rename()
}
```

- VoiceOver hears the caps as one text, `⇧⌘K`, and not key by key. A row of the palette says its shortcut as its value.
- A menu that is a sheet, as it is on an iPhone held upright, leaves the shortcuts out.
- The library does not say whether a keyboard is attached. On an iPhone, keep a list of shortcuts behind a button.

## 6. The list under Command, and the menu bar {#the-list-under-command-and-the-menu-bar}

iOS draws the list itself while Command is held: the shortcuts of `onShortcut` and `commandShortcuts`, by their titles.
The app draws nothing for it.

`onShortcut` belongs to a view, not to the menus of the app. A command that is to be found in the menu bar of an iPad
(iPadOS 26 and later) is written with SwiftUI's own `commands`, on the scene:

```swift
@main
struct ShopApp: App {
    @State private var orders = OrderStore()

    var body: some Scene {
        WindowGroup {
            PantrixTheme { ShopRoot().environment(orders) }
        }
        .commands {
            CommandMenu(String(localized: "Orders")) {
                Button(String(localized: "Refresh")) { orders.refresh() }
                    .keyboardShortcut("r", modifiers: .command)
            }
        }
    }
}
```

Bind each shortcut in one of the two places. SwiftUI looks in the screen's views first and in the scene's commands after
them, so of the same keys in both, the menu's do not run while the view is on the screen.

## 7. Which component has the keys {#which-component-has-the-keys}

Letters, arrows and return go to what has the focus. On iOS that is less often than a person who comes from a Mac
expects:

:::table
| Component | How it comes to have the keys | What it does with them |
| :--- | :--- | :--- |
| A text field | A press, Tab, or a `@FocusState` | Takes the letters. Tab goes to the next field |
| An open menu, or the list of a select | By opening | Up, Down, Home and End walk the rows, return and Space choose |
| The command palette | By opening: its field has the focus | Section 4 |
| A calendar, a time picker, a tree, a chart, a graph | A press in it, or Tab | The arrows walk it. The calendar turns a month with Page Up and Page Down |
| The rows of a `PantrixDataTable`, the lines of a `PantrixCodeBlock` or a `PantrixDiffView`, while there are more than are in view | Tab | The arrows scroll them, Page Up and Page Down by what is in view, Home and End to the first row and the last |
| `PantrixCodeEditor` | A press | An editor's own shortcuts: section 8 |
| Buttons, tabs, radio groups, segments, and the destinations of a bar, a rail and a sidebar | Only with Full Keyboard Access, a setting of iOS | Space presses. The arrows go through a group, and Home and End to its first and last |
:::

- A chart takes the keys from a pointer's click. A finger on it shows a value and leaves the focus where it is.
- The library draws a ring round what has the keyboard's focus, in the theme's `focusRing` colour. What a press gave the
  keys to shows its ring from the first key on.
- A key that only one view should hear is not for `onShortcut`. `onKeyPress` hears it, and `isPressed(by:)` says whether
  the press is the shortcut, with nothing else held:

```swift
struct OrderRow: View {
    private static let archiveKeys = PantrixShortcut(.delete, command: true)

    @Environment(\.pantrixTheme) private var theme
    @FocusState private var isFocused: Bool
    let order: Order

    var body: some View {
        PantrixText(order.title)
            .focusable(interactions: .edit)
            .focused($isFocused)
            .focusEffectDisabled()
            .focusRing(
                isFocused,
                shape: theme.shapes.sm,
                color: theme.colors.focusRing,
                width: theme.platform.focusRingWidth
            )
            .onKeyPress(phases: .down) { press in
                guard Self.archiveKeys.isPressed(by: press) else { return .ignored }
                archive(order)
                return .handled
            }
    }
}
```

`onPaste(enabled:perform:)` does this for `⌘V`: the [The clipboard](/docs/guides/clipboard) guide has it.

## 8. While somebody types {#while-somebody-types}

- **A shortcut with Command is heard, and its letter is not typed.** `⌘S` saves the note that is being written.
- **The field is asked first.** iOS hands a key to the text that has the focus and then to the app's shortcuts. What
  every field does itself never gets there: `⌘C`, `⌘V`, `⌘X`, `⌘A`, `⌘Z`, and an arrow with Option.
- **A letter alone is text.** Do not bind `PantrixShortcut("n")` on a page that has a field.
- **`⌘↩` belongs to a field of several lines.** `PantrixTextArea` runs its `onSubmit`, or sends its form. Return alone
  is a new line there, and in a field of one line it submits.
- **The code editor is asked before everything.** While `PantrixCodeEditor` has the focus, `⌘F`, `⌘G`, `⌘/`, `⌘Z` and
  its other keys are its own. An app's `⌘F` works again once the focus is elsewhere.

## 9. Under a dialog {#under-a-dialog}

A dialog, a sheet, a modal, a popover, a menu and the command palette take the keys as they open:

- Escape closes the topmost one, unless it cannot be dismissed. `⌘.` does the same, for an iPad keyboard that has no
  Escape key.
- Return presses nothing in a dialog. The library does not bind it to the main button.
- The keys go back to what had them as the layer closes.
- A shortcut bound inside the layer is heard from the moment it opens, whether anything in it has the focus or not.

The page's own shortcuts are not heard meanwhile, for the keys go to the layer: whoever is asked "Delete the order?" does
not make a new one behind the question. The same keys can be bound on the page and in the layer, and the layer's run.
A tooltip and a snackbar take no keys, and the page's shortcuts work under them.

SwiftUI's own `sheet` and `fullScreenCover` do not tell the library that they are open. What they show goes in a
`PantrixModalLayer`, and the page then knows that it is under a modal: [What opens over a screen](/docs/guides/modal), section 5.

## 10. The same shortcut twice {#the-same-shortcut-twice}

Of two views, one inside the other, with the same shortcut the outer one runs. The inner one is not bound at all. While
the theme has diagnostics, it is reported as `PantrixCheck.shadowedShortcut`, with the keys and the tag:

```swift
#if DEBUG
let findings = PantrixFindings()

struct CheckedApp: View {
    var body: some View { PantrixTheme(diagnostics: findings) { ShopRoot() } }
}
#endif
```

Two views side by side are not reported. SwiftUI runs the one it finds first. The [Runtime diagnostics](/docs/guides/diagnostics) guide
says where the findings are read.

## 11. Pitfalls {#pitfalls}

- **Keys the system keeps.** `⌘H`, `⌘Tab`, `⌘Space` and the Globe key's shortcuts never reach an app.
- **No Control.** `PantrixShortcut` has Command, Shift and Option, and `isPressed(by:)` is false while Control is held.
- **Signs on other layouts.** SwiftUI names a key by where it is on a US keyboard. On a layout that has the sign
  elsewhere iOS moves the shortcut to another key, and it turns `⌘[` and `⌘]` round in a language written from the
  right. `written()` and the caps show the shortcut as it was given. Letters and digits do not have this.
- **A shortcut as the only way.** Most iPhones never see a keyboard. Whatever a shortcut does has a control on the
  screen as well.
- **Escape on a page.** A tooltip and whatever says that it came up with `pantrixTransient` use Escape as well. A page
  that binds it around them takes it from them. So does one that binds it around a list and detail or a supporting pane
  scaffold, whose detail and whose sheet Escape closes.

## 12. Testing {#testing}

XCUITest presses the keys. The page's own words say what came of it:

```swift
import XCTest

@MainActor
final class ShortcutUITests: XCTestCase {
    func testCommandKOpensTheCommands() {
        let app = XCUIApplication()
        app.launch()
        app.typeKey("k", modifierFlags: .command)
        let palette = app.descendants(matching: .any)["CommandPalette_app"]
        XCTAssertTrue(palette.waitForExistence(timeout: 5))
        app.typeText("search")
        app.typeText("\n")
        XCTAssertTrue(palette.waitForNonExistence(timeout: 5))
    }
}
```

- XCUITest does not deliver Escape. Close a layer with `app.typeKey(".", modifierFlags: .command)`.
- The session takes the keyboard off the device before each key, and iOS then gives the focus to text fields alone. The
  arrows in a calendar, a chart or a tree are tried by hand, in the Simulator with the Mac's keyboard connected.
- What is written is a unit test: `PantrixShortcut("k", command: true).written() == "⌘K"`.
- Hold Command down once on every page. The list shows the shortcuts that have no title, or a wrong one.

## 13. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| How a shortcut and every named key is written | `ShortcutTests` |
| The caps are heard as one and are as tall as each other | `ElementTests` |
| The inner one of two is reported | `DiagnosticsTests` |
| `⌘K` opens the palette with nothing in focus, and the arrows and return run a command | `KeyTests` (`UITests`) |
| `⌘.` closes a dialog, a sheet and a menu | `KeyTests` (`UITests`) |
| A shortcut in a dialog is heard over the page's own on the same keys | `KeyTests` (`UITests`) |
| The editor's own shortcuts, and Tab through the fields | `KeyTests` (`UITests`) |
| The rows of a menu and of a select are walked round and round | `OverlayLogicTests` |
:::

Full Keyboard Access has not been tried with the library, and no test reads the list iOS shows under Command.

In the demo, the Keyboard shortcuts page has a shortcut that is heard while typing, the Command Palette page a list
whose shortcuts are bound ("The commands' own shortcuts"), and the Keycaps page the caps. `⌘K` opens the list of all
pages from anywhere in it.
