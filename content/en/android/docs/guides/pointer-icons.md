---
title: Resize pointers
description: Why, in Jetpack Compose, the pointer does not change by itself over a control that makes something larger or smaller when it is dragged, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app that has a handle between two panes, a column whose width is dragged, or a panel made larger from its edge, once it is used with a mouse: on a Chromebook, on a tablet with a touchpad cover, in Samsung DeX.
---

What is said here of Compose was read in the sources of Compose UI 1.13.0: `PointerIcon.kt`, `PointerIcon.android.kt` and `AndroidComposeView.android.kt`. What could not be verified is counted separately in section 7.

## 1. The problem {#problem}

### Symptom

*   The handle between two panes is dragged with a mouse and the panes' widths change; but over the handle the pointer is always the arrow. The user finds the handle only by chance.
*   Writing `PointerIcon.` offers four choices: `Default`, `Crosshair`, `Text`, `Hand`. There is no double-headed arrow.
*   A stylus held over the handle keeps its own pointer even where a mouse's changes.

:::sketch pointer-icons
:::

### Cause

Compose's `PointerIcon` is only an interface. Its four ready values are four of Android's system pointers (`PointerIcon.android.kt`), and any other is built from Android's own:

:::table
| Builder | What it holds | Two are equal when |
| :--- | :--- | :--- |
| `PointerIcon(pointerIconType: Int)` | One of the system's pointers, by a `TYPE_…` constant of `android.view.PointerIcon`: `TYPE_ARROW`, `TYPE_HAND`, `TYPE_HORIZONTAL_DOUBLE_ARROW`, … | They hold the same type |
| `PointerIcon(pointerIcon: android.view.PointerIcon)` | An Android pointer object: a system one, or one drawn from a picture with `android.view.PointerIcon.create(bitmap, hotSpotX, hotSpotY)` | They hold the same object |
:::

Compose names none of the double arrows, so a handle gets the arrow unless it asks for one. Two details make the job larger:

1.  **A mouse's pointer, not a stylus's.** `pointerHoverIcon` answers a mouse and a touchpad only: its node leaves out `PointerType.Stylus` and `PointerType.Eraser` (`PointerHoverIconModifierNode.isRelevantPointerType`). A stylus that hovers has a modifier of its own, `stylusHoverIcon`, whose pointer the view gives Android when Android asks for one (`onResolvePointerIcon`).
2.  **The view's pointer.** The modifier tells the view's `pointerIconService`, which sets `View.pointerIcon` (`Api24Impl.setPointerIcon`, on API 24 and newer, which is this library's least). Android draws it while a mouse is over the view, and only then.

## 2. The solution {#fix}

The two double arrows are named once, as Compose's `PointerIcon` built from Android's types, and the place that uses them gives them to Compose's modifier `pointerHoverIcon`. The modifier shows the pointer when a mouse enters the node, and lets it go when it leaves.

## 3. With Pantrix {#with}

```kotlin
import com.pantrixui.android.foundation.platform.PantrixPointerIcons

Box(
    Modifier
        .width(12.dp)
        .fillMaxHeight()
        .pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)
        .draggable(rememberDraggableState { by -> width += with(density) { by.toDp() } }, Orientation.Horizontal)
)
```

*   `PantrixPointerIcons.ResizeHorizontal`: over a control that is dragged sideways to make something wider or narrower. The handle between two panes.
*   `PantrixPointerIcons.ResizeVertical`: over a control that is dragged up and down to make something taller or shorter. The handle between two panes one above the other, a panel's bottom edge.

Where the library uses them:

:::table
| Component | Where |
| :--- | :--- |
| `PantrixTwoPane(onFirstSizeChange = …)` | The handle in the gap; `ResizeVertical` where the panes are stacked |
| `PantrixListDetailScaffold(resizable = true)` | The handle between the list and the detail |
| `PantrixSupportingPaneScaffold(resizable = true)` | The handle between the main content and the supporting pane |
| The charts' navigator (`ChartZoom(navigator = true)`) | The two ends of the part in view, and while an end is dragged. `ResizeVertical` in a horizontal bar chart's upright navigator |
:::

`PantrixDataTable`'s column end gives none: no pointer drags it, since a strip that narrow is not a finger's to catch. A keyboard and TalkBack make the column wider and narrower by it.

### 3.1. A pointer that changes with the position

The navigator is a single node: the pointer is not the same everywhere in it. Over an end of the part in view it is the resize pointer, in its middle and outside it the arrow. For that, the pointer's position is listened to and the pointer is read from a state:

```kotlin
var hovered by remember { mutableStateOf<Grip?>(null) }
Box(
    Modifier
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val x = event.changes.first().position.x
                    hovered = if (event.type == PointerEventType.Exit) null else gripUnder(x)
                }
            }
        }
        .pointerHoverIcon(if (held ?: hovered != null) PantrixPointerIcons.ResizeHorizontal else PointerIcon.Default)
)
```

When the pointer changes while the mouse is over the node, Compose shows the new one at once (the setter of `HoverIconModifierNode.icon`). The end being dragged (`held`) is kept until the drag ends: even when the end stops at a limit and the mouse moves away from it, the pointer stays the resize pointer.

### 3.2. Keyboard and screen reader

The pointer tells only whoever holds the mouse. A real handle is open to a keyboard and TalkBack too: it takes the focus, goes step by step with the arrow keys and to its ends with Home and End, and is told to TalkBack as a value that can be set (`progressBarRangeInfo` and `setProgress`). The handle of `PantrixTwoPane` and of the two scaffolds is so; the example on the demo's "Platform and system" page, which shows the pointer alone, does not write them.

## 4. Without Pantrix {#without}

### 4.1. The two pointers

```kotlin
package com.example.pointer

import androidx.compose.ui.input.pointer.PointerIcon

object ResizePointers {
    val Horizontal: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)
    val Vertical: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)
}
```

### 4.2. A stylus too

A stylus that hovers gets the same pointer from the second modifier:

```kotlin
Modifier
    .pointerHoverIcon(ResizePointers.Horizontal)
    .stylusHoverIcon(ResizePointers.Horizontal)
```

Pantrix's handles give `pointerHoverIcon` only for now: a stylus over them keeps its own pointer (section 6).

## 5. Testing {#testing}

The pointer is not in the semantics: a test cannot read it with `SemanticsProperties`. But the element `pointerHoverIcon` makes is a `data class` (`PointerHoverIconModifierElement`), whose equality is the pointer's; it can be looked for among the node's modifiers:

```kotlin
fun SemanticsNodeInteraction.showsPointer(icon: PointerIcon): Boolean =
    fetchSemanticsNode().layoutInfo.getModifierInfo().any { it.modifier == Modifier.pointerHoverIcon(icon) }

onNodeWithTag("ListDetailHandle_mail").showsPointer(PantrixPointerIcons.ResizeHorizontal)
```

This needs the modifier to be on the same node as the tag: `pantrixTestTag` and `pointerHoverIcon` in the same `Box`. For a pointer that changes with the position, the mouse is moved there first:

```kotlin
onNodeWithTag(NAVIGATOR).performMouseInput { moveTo(Offset(x, centerY)) }
waitForIdle()
assertTrue(onNodeWithTag(NAVIGATOR).showsPointer(PantrixPointerIcons.ResizeHorizontal))
```

The pointer itself is tested to be Android's double arrow: a pointer built from a type equals another built from the same type.

```kotlin
assertEquals(
    PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW),
    PantrixPointerIcons.ResizeHorizontal
)
```

## 6. Pitfalls {#pitfalls}

*   **A finger.** A touch screen has no pointer; the modifier does nothing. A handle a finger drags is a finger's width: `PantrixTwoPane`'s and the scaffolds' are 48dp by default, Android's touch target.
*   **A stylus.** `pointerHoverIcon` leaves a stylus out, and `stylusHoverIcon` gives it the pointer. Pantrix's handles do not give it yet: a stylus over them keeps the arrow.
*   **A mouse on Android.** Android draws the pointer only while there is a mouse or a touchpad: a Chromebook, Samsung DeX, a tablet with a mouse. The emulator's window sends the computer's mouse as touch, and the pointer does not show there.
*   **An ancestor comes first.** An ancestor with `pointerHoverIcon(…, overrideDescendants = true)` holds down every pointer below it.
*   **Leaving the node while dragging.** The pointer is shown and let go by Compose's `Enter` and `Exit` events. When `Exit` comes once a pressed mouse leaves the node was not verified (section 7); the navigator, which keeps the end being dragged itself, is not affected by it.
*   **Each device draws its own.** `TYPE_HORIZONTAL_DOUBLE_ARROW` is a type; the picture is the system's (`android.view.PointerIcon.getSystemIcon`), and a maker's skin may draw it otherwise.

## 7. Verification {#verification}

### Tests

:::table
| What | Test | Module |
| :--- | :--- | :--- |
| Android's double arrows | `PantrixPointerIconsTest.the_resize_pointers_are_the_system_s_double_arrows` | `ui/foundation` |
| The handle of a pair, across and up and down | `TwoPaneHandleTest.a_pair_has_a_handle_only_where_its_size_is_asked_for`, `stacked_the_handle_lies_across_and_down_makes_the_first_taller` | `ui/components` |
| The handle of the list and the detail | `ListDetailScaffoldTest.the_handle_makes_the_list_wider_and_narrower` | `ui/components` |
| The handle of the supporting pane | `SupportingPaneScaffoldTest.the_handle_makes_the_supporting_pane_wider_and_narrower` | `ui/components` |
| No pointer and no drag at a column's end | `DataTableTest.a_finger_does_not_drag_a_header_s_end_and_a_keyboard_still_moves_it` | `ui/components` |
| The navigator's pointer that changes with the end, kept while dragging | `ChartZoomToolsTest.a_pointer_over_an_end_of_the_part_in_view_is_one_that_resizes`, `ChartTurnedZoomTest.the_part_in_view_is_dragged_down_the_navigator_of_a_horizontal_chart` | `ui/components` |
:::

The tests run under Robolectric (`testDebugUnitTest`).

### Read in the source

*   `pointerHoverIcon` leaves a stylus and an eraser out, and `stylusHoverIcon` takes only them (`PointerIcon.kt`).
*   The view sets `View.pointerIcon` from API 24 on, and gives a stylus its pointer in `onResolvePointerIcon` (`AndroidComposeView.android.kt`).

### Not verified

*   How the pointer looks on a device with a mouse or a touchpad. The emulator's window sends the mouse as touch and `adb shell input` makes no hover; the tests check which pointer is given to Compose, not how the system draws it.
*   Whether Compose sends `Exit` at once when a pressed mouse leaves the node, or when it is let go.

## 8. Where it is in this repository {#repository toc="8. In the repository"}

*   The API: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/PantrixPointerIcons.kt`.
*   Those that use it: `container/common/PaneHandle.kt` (`PaneHandle`, the handle of `PantrixTwoPane`, `PantrixListDetailScaffold` and `PantrixSupportingPaneScaffold`), `chart/cartesian/PlotNavigator.kt` (`navigatorIcon`) and `NavigatorHand.kt` (`held`).
*   The test's helper: `ui/components/src/test/kotlin/com/pantrixui/android/components/TestSupport.kt`, `showsPointer`.
*   The demo: the example "Resize pointer" of the "Platform and system" page (`app/src/main/kotlin/com/pantrixui/android/demo/samples/PlatformSamples.kt`).
