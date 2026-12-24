---
title: A modal layer of the app’s own
description: Why, on Android, an app's building a modal layer of its own (a scrim over the whole window, and over it content the app draws) means undoing what Compose's Dialog decides by itself, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app that wants a layer a dialog or a sheet does not draw (a search with filters of its own, a picture shown large, an editor that fills a phone).
---

Everything said here of Compose was read in the sources of Google's Compose UI 1.13 (`DialogProperties`, `AndroidDialog`), or seen in a test that runs in this repository; which was seen where is written in sections 7 and 8.

## 1. The problem {#problem}

:::aside modal
### Symptom

*   Compose's `Dialog` is a window of its own on Android: it dims what is behind it itself, opens with its own animation, fits a default width and chooses the icons of the system bars itself.
*   A `Dialog` that is closed goes at once: the content has no exit motion.
*   A `Popup(focusable = true)` takes Escape and back, but does not give the rest of a modal: the scrim, closing on a press on it, a "Close" for TalkBack, the focus kept in the content and given back once it closes, keeping clear of a fold.
*   Every app that builds a layer of its own writes these again, and tests them again.
:::

### Why

There are things a `Dialog` decides itself on Android (Compose UI 1.13, `DialogProperties` and the window it opens):

:::table
| What `Dialog` decides itself | To turn it off |
| :--- | :--- |
| The window's dimming (`FLAG_DIM_BEHIND`) | `window.clearFlags(FLAG_DIM_BEHIND)` |
| The opening animation | `window.setWindowAnimations(0)` |
| A default width | `usePlatformDefaultWidth = false` |
| Keeping inside the system bars | `decorFitsSystemWindows = false` |
| The bars' icons | The bars' appearance, through `WindowCompat.getInsetsController(window, view)` |
:::

With these turned off, the layer is an empty surface: the app builds the scrim, the content's place, the motion and the focus itself.

## 2. The solution {#fix}

In the components (`com.pantrixui.android.components.overlay.modal`):

1.  **`PantrixModal(visible, onDismissRequest, …) { content }`**: a scrim over the whole window, and over it the app's content. It is the layer `PantrixDialog`, `PantrixSheet` and `PantrixCommandPalette` stand on.
2.  **`ModalPosition`**: where the content sits, and how it enters and leaves. `Center` is the window's middle, `Top` near its top: a search whose field stays where it is.

The modal gives the content no fill, no shape and no width: the content draws itself. The rest is the modal's:

*   Back, Escape and a press on the scrim call `onDismissRequest`; the modal does not close itself, the caller turns `visible` off. The content enters and leaves with the theme's motion; once it has left, nothing is composed.
*   The focus follows the WAI-ARIA dialog pattern: opened from the keyboard, it moves to the content's first control and Tab goes round inside; opened by touch, it stays where it was. Once it closes, it is back where it was. The app under it draws no focus ring.
*   TalkBack hears `paneTitle` as it opens, then the content, and last the scrim, as one "Close" action where a press on it closes.
*   Where a fold divides the window, the content keeps to the half it was opened from; a modal opened inside a `PantrixWindowFrame` takes that frame for its window.

## 3. With Pantrix {#with}

### 3.1. A search at the top

```kotlin
var searching by rememberSaveable { mutableStateOf(false) }
PantrixModal(
    visible = searching,
    onDismissRequest = { searching = false },
    position = ModalPosition.Top,
    paneTitle = stringResource(R.string.search),
    tagKey = "search"
) {
    PantrixSurface(Modifier.widthIn(max = 640.dp), shape = PantrixTheme.shapes.lg, elevation = 8.dp) {
        SearchPanel(onOpen = { searching = false })
    }
}
```

*   `margin` is the room left between the content and the window's safe area (the theme's `xl` step, 24dp); it is part of the scrim: a press right beside the content closes it too.
*   A close is reported once: the `Modal` event, `dismiss`, with `via` (`scrim` or `back`).

### 3.2. A page on a phone

```kotlin
PantrixModal(
    visible = editing,
    onDismissRequest = { editing = false },
    margin = PaddingValues(),
    paneTitle = stringResource(R.string.edit_note),
    scrimColor = PantrixTheme.colors.background,
    tagKey = "editor"
) {
    NoteEditor(Modifier.fillMaxSize(), onDone = { editing = false })
}
```

A `margin` of none, content that fills itself and a scrim that is the theme's background make the modal a page: the content fills the safe area, and behind the system bars is the background's colour too.

### 3.3. One that asks for a decision

`dismissOnScrimClick = false` and `dismissOnBack = false` make the modal close only by a button in it; the scrim is then a fill TalkBack passes over.

### 3.4. One that leaves the press to what is under it

The other way round: in a filter bar that opens several popovers side by side, a press outside should both close the popover and reach what it lands on, so that one press goes from one to the next. A `Popup` that takes the focus swallows that press: the first one only closes. `PantrixPopover(passesPresses = true)` lets the press through, and the keyboard is still the popover's:

```kotlin
PantrixPopover(
    visible = open == "date",
    onDismissRequest = { if (open == "date") open = null },
    anchor = { PantrixButton(text = stringResource(R.string.date), onClick = { open = "date" }) },
    passesPresses = true
) { DateChoices() }
```

In a project without the library the setting is the popup window's flags: `PopupProperties(flags = FLAG_WATCH_OUTSIDE_TOUCH or FLAG_NOT_TOUCH_MODAL, …)`, and no `FLAG_NOT_FOCUSABLE`, so that the keyboard stays the popover's. The callback that asks to close can come after the press under it: `onDismissRequest` should close only while its own popover is open, or it closes the one that has just opened.

## 4. Without Pantrix {#without}

Below is the shortest form that can be copied into a project without the library; it gives the scrim, back and the motion, not the focus trap and the fold. Pantrix's code (`ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/modal/`) does the same with its tests and edge cases.

```kotlin
@Composable
fun AppModal(visible: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val shown = remember { MutableTransitionState(false) }
    shown.targetState = visible
    if (!visible && shown.isIdle && !shown.currentState) return
    Dialog(
        onDismissRequest = onDismiss,
        // Turn the window's dimming and animation off too (the table in section 1).
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        AnimatedVisibility(shown, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.pointerInput(Unit) {}) { content() }
            }
        }
    }
}
```

*   For an exit motion the layer has to stay composed until the content has left: it does not return as soon as `visible` is false, but once the transition has ended.
*   The `pointerInput(Unit) {}` on the content keeps a press on the content from reaching the scrim.

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **The content's surface.** The modal gives no fill, shape, shadow or width; a card or a page is the content's job.
*   **Closing by a drag.** Pulling down to close is `PantrixSheet`'s; the modal itself is not dragged.
*   **Sliding in from an edge.** `ModalPosition` gives only the middle and the top; a layer that comes in from an edge is a sheet.

## 6. Testing {#testing}

*   While the modal is open, the content is inside a dialog's node (`isDialog()`); the content is found by its tag, `Modal_<tagKey>`.
*   The modal's window shows its content after its first frame: on Robolectric a test lets the clock run half a second past the opening (`advanceTimeBy(500)`) before it looks for the content.
*   A press on the scrim is a press on the window's corner: `onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }`. Escape is sent from a focused control: `onNodeWithTag(…).requestFocus()` and `performKeyInput { pressKey(Key.Escape) }`.
*   How a close came is read in the analytics event: `RecordingAnalytics().eventsOf("Modal")`, `props["via"]`.

## 7. Pitfalls {#pitfalls}

*   **A Popup is not a modal.** `Popup(focusable = true)` takes Escape and back, but it is not Pantrix's modal layer (`PantrixModalLayer`): the Pantrix controls under it go on drawing their focus rings.
*   **The first focus of a modal opened from the keyboard.** The first control is known after the layout: the focus is asked for once a frame has passed. Focus asked for while the component is composed can go to the wrong control, since the content is not laid out yet.
*   **The window's first frame.** A dialog's window spends its first frames opening: an enter motion that starts with the composition is over before the modal is on the screen. Pantrix starts the enter a frame after the window's first draw, and no later than half a second.
*   **The bars' icons.** The modal's window lies over the system bars and chooses their icons itself; told nothing, it shows light icons: over a light app the clock stays white on the grey scrim. Pantrix gives them the theme's.

## 8. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| Nothing composed while closed, the window's title, sitting in the middle, the margin, the scrim's colour and a press on it, the "Close" for TalkBack, Escape, the first focus, Tab going round inside, the focus coming back, the ring of the app under it, the exit motion, reduced motion | `ModalTest` (Robolectric) |
| The public modal's tag, its events, sitting at the top and in the middle, the default margin and a page with none, the scrim's colour in `TOLD_APART` | `PantrixModalTest` (Robolectric) |
| The window: no dimming and animation of its own, waiting for the first frame and no longer than half a second, as large as the screen, back, the scrim, the tags shown to automation | `DialogTest` (Robolectric; the same shell) |
| The look: content at the top and in the middle, the light and the dark theme | `ComponentScreenshotTest.modal` (Robolectric) |
:::

### Looked at by hand

*   **On the Android emulator (API 34, a phone of 411dp), 2026-11-27:** the demo's Maestro flow `flows/overlays/modal.yaml` passed: the search opens at the window's top over the scrim, and a result closes it; the modal that asks for a decision stays until a button in it is chosen.

### Not verified

*   TalkBack's voice, opening and closing by hand on a tablet and in a tablet's desktop mode.

## 9. Where in this repository {#repository toc="9. In the repository"}

*   Components: `ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/modal/` (`PantrixModal.kt`, the shell `Modal.kt`, the places `ModalPlacement.kt`, the frame `ModalRoom.kt`, the window `ModalWindow.kt`).
*   The demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/ModalSamples.kt`.

## 10. What is left open {#open}

None.
