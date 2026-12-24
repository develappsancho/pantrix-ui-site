---
title: Putting the keyboard away
description: Why, in an Android app on Jetpack Compose, a tap beside a field does not put its software keyboard away, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way on every Jetpack Compose screen with a field of several lines or a field that is filled in before a button under it.
---

Section 7 says which of what is said here was seen on a device, which was read in the sources of Google's Compose Foundation 1.13, and which was not checked.

## 1. The problem {#problem}

### What is seen

*   A comment, a note, a message: a field of several lines is tapped, the keyboard opens, and the user types.
*   The key at the keyboard's bottom right starts a new line, and a tap outside the field does not put the keyboard away: it goes on covering half the screen, and the "Send" button under it cannot be reached without a scroll.
*   The system's back closes the keyboard, but a user who sees the page beside the field taps it, as an app of the system's own lets them.
*   With a hardware keyboard, in a tablet's desktop mode, a click on empty room does not take the focus from the field either.
*   No unit test shows the keyboard itself: it is the system's, and is not drawn in the test's scene.

### Why

In Compose the keyboard stays open with the focused text field, and closes when the focus is let go. But Compose does not let the focus go by itself on a tap outside a field: a tap that nothing takes goes nowhere.

:::sketch keyboard-dismissal
:::

## 2. The fix {#fix}

A listener for taps is put on the screen's root, under everything it shows. On a tap that **nothing under it takes**, the listener clears the focus (`FocusManager.clearFocus()`): the text field gives its focus up, and the keyboard goes with it.

"Nothing under it takes" matters. Compose gives a tap to the innermost node first, and a button or a text field takes the press. The listener at the root starts only on a press that was not taken: a button does its work and a press in a text field moves its caret, and neither lets the focus go. A drag that scrolls is no tap: what scrolls takes it, and the listener gives up.

## 3. With Pantrix {#with}

The library gives one modifier (`com.pantrixui.android.foundation.keyboard`):

```kotlin
public fun Modifier.clearFocusOnTap(): Modifier
```

It goes on the screen's root, or the app's:

```kotlin
Column(Modifier.fillMaxSize().clearFocusOnTap()) {
    PantrixTextArea(state = comment, label = stringResource(R.string.comment))
    PantrixButton(text = stringResource(R.string.send), onClick = ::send)
}
```

It adds a way beside the system's back: a tap on empty room puts the keyboard away, and with a hardware keyboard a click there lets the focus go. The documentation of `PantrixTextArea` and `PantrixFilledTextArea` names it, and the demo app puts it on the scaffold at its root.

## 4. Without Pantrix {#without}

A modifier node, with `pointerInput` and `LocalFocusManager`.

### 4.1. A modifier

```kotlin
fun Modifier.clearFocusOnTap(): Modifier = this then ClearFocusOnTapElement

private data object ClearFocusOnTapElement : ModifierNodeElement<ClearFocusOnTapNode>() {
    override fun create() = ClearFocusOnTapNode()

    override fun update(node: ClearFocusOnTapNode) = Unit
}

private class ClearFocusOnTapNode :
    DelegatingNode(),
    CompositionLocalConsumerModifierNode {
    init {
        delegate(
            SuspendingPointerInputModifierNode {
                detectTapGestures(onTap = { currentValueOf(LocalFocusManager).clearFocus() })
            }
        )
    }
}
```

`detectTapGestures`: `androidx.compose.foundation.gestures`; `SuspendingPointerInputModifierNode`: `androidx.compose.ui.input.pointer`; `DelegatingNode`, `ModifierNodeElement`, `CompositionLocalConsumerModifierNode` and `currentValueOf`: `androidx.compose.ui.node`.

### 4.2. Inside a composable

A project that would rather not write a node can do the same inside a composable:

```kotlin
val focusManager = LocalFocusManager.current
Column(
    Modifier
        .fillMaxSize()
        .pointerInput(focusManager) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
) {
    // the screen's content
}
```

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **It does not take the keyboard down on a scroll.** A scroll leaves the focus where it is.
*   **It does not change the keyboard's keys.** A field of one line takes an action key with `keyboardOptions`' `imeAction`, a field of several lines keeps Enter as a new line.
*   **It does not hear the taps of a layer with a window of its own.** Compose's `Popup` and `Dialog` are windows of their own and do not pass their taps to the screen's root: where one holds a field, the modifier goes on the layer's content too.
*   **It does not take the focus back from a button that takes it.** With a hardware keyboard a pressed control can take the focus itself; the field then gives its focus to it. That is the control's doing, not the modifier's.

## 6. Testing {#testing}

*   **Unit test:** `ClearFocusOnTapTest` (Robolectric): a tap on what takes no tap clears a field's focus; a mouse's click in the field keeps the focus in the field; a drag that scrolls keeps the focus.
*   **Maestro:** a step that taps empty room (`tapOn` a text, or a point) puts the keyboard away on a screen whose root has `clearFocusOnTap()`.

That the keyboard really goes is only seen on a device or an emulator.

## 7. Verification {#verification}

### What was seen

*   Android emulator, API 34, a phone of 411dp (2026-11-27), the demo app's text area page: typed into the comment field, the keyboard was up (`dumpsys input_method`: `mInputShown=true`) and its bottom-right key was a new line; a tap on the example's description closed it (`mInputShown=false`); a tap in the field opened it again, and a second tap kept it open; back closed it.

### What was read in the sources

*   `detectTapGestures` waits for the first press with `awaitFirstDown()`, and does not count a press that was taken: Compose Foundation, `TapGestureDetector.kt`.
*   A text field's taps go through `detectTapAndPress`, which takes the press (`awaitFirstDown().also { it.consume() }`): the same file; on the text field's side, `TextFieldSelectionState.defaultDetectTextFieldTapGestures`.

### What was not checked

*   **A tablet in its desktop mode, with a hardware keyboard and a mouse.**
*   **A real device**, and Android versions before 14.

## 8. Where it is in this repository {#repository toc="8. In the repository"}

:::table
| What | Where |
| :--- | :--- |
| The modifier | `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/ClearFocusOnTap.kt` |
| Tests | `ClearFocusOnTapTest` (`ui/foundation/src/test`) |
| Who uses it | The demo app's root (`app/.../demo/App.kt`); `PantrixTextArea` and `PantrixFilledTextArea` in their documentation |
| Demo | "A tap outside puts the keyboard away" on the `Text Area` page |
:::
