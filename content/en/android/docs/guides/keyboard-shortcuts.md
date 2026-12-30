---
title: Keyboard shortcuts
description: Why, in Jetpack Compose, a keyboard shortcut that belongs to the whole window (such as Ctrl+K) does not work with a single onPreviewKeyEvent, what the library gives for it, how a shortcut is written, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app with a shortcut of its own, once a hardware keyboard is used with it: on a Chromebook, on a tablet with a keyboard cover, in Samsung DeX, on a phone with a Bluetooth keyboard.
---

What is said here of Compose was read in the sources of Compose UI 1.13.0 (`FocusOwnerImpl.kt`, `Focusability.kt`) and of Compose Foundation 1.13.0 (`Clickable.kt`). What was seen in a test or on the emulator, and what could not be verified, is written apart in section 8.

## 1. The problem {#problem}

### Symptom

*   A shortcut put on the app's root with `Modifier.onPreviewKeyEvent { … }` hears only while something has the focus. While the app is just opened, or once the focus has left a field, Ctrl+K does nothing.
*   On a touch screen this is the common case: a press on a button or a card gives it no focus, and after a few presses nothing in the app has the focus at all.
*   A listener that runs the shortcut on `KeyDown` and returns `true` leaves the key's lifting (`KeyUp`) to the control that has the focus. A button that presses on Enter's lifting sees the end of a press it did not start.

:::sketch keyboard-shortcuts
:::

### Cause

A key event is given to the node that has the focus and to its ancestors. While nothing has the focus, Compose gives the event to the listeners **above** the root focus node: no listener in the content is one of them. `FocusOwnerImpl.dispatchKeyEvent` (Compose UI 1.13.0, `commonMain/androidx/compose/ui/focus/FocusOwnerImpl.kt`):

```kotlin
val focusedKeyInputNode =
    activeFocusTarget?.lastLocalKeyInputNode()
        ?: activeFocusTarget?.nearestAncestorIncludingSelf(Nodes.KeyInput)?.node
        ?: rootFocusNode.nearestAncestor(Nodes.KeyInput)?.node
```

`rootFocusNode.nearestAncestor(…)` is the view's own nodes; an `onPreviewKeyEvent` on the app's root is below them, and is skipped. For a shortcut to be heard at all times, the root itself has to have the focus while nothing else does.

On Android nothing having the focus is not rare. A `clickable` is a focus target of `Focusability.SystemDefined`, which takes the focus only outside touch mode (`Focusability.kt`: `inputMode != InputMode.Touch`): a press with a finger gives a button no focus.

A node that holds the focus has to watch two things too:

*   **Tab.** An ancestor that has the focus is a stop in Tab's one-dimensional search. When Tab is pressed while the root has the focus, Compose searches the siblings of what has the focus; the root has no siblings, and the focus stays on the root.
*   **Going round.** When Tab goes from the last control round to the first, Compose first lets go of the focus, then looks for the first control (`FocusOwnerImpl.moveFocus`: "To wrap focus around, we clear focus and request initial focus"). A root that makes itself focusable the moment the focus is let go becomes the "first" of that search.

## 2. The solution: three parts {#fix}

:::table
| Part | What it does |
| :--- | :--- |
| `PantrixShortcut(key, ctrl, shift, alt)` | A key and its modifiers. `isPressedBy(event)`: whether exactly these modifiers are held as the key goes down, and no other; Meta never, which Android keeps for the system's own shortcuts. `keys()`, `written()`: as it is written, `Ctrl+Shift+K`. `PantrixShortcut('?')` is not a key but a character that is typed (3.5) |
| `Modifier.onShortcut(shortcut, enabled) { … }` | While the focus is on this node or inside it, hears the shortcut before the control that has the focus does (`onPreKeyEvent`). It swallows the lifting of the key it ran too |
| `Modifier.shortcutRoot()` | Holds the focus while nothing inside it does; it is no stop for Tab |
:::

## 3. With Pantrix {#with}

### 3.1. The whole window's shortcut

```kotlin
var palette by rememberSaveable { mutableStateOf(false) }
Box(Modifier.shortcutRoot().onShortcut(PantrixShortcut(Key.K, ctrl = true)) { palette = true }) {
    App()
    PantrixCommandPalette(visible = palette, onDismissRequest = { palette = false }, …)
}
```

`shortcutRoot` stands once, at the window's root. The shortcuts have to be on the same node as it or above it: while the root has the focus, only the root's and its ancestors' listeners hear. Where two roots stand side by side for a moment, as two screens do while one gives way to the other, the one that has the focus keeps it.

### 3.2. The commands' own shortcuts

`Modifier.commandShortcuts(commands, onRun)` binds the shortcut of every command in the list that can be run. What the palette shows and what the keyboard runs is one list:

```kotlin
Box(
    Modifier
        .shortcutRoot()
        .onShortcut(PantrixShortcut(Key.K, ctrl = true)) { palette = true }
        .commandShortcuts(commands, onRun = { run(it.key) })
) { … }
```

A command with `enabled = false` lets its key go by; of two commands that carry the same shortcut, the first runs. While a Pantrix modal is open the keys are its: the modal is a window of its own, and the shortcuts below it are not heard.

### 3.3. How a shortcut is written

```kotlin
val shortcut = PantrixShortcut(Key.R, ctrl = true, shift = true)
shortcut.written() // "Ctrl+Shift+R"
shortcut.keys()    // for keycaps, one by one: Ctrl, Shift, R
```

`PantrixKeycaps(shortcut)` draws those keys each on a cap, as a menu or a list of shortcuts does, and a screen reader hears the shortcut once, as `written()` writes it.

The order is Ctrl, Alt, Shift and the key. Letters, digits, the arrows, F1–F12, Enter, Escape, Tab, Space, Backspace, Delete, Home and End, the page keys and the common signs have names; any other key is written `#its number`.

The names are what is written on the keys, in every language: a Turkish keyboard says Enter, Shift and Ctrl too. The one key with nothing on it is the space bar, and the language says it, `PantrixStrings.spaceKey`: "Space", "Boşluk". `keys` and `written` take it from their `strings` parameter (`PantrixTheme.strings`), and write the English one where none is given; `PantrixKeycaps` and the command palette give the theme's themselves.

### 3.4. A shortcut heard twice

Of two shortcuts one key presses, the outer one runs, and the inner one never does. While the theme's diagnostics are on (the [diagnostics](/docs/guides/diagnostics) guide), such an inner shortcut is reported as `PantrixCheck.ShadowedShortcut`, with the shortcut as it is written.

### 3.5. A character that is typed

A help that opens with `?` has no key: it is Shift and `/` on an English keyboard, Shift and `*` on a Turkish Q one, and elsewhere on another. `PantrixShortcut('?')` listens for the character that is typed and not for the key:

```kotlin
val help = PantrixShortcut('?')
Box(Modifier.shortcutRoot().onShortcut(help) { helpOpen = true }) { App() }
```

*   **It is heard after the field.** A key's shortcut runs before the control that has the focus; a character's runs after it: a `?` typed in a text field is typed there, and the help does not open. Of two shortcuts one character presses, the inner one runs, and the outer one does not shadow it.
*   **It takes no modifiers.** What is held to type the character (Shift, AltGr) is the keyboard's own. A key pressed with Ctrl or Meta types no character.
*   **A capital is another character.** `PantrixShortcut('g')` does not run as `G` is typed. For a letter's key there is `Key.G`.
*   **Its cap has the character.** `PantrixKeycaps(help)` draws one cap: `?`.
*   **The keyboard's layout says the character.** Android tells, with the key going down, the character it types in that layout (`KeyEvent.getUnicodeChar`). A letter typed by an accent's key first is no one key's, and is not heard.

## 4. Without Pantrix {#without}

The root's node, `ShortcutRootNode` (`ui/foundation/.../keyboard/Shortcuts.kt`), is built without the library so:

```kotlin
fun Modifier.shortcutRoot(): Modifier = this then ShortcutRootElement

private object ShortcutRootElement : ModifierNodeElement<ShortcutRootNode>() {
    override fun create() = ShortcutRootNode()
    override fun update(node: ShortcutRootNode) = Unit
    override fun hashCode() = "shortcutRoot".hashCode()
    override fun equals(other: Any?) = other === this
}

private class ShortcutRootNode : DelegatingNode(), KeyInputModifierNode, CompositionLocalConsumerModifierNode {
    private val target = delegate(
        FocusTargetModifierNode(focusability = Focusability.Always, onFocusChange = { _, state -> changed(state) })
    )

    override fun onAttach() = takeIfNothingHasIt()

    override fun onPreKeyEvent(event: KeyEvent) = false

    // While the root has the focus, it takes Tab itself and carries it to what is inside.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.key != Key.Tab || !target.focusState.isFocused) return false
        val focus = currentValueOf(LocalFocusManager)
        focus.moveFocus(FocusDirection.Enter)
        if (event.isShiftPressed) focus.moveFocus(FocusDirection.Previous)
        return true
    }

    private fun changed(state: FocusState) {
        // While something inside has the focus the root is no stop for Tab; and since going round lets go of the
        // focus and looks for the first, the root takes back its focusability only once everything has settled.
        if (state.hasFocus && !state.isFocused) target.focusability = Focusability.Never
        if (!state.hasFocus) takeIfNothingHasIt()
    }

    private fun takeIfNothingHasIt() {
        coroutineScope.launch {
            if (!target.focusState.hasFocus) {
                target.focusability = Focusability.Always
                target.requestFocus()
            }
        }
    }
}
```

The matching rule is one line:

```kotlin
val pressed = event.type == KeyEventType.KeyDown && event.key == key && event.isCtrlPressed == ctrl &&
    !event.isMetaPressed && event.isShiftPressed == shift && event.isAltPressed == alt
```

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **While the app has no focus.** A shortcut is heard only while the app's window has the focus; there is no system-wide shortcut.
*   **Shortcuts in sequence.** Shortcuts of two presses, such as "G, then I", do not exist.
*   **Holding down.** When a key is held down and repeats, the shortcut runs again at every repeat; the library does not look at Android's count of repeats (`nativeKeyEvent.repeatCount`).
*   **The system's own shortcuts.** Shortcuts the system keeps, the ones with Meta among them, never come to the app.
*   **The system's list of shortcuts.** The list Android shows of an app's shortcuts (`Activity.onProvideKeyboardShortcuts`) is not filled.

## 6. Testing {#testing}

```kotlin
setContent {
    Box(Modifier.testTag("field").onShortcut(PantrixShortcut(Key.K, ctrl = true)) { runs++ }.focusable())
}
onNodeWithTag("field").requestFocus()
onNodeWithTag("field").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
```

*   Whether the root has the focus is read with a `Modifier.onFocusChanged { … }` put **before** `shortcutRoot`: the root has no semantics of its own, and `assertIsFocused` cannot see it.
*   Try letting go of the focus with `LocalFocusManager.current.clearFocus()`, inside `runOnIdle { … }`.
*   An app's test presses a shortcut on a node with `performShortcut(shortcut)` from `com.pantrixui.android:testing`. A shortcut that is a character it types with the keys Android's own keyboard has it on.

## 7. Pitfalls {#pitfalls}

*   **A press gives no focus.** On a touch screen, a press on a `clickable` gives it no focus (section 1). A screen that asks for the focus with a press, to hear a key there, gives it to a node that always takes it, `Modifier.focusable()`; the window's shortcuts rest on `shortcutRoot` (seen on the emulator, in the demo's "Pasting from the clipboard" example before it was fixed: the [clipboard](/docs/guides/clipboard) guide).
*   **The order of `focusProperties`.** `Modifier.focusProperties { canFocus = false }` affects only the focus target that comes **after** it. `.clickable(…).focusProperties { … }` does not turn off the clickable's focus target; `focusProperties` has to be written first and `clickable` after it (found in the command palette's rows: the focus went to the first row, not to the field).
*   **Asking for the focus inside a modal.** A focus asked for at once inside a `LaunchedEffect` in a modal's content fails silently: a field takes no focus before the window has laid out its content. A frame is waited for (`withFrameNanos {}`); Pantrix's modal does so too.

## 8. Verification {#verification}

### Tests

:::table
| Test | What it holds |
| :--- | :--- |
| `ui/foundation`, `ShortcutsTest` (16 tests) | How it is written, every named key, the space bar's name in the language, a character being typed and a field taking it, equality, being pressed with exactly its modifiers, the down and the lifting not given to what has the focus, a shortcut changed after it is composed, the outer one winning, the root holding the focus while nothing inside has it, two roots side by side, Tab skipping the root |
| `ui/components`, `CommandShortcutsTest` | Every command's shortcut, the one that cannot be run letting its key go by |
| `ui/components`, `CommandPaletteTest` | The shortcut in the palette's rows read as a state, as it is written |
:::

The tests run under Robolectric (`testDebugUnitTest`).

### Seen on the emulator

*   On the Android emulator (API 34, 2026-11-27), as soon as the demo opened, touching nothing, `adb shell input keycombination KEYCODE_CTRL_LEFT KEYCODE_K` opened the demo's palette, with its search field focused.

### Not verified

*   A real hardware keyboard: the keys were sent by `adb`.
*   A shortcut that is a character was not tried on a device: the tests type it with the keys of Android's virtual keyboard. That another layout (Turkish Q) gives the character from another key rests on the system's documentation.
*   A Chromebook, Samsung DeX and their own system shortcuts.
*   TalkBack reading the shortcuts out.

## 9. Where it is in this repository {#repository toc="9. In the repository"}

:::table
| File | What is in it |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/PantrixShortcut.kt` | `PantrixShortcut`, the keys' names |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/Shortcuts.kt` | `onShortcut`, `shortcutRoot` |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/commandpalette/CommandShortcuts.kt` | `commandShortcuts` |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/elements/keycaps/Keycaps.kt` | `PantrixKeycaps` |
| `app/src/main/kotlin/com/pantrixui/android/demo/shell/DemoCommands.kt` | The demo's root and its own palette |
:::

## 10. What is left open {#open}

Shortcuts in sequence, the repeats of holding down, the system's list of shortcuts, and verifying with a real hardware keyboard.
