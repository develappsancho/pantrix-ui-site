---
title: Copying text to the clipboard
description: Why copying a text to the clipboard is no longer a single call in Jetpack Compose, what the library gives for it, what a copy button should say and when, how the text on the clipboard is read, how a paste is heard, and how these are tested. The problem is not Pantrix's own: it is seen the same way in every Jetpack Compose app that has a "copy" button.
---

What is said here of Compose was read in the sources of Compose UI 1.13.0: `ClipboardManager.kt`, `Clipboard.kt`, `CompositionLocals.kt`, `AndroidClipboard.android.kt` and `AndroidClipboardManager.android.kt`. What was seen in a test or on the emulator, and what could not be verified, is written apart in section 8.

## 1. The problem {#problem}

:::aside clipboard
### Symptom

*   It used to be one line: `LocalClipboardManager.current.setText(AnnotatedString(text))`. This interface was deprecated; the compiler says "Use LocalClipboard instead which supports suspend functions".
*   `LocalClipboard`, which came in its place, has no call for "copy this text". The one write call is `setClipEntry(clipEntry: ClipEntry?)`, and a `ClipEntry` wraps Android's `ClipData`, which asks for a label the user may see.
*   The call suspends (`suspend`): it cannot be called straight from a button's `onClick`; it needs a coroutine.
*   From Android 13 on the system shows what was copied itself, in a preview at the bottom of the screen. A button that says "copied" there says it a second time; one that keeps quiet everywhere leaves the reader of Android 12 unsure.
:::

### Cause

What Compose gives for the clipboard on Android:

:::table
| Piece | In Compose 1.13 | What it asks of the app |
| :--- | :--- | :--- |
| `LocalClipboard` | A `Clipboard` with `suspend fun setClipEntry(clipEntry: ClipEntry?)` and `suspend fun getClipEntry(): ClipEntry?` | A coroutine |
| `ClipEntry` | `ClipEntry(val clipData: ClipData)`, or `clipData.toClipEntry()` | Android's `ClipData`: `ClipData.newPlainText(label, text)` |
| The write | `ClipboardManager.setPrimaryClip(clipData)`; for `null`, `clearPrimaryClip()` from API 28 on | To be ready for what the system's service throws |
| The read | `ClipboardManager.primaryClip`, as a `ClipEntry` | To take the text out of the clip's first item |
:::

Three details make the work bigger:

1.  **The write is a call to a system service.** `setPrimaryClip` goes to the system's clipboard service; its error is thrown from the call as a `RuntimeException` (`rethrowFromSystemServer`, the Android SDK's source), as for a text too large to carry across to the service. A button that does not catch it throws from its coroutine.
2.  **The system tells a copy itself from Android 13 on.** Android's documentation asks an app not to show a confirmation of its own there. Before 13 the system says nothing, and the app is the one to say it.
3.  **Reading is watched.** From Android 12 on the system shows a message when an app reads what another app copied; from Android 10 on an app reads the clipboard only while one of its windows has the focus (Android's documentation).

## 2. The solution: three pieces {#fix}

:::table
| # | Piece | What it gives |
| :--- | :--- | :--- |
| 1 | **Build the clip in one place.** One function makes the `ClipData` of a plain text, with the label the caller gives | The caller says "this text, called this"; it does not build Android's type |
| 2 | **Make the result an answer.** A suspending function that wraps the write: was it copied | The button says what happened, not that it was pressed. Everything the system throws is one answer: it could not be copied. The one exception is cancellation, which is thrown again |
| 3 | **Know the clipboard's traits beforehand.** Does the system show what was copied itself; is there a clipboard to write to and to read from | The button keeps quiet on Android 13, and a test tries a clipboard that cannot be written to |
:::

Without the third piece the first two go wrong in one place: on Android 13 the answer is right, but the app says once more what the system has just shown.

## 3. With Pantrix {#with}

The library gives all three pieces (`com.pantrixui.android.foundation.platform`):

:::table
| API | What it does |
| :--- | :--- |
| `rememberPantrixClipboard()` | A clipboard for plain text: over the clipboard `LocalClipboard` gives, with the traits of `LocalClipboardTraits`. It is the same object across recompositions; when the clipboard or the traits change, a new one is given |
| `PantrixClipboard.copyText(text, label)` | Puts the text on the clipboard and says whether it was put (`suspend`, `Boolean`). If there is no clipboard to write to, it does not go to the clipboard at all and says `false` |
| `PantrixClipboard.readText()` | Reads the plain text on the clipboard, the text of the clip's first item (`suspend`, `String?`). It says `null` where the clipboard holds no text, where there is no clipboard to read from, or where the system refused the read; with no clipboard to read from it does not go to the clipboard at all |
| `PantrixClipboard.traits` | This clipboard's traits |
| `ClipboardTraits(writable, announcedBySystem, readable)` | Three traits: is there a clipboard to write to; does the system show what was copied itself; is there a clipboard to read from |
| `currentClipboardTraits()` | The device's traits: `announcedBySystem` from API 33 on; a device always has a clipboard to write to and to read from |
| `LocalClipboardTraits` | The traits `rememberPantrixClipboard()` looks at. If none are given, the device's; a test gives others from here |
| `Modifier.onPaste(enabled, onPaste)` | Hears the reader's paste, Ctrl+V on a keyboard, while the focus is on the node or inside it, and calls `onPaste` with its text; unless a text field inside takes the paste itself |
:::

### 3.1. The copy button

```kotlin
@Composable
fun CopyLinkButton(link: String) {
    val clipboard = rememberPantrixClipboard()
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.link)
    val done = stringResource(R.string.link_copied)
    val failed = stringResource(R.string.link_not_copied)
    PantrixButton(
        text = stringResource(R.string.copy_link),
        onClick = {
            scope.launch {
                // The answer says what happened, not that it was pressed.
                val copied = clipboard.copyText(link, label = label)
                val message = when {
                    !copied -> failed
                    // Android 13 and above: the system shows what was copied itself.
                    clipboard.traits.announcedBySystem -> null
                    else -> done
                }
                message?.let { snackbars?.show(message = it) }
            }
        }
    )
}
```

The texts are read in the composition, where `stringResource` can be called; the coroutine only picks among them. `rememberCoroutineScope()` is the button's own scope: if the screen is left, a copy left halfway is cancelled too, and no answer comes.

### 3.2. What the button says, and when it keeps quiet

:::table
| Case | `copyText` | Trait | The button |
| :--- | :--- | :--- | :--- |
| Copied; the system shows nothing (Android 12L and below) | `true` | `announcedBySystem = false` | Says "Copied" |
| Copied; the system shows it itself (Android 13 and above) | `true` | `announcedBySystem = true` | **Keeps quiet** |
| The system refused (its service threw) | `false` | — | Says "Could not be copied" |
| There is no clipboard to write to (a test's `ClipboardTraits(writable = false)`) | `false`; the clipboard is not gone to | `writable = false` | Says "Could not be copied" |
:::

*   **A failed copy is always said.** The system does not show it; on Android 13 too, the app says it.
*   **`writable` is known before the press.** Drawing the button disabled, or not drawing it at all, is a choice too: `enabled = clipboard.traits.writable`.
*   **The rule is the app's.** The library says what happened; the app decides what to say. In the demo this decision is one function, and is tested apart (`copyMessage`, `CopyMessageTest`).

### 3.3. The label

`label` says what was put on the clipboard: "Link", "Code". The documentation of `ClipData.newPlainText` calls it "User-visible label for the clip data", so it is given in the app's language. If it is not given, it is empty.

### 3.4. Reading the clipboard and hearing a paste

A screen takes what is on the clipboard in two ways: by a button (`readText()`) or by the reader's own paste, Ctrl+V on a keyboard (`Modifier.onPaste`).

```kotlin
@Composable
fun StartScreen(open: (String) -> Unit) {
    val clipboard = rememberPantrixClipboard()
    val scope = rememberCoroutineScope()
    // Anywhere in the window: the root holds the focus while nothing else does.
    Column(Modifier.shortcutRoot().onPaste { text -> open(text) }) {
        PantrixButton(
            text = stringResource(R.string.paste),
            onClick = { scope.launch { clipboard.readText()?.let(open) } },
            enabled = clipboard.traits.readable,
            tagKey = "paste"
        )
    }
}
```

*   **A text field pastes into itself.** If the focus is in a text field inside, the paste is the field's; `onPaste` hears nothing.
*   **The inner one takes it.** Of two `onPaste`s around the focus, the inner one takes the paste; one with `enabled = false` leaves it to the one around it.
*   **The focus comes first.** The key comes only to the nodes around the focus. On a touch screen a press on a button or a card does not give it the focus (section 7); `shortcutRoot` holds the focus while nothing else does.
*   **An empty clipboard.** If the clipboard holds no text, `readText()` returns `null` and `onPaste` is not called.

## 4. Without Pantrix {#without}

The same solution, with Compose's own API only. The code below can be copied into any project; it is a simplified form of the library's.

### 4.1. The helper

```kotlin
package com.example.clipboard

import android.content.ClipData
import android.os.Build
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.toClipEntry
import kotlin.coroutines.cancellation.CancellationException

/** Whether the system shows a copy itself: Android 13 and above. */
val systemShowsACopy: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** Puts [text] on the clipboard as plain text under [label], and says whether it got there. */
suspend fun Clipboard.copyText(text: String, label: String = ""): Boolean =
    try {
        setClipEntry(ClipData.newPlainText(label, text).toClipEntry())
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        false
    }

/** The text of the clip's first item, or null where there is none or the read was refused. */
suspend fun Clipboard.readText(): String? =
    try {
        getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        null
    }
```

### 4.2. Use

```kotlin
@Composable
fun CopyLinkButton(link: String, snackbars: SnackbarHostState) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.link)
    val done = stringResource(R.string.link_copied)
    val failed = stringResource(R.string.link_not_copied)
    Button(
        onClick = {
            scope.launch {
                val copied = clipboard.copyText(link, label = label)
                val message = when {
                    !copied -> failed
                    // Android 13 and above: the system shows what was copied itself.
                    systemShowsACopy -> null
                    else -> done
                }
                message?.let { snackbars.showSnackbar(it) }
            }
        }
    ) {
        Text(stringResource(R.string.copy_link))
    }
}
```

## 5. What the helper does not do {#limits toc="5. What it does not do"}

The helper puts a plain text on the clipboard and says whether it was put, reads the plain text on the clipboard, and hears the reader's paste. It does not do these:

*   **It draws no paste menu.** The "Paste" in a text field's menu is the field's; `onPaste` hears only the key.
*   **It puts nothing but plain text.** It carries no styled text, HTML, address (URI) or intent.
*   **It does not empty the clipboard.** In Compose that is `setClipEntry(null)`.
*   **It does not mark the content as sensitive.** The mark that asks the system to hide content such as a password in its preview is `ClipDescription.EXTRA_IS_SENSITIVE` (API 33; before it, its key `"android.content.extra.IS_SENSITIVE"`); `ClipData.newPlainText` does not put it.
*   **It does not tell.** The app shows the snackbar; the helper only says what happened.

What Compose's sources give for the rest:

:::table
| For | In Compose 1.13 |
| :--- | :--- |
| Any `ClipData`: HTML, an address, an intent | `ClipEntry(clipData)` or `clipData.toClipEntry()`, with `ClipData.newHtmlText`, `newUri`, `newIntent` |
| The first address in what was copied | `clipEntry.firstUriOrNull()`, `@ExperimentalComposeUiApi` |
| Asking what is on the clipboard without reading it | `LocalClipboard.current.nativeClipboardManager.primaryClipDescription`: its type, with no text read and no message from the system |
| A sensitive text | `ClipData.newPlainText(label, text).apply { description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) } }` |
:::

## 6. Testing {#testing}

### 6.1. A fake clipboard

Under Robolectric, Compose's own clipboard is Robolectric's, kept in the test's memory; on a device, an instrumented test's is the device's. A test that looks at what was copied gives its own clipboard with `LocalClipboard`, or with `PantrixTestTheme(clipboard = …)` from `com.pantrixui.android:testing`:

```kotlin
val clipboard = TestClipboard()
setContent { PantrixTestTheme(clipboard = clipboard) { InviteScreen() } }
onPantrixNode("Button", "copy_link").performClick()
waitForIdle()
assertEquals("https://example.com/invite/42", clipboard.text())
```

`TestClipboard` keeps what is put on it in order (`entries`, `texts()`), reads it as Android pastes it, and touches nothing the device has copied.

### 6.2. Another Android version's traits

The behaviour of Android 13 is tested on any runtime: the traits are given with `LocalClipboardTraits`, or with `TestClipboard(traits = …)`.

```kotlin
@Test
fun a_copy_the_system_shows_itself_is_not_told_twice() = runComposeUiTest {
    val clipboard = TestClipboard(traits = ClipboardTraits(announcedBySystem = true))
    val snackbars = PantrixSnackbarState()
    setContent {
        PantrixTestTheme(clipboard = clipboard) {
            CompositionLocalProvider(LocalPantrixSnackbars provides snackbars) {
                CopyLinkButton(link = "https://example.com")
            }
        }
    }
    onPantrixNode("Button", "copy_link").performClick()
    waitForIdle()
    assertEquals("https://example.com", clipboard.text())
    assertEquals(null, snackbars.current)
}
```

With `ClipboardTraits(writable = false)` the same test tries a clipboard that cannot be written to: nothing comes to it, and the button says "could not be copied". The device's own traits are tested on the version's runtime: `@Config(sdk = [Build.VERSION_CODES.TIRAMISU])` and `currentClipboardTraits()`.

### 6.3. Reading the text that came

`TestClipboard.text()` gives the text of the last clip's first item. Where a test leaves Compose's clipboard in place, Robolectric's is read: `LocalClipboard.current.nativeClipboardManager.primaryClip`, the first item's `text` and `description.label`.

### 6.4. Testing a paste

A test puts a text on the clipboard as another app would have copied it: `TestClipboard.putText(text)`. The screen's `readText()` reads it:

```kotlin
val clipboard = TestClipboard()
val opened = mutableListOf<String>()
setContent { PantrixTestTheme(clipboard = clipboard) { StartScreen(open = { opened += it }) } }
clipboard.putText("{\"a\": 1}")
onPantrixNode("Button", "paste").performClick()
waitForIdle()
assertEquals(listOf("{\"a\": 1}"), opened)
```

A paste by the key is tried with `performPaste(text, clipboard)`: it puts the text on the clipboard and presses Ctrl+V on the node.

```kotlin
onPantrixNode("Screen", "start").performPaste("{\"a\": 1}", clipboard)
assertEquals(listOf("{\"a\": 1}"), opened)
```

A text field is typed into with `performTextInput`.

## 7. Pitfalls {#pitfalls}

:::table
| Pitfall | What happens | What is done | Where it was seen |
| :--- | :--- | :--- | :--- |
| **A copy told twice** | On Android 13 and above the system shows what was copied with its own preview; if the app says so too, the same thing is said twice | Keep quiet while `announcedBySystem`; still say a failed copy | On the emulator (section 8) |
| **A press that gives no focus** | On a touch screen Compose's `clickable` takes no focus (`Focusability.SystemDefined`: focusable only outside touch mode). A card that asks for the focus when pressed does not get it, and Ctrl+V does not come to its `onPaste` | Give the focus to a node that always takes it, `Modifier.focusable()`, or hear the paste on the window's root after `shortcutRoot` | On the emulator, in the demo's example before it was fixed; source: `Focusability.kt`, `Clickable.kt` |
| **A swallowed cancellation** | `catch (e: Throwable)` catches cancellation too: the coroutine of a screen that was left goes on its way with the answer "could not be copied" | Catch `CancellationException` first and throw it again | Test: `a_copy_whose_coroutine_is_cancelled_is_cancelled_and_answers_nothing` |
| **A system service that throws** | The service's error comes from `setPrimaryClip` as a `RuntimeException`; a button that does not catch it throws from its coroutine | Count whatever is thrown as "could not be copied" | Source: the Android SDK's `ClipboardManager`; test: `a_clipboard_that_throws_is_answered_false_whatever_it_throws` |
| **Reading another app's copy** | From Android 12 on, the system shows a message when the clipboard's content is read | Read only at the reader's asking: a button, Ctrl+V. Only to ask what is there, `primaryClipDescription` | Android's documentation |
| **Reading without the focus** | From Android 10 on an app whose window has not the focus reads nothing: a read at start, before the window has it, gives no clip | Tie the read to a press or a key | Android's documentation |
| **`nativeClipboard` on a fake clipboard** | The interface's `nativeClipboard` is deprecated; `TestClipboard` throws `NotImplementedError` for it, so that nothing reads the device's clipboard through it | Read the text with `TestClipboard.text()` | Source: `TestClipboard.kt` |
| **A label that carries no language** | The label is a text the user may see; a label buried in the code stays in the old language when the app's language changes | Let the caller give the label, in the app's language | The Android SDK's documentation of `ClipData.newPlainText` |
:::

## 8. Verification {#verification}

### Tests

:::table
| Test | Module | What it looks at |
| :--- | :--- | :--- |
| `PantrixClipboardTest` (16 tests) | `ui/foundation` | A copy puts an entry on the clipboard and says `true`; while there is no clipboard to write to it says `false` and does not touch the clipboard at all; whatever the clipboard throws, the answer is `false`; a cancelled copy is cancelled and gives no answer; the remembered clipboard is the same across recompositions and is a new one when the clipboard or the traits change; the first item of the system's clip is the text given, under the label given, an empty one when none is given; line ends, letters beyond ASCII and emoji come whole; `announcedBySystem` is true on API 33 and 34, and false on 32 and 24 |
| `PantrixClipboardReadTest` (6 tests) | `ui/foundation` | A copied text is read back as it went; the last copy is read; an empty clipboard gives no text; with no clipboard to read from the clipboard is never asked; a clipboard that refuses the read gives no text |
| `OnPasteTest` (7 tests) | `ui/foundation` | The paste key gives the clipboard's text to the node around the focus and to one after the focused node in its chain; a node away from the focus hears nothing; a text field inside pastes into itself; the inner node takes it; one with `enabled = false` leaves it to the one around it; an empty clipboard pastes nothing |
| `TestDoublesTest`, `PantrixTestThemeTest`, `PantrixAssertionsTest` | `ui/testing` | The test's clipboard keeps each copy and reads it as Android does; one that cannot be written to takes nothing; the screen reads the text put with `putText`; `performPaste`'s text is heard, on a window's root after `shortcutRoot` too |
| `CodeBlockTest`, `CopyMessageTest`, `JsonViewSamplesTest` | `app` | The demo's copy button puts the code on the clipboard and says so; it says "could not be copied" for a refusing clipboard and for one that cannot be written to; it does not say a copy the system shows; the rule of what is said |
:::

The tests run under Robolectric (`testDebugUnitTest`). For 32 no separate runtime was downloaded: Robolectric keeps the version number in a writable field, and the test writes 32 into that field on 33's runtime and puts it back.

### Seen on the emulator

On the Android emulator (API 34, a phone of 411dp, 2026-11-27), on the demo's Clipboard page:

*   "Copying a text": the system drew its own preview of the IBAN at the bottom of the screen, and the example's "Last event" line stayed empty: the app kept quiet.
*   "Pasting from the clipboard": `readText()` read the IBAN copied above.
*   Ctrl+V, sent with `adb shell input keycombination`, came to the card's `onPaste` with the IBAN while the card had the focus. Before the example was fixed, a press on the card gave it no focus, and Ctrl+V reached nothing; the focus came only with Tab.

### Not verified

*   **Android 12's message** when another app's copy is read, and **Android 10's rule** of the focus: from Android's documentation; what the emulator read was the demo's own copy.
*   **A very large text.** That a text too large for the system to carry is refused was not tried. What is seen in the source is that the service's error is thrown as a `RuntimeException`.
*   **The quiet versions on a device.** That the system does not show a copy itself on Android 12L and below was seen only in what the trait says on those runtimes, not on a device.
*   **The label in the system's preview.** The emulator's preview showed the text; whether and where the label is shown was not looked at.
*   **A real hardware keyboard.** Ctrl+V was sent by `adb`; a keyboard plugged into a device was not tried.
*   **TalkBack.** How a copy is announced aloud was not listened to.

## 9. Where it is in this repository {#repository toc="9. In the repository"}

:::table
| File | What |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/PantrixClipboard.kt` | `ClipboardTraits`, `currentClipboardTraits`, `LocalClipboardTraits`, `PantrixClipboard`, `rememberPantrixClipboard` |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/OnPaste.kt` | `Modifier.onPaste` |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/RecordingClipboard.kt` | The library's tests' fake clipboard |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/PantrixClipboard*Test.kt`, `OnPasteTest.kt` | The tests in section 8 |
| `ui/testing/src/main/kotlin/com/pantrixui/android/testing/TestClipboard.kt` | The clipboard of an app's tests |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/data/common/CopyButton.kt` | The copy button of the code block and the JSON view |
| `app/src/main/kotlin/com/pantrixui/android/demo/page/CodeBlock.kt` | The demo's copy button and the rule of what it says (`copyMessage`) |
| `app/src/main/kotlin/com/pantrixui/android/demo/samples/ClipboardSamples.kt` | The demo's Clipboard page |
:::

## 10. What is left open {#open}

*   The helper carries nothing but plain text, draws no paste menu and does not mark a text as sensitive (see section 5).
*   It was seen on one emulator: Android 12's message, a hardware keyboard and TalkBack were not tried (see section 8).
