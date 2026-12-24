---
title: Sending a text to another app
description: Why, in an Android app on Jetpack Compose, sending a text or a link to another app, a message, a mail, a note, is a step out of the composition into the system's chooser, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it is seen the same way in every Jetpack Compose app that says "Send with another app".
---

What is said of Android rests on the documentation of `Intent.createChooser` and `Intent.ACTION_SEND`, or was seen in a test that runs in this repository; what was seen where is written in section 6.

## 1. The problem {#problem}

:::aside sharing
### Symptom

*   A "Send" button needs a `Context` to start the chooser from, and a composable reaches one only through `LocalContext`.
*   The chooser does not tell the app what its reader chose: a screen that says "Sent" says what it does not know.
*   A chooser started from a context that is no activity's needs `FLAG_ACTIVITY_NEW_TASK`, or Android refuses it.
*   A test that presses the button either opens the system's chooser or can check nothing.
:::

### Cause

*   **The chooser is the system's.** It is an `Intent` started from a `Context`, outside what Compose draws: a composable cannot draw it, and a test of the composition does not see it.
*   **What it answers is little.** `startActivity` returns at once; the app knows that the chooser was started, or that it could not be, and nothing of what was chosen.

## 2. The solution {#fix}

:::table
| # | Piece | What it gives |
| :--- | :--- | :--- |
| 1 | **One interface, the screen's sheet, and Android's chooser behind it** | The button is written once, and reads its sheet from the composition |
| 2 | **None where a test or a preview gives none** | The screen offers to copy in place of sending |
| 3 | **One type of result** | Shown, closed, shared or not shown: the screen reads what can be known |
| 4 | **A sheet of the test's own** | No system chooser opens, and what was sent is read |
:::

## 3. With Pantrix {#with}

### 3.1. The sheet

`rememberShareSheet()` is in `com.pantrixui.android:foundation` (`com.pantrixui.android.foundation.platform`). It gives a `ShareSheet`, or `null` where a test or a preview gives none:

```kotlin
val sheet = rememberShareSheet()
val clipboard = rememberPantrixClipboard()
val scope = rememberCoroutineScope()
if (sheet != null) {
    PantrixButton(
        text = appWords.sendWithAnotherApp,
        onClick = { sheet.share(link, title = documentName) { result -> onShared(result) } },
        tagKey = "send"
    )
} else {
    // Where no sheet is given: copying the link.
    PantrixButton(text = appWords.copyLink, onClick = { scope.launch { clipboard.copyText(link) } }, tagKey = "copy")
}
```

:::table
| What | How Android does it |
| :--- | :--- |
| The sheet | The system's chooser, `Intent.ACTION_SEND` with `text/plain`, started from the composition's context |
| The title | The subject (`EXTRA_SUBJECT`), which a mail takes, and the chooser's heading |
| `ShareResult` | `Started`: the chooser does not say what its reader chose; `Failed` where no app takes a text, or the system refused it |
:::

*   **A link is sent as its text.** Every app the chooser lists takes it so.
*   **The result is `Started`.** "Sent" is not said: the reader may have closed the chooser. `Shared` and `Cancelled` are what a sheet of the app's own may say.

### 3.2. Testing

`PantrixTestTheme` gives the screen a `TestShareSheet` of its own: no system chooser opens. A test that reads what was sent gives its own inside the theme, and a test of a screen without a sheet gives none:

```kotlin
val sheet = TestShareSheet()
setContent {
    PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides sheet) { ShareScreen(link) } }
}
onPantrixNode("Button", "send").performClick()
assertEquals(listOf(SharedText(link, title = "Orders")), sheet.shared)

// The screen with no sheet, which copies the link:
setContent { PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides null) { ShareScreen(link) } } }
onPantrixNode("Button", "copy").assertExists()
```

`TestShareSheet(result = ShareResult.Cancelled)` answers as a reader who closes the sheet.

## 4. Without Pantrix {#without}

In a project without the library the screen starts the chooser itself:

:::table
| Step | Call | Mind |
| :--- | :--- | :--- |
| The intent | `Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)` | `putExtra(Intent.EXTRA_SUBJECT, title)` for a mail's subject |
| The chooser | `context.startActivity(Intent.createChooser(intent, title))` | Outside an activity it needs `FLAG_ACTIVITY_NEW_TASK` |
| A failure | `ActivityNotFoundException` | No app on the device takes the text |
:::

## 5. Pitfalls {#pitfalls}

*   **"Sent" is not said.** The chooser does not tell the reader's choice; a screen does not show `Started` as a success.
*   **A context that is no activity's.** A chooser started from the application's context needs `FLAG_ACTIVITY_NEW_TASK`; Pantrix starts it from the composition's own, the activity's.
*   **A file is another matter.** Sharing a file needs a `FileProvider` in the manifest and a `content://` address with the right to read it; its pieces are in section 3 of [the chart export guide](/docs/guides/chart-export).

## 6. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| The sheet given is the screen's, and none where none is given; the chooser's `ACTION_SEND` intent, `text/plain`, the text, the subject and the chooser's heading; no subject for a text without a title; `Started` | `ui/foundation/src/test/.../platform/ShareSheetTest.kt` (Robolectric) |
| `TestShareSheet` and the test theme's own sheet | `ui/testing/src/test/.../TestDoublesTest.kt`, `PantrixTestThemeTest.kt` |
:::

### Looked at by hand

*   **On the Android emulator (API 34, 2026-11-27):** the Maestro flow of the demo's Clipboard page passed through "Sending to another app": its card and its code. The flow does not open the system's chooser.

### Not verified

*   The chooser opened by hand from the demo, and its heading on Android 14 and newer.

## 7. Where it is in this repository {#repository toc="7. In the repository"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/ShareSheet.kt`.
*   `ui/testing/src/main/kotlin/com/pantrixui/android/testing/TestShareSheet.kt`.
*   The demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/ClipboardSamples.kt` ("Sending to another app").
