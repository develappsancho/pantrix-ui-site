---
title: Sending a text or a file to another app
description: Why, in Compose Multiplatform, sending a text, a link, a picture or a file to another app, a message, a mail, a note, is other code on each platform, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it is seen the same way in every Compose Multiplatform app that says "Send with another app".
---

What is said of the platforms rests on the documentation of Android's `Intent.createChooser`, UIKit's `UIActivityViewController` and the browsers' Web Share API (`navigator.share`), or was seen in a test that runs in this repository; what was seen where is written in section 6.

## 1. The problem {#problem}

:::aside sharing
### Symptom

*   A "Send" button cannot be written in common code: Compose's common API has no share sheet.
*   The app writes an `expect`/`actual` of its own for each platform: an `Intent` on Android, a view controller on iOS, `navigator.share` on the web; the desktop has nothing like it.
*   On an iPad `UIActivityViewController` opens as a popover; where it is not told what it opens from, the app crashes.
*   Firefox on a desktop has no `navigator.share`, and every browser refuses a share called outside a press.
*   A file is handed over as a `Uri` on Android: until an app declares a `FileProvider` and a file of paths in its manifest, nobody else can read it.
*   A test that presses the button either opens the system's sheet or can check nothing.
:::

### Cause

*   **The share sheet is the platform's.** Each takes its own type and opens from its own place: Android from a `Context`, iOS from the view controller on top, a browser from inside a press.
*   **What it answers differs too.** Android's chooser does not tell the app what its reader chose; iOS says completed or closed once the sheet has closed; a browser resolves a promise, or rejects it with `AbortError` where the sheet was closed and `NotAllowedError` where it refused.

## 2. The solution {#fix}

:::table
| # | Piece | What it gives |
| :--- | :--- | :--- |
| 1 | **One common interface, and its implementation for each platform** | The button is written once in common code |
| 2 | **None where there is none** | The desktop and a browser without `navigator.share` offer to copy in place of sending |
| 3 | **One type of result** | Shared, closed, shown or not shown: the screen reads it the same way on every platform |
| 4 | **A sheet of the test's own** | No system sheet opens, and what was sent is read |
| 5 | **The library's own provider** | On Android a file is lent with nothing for the app to declare |
:::

## 3. With Pantrix {#with}

### 3.1. The sheet

`rememberShareSheet()` is in `com.pantrixui:foundation` (`com.pantrixui.foundation.platform`). It gives a `ShareSheet`, or `null` on a platform without one:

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
    // On the desktop and in a browser without navigator.share: copying the link.
    PantrixButton(text = appWords.copyLink, onClick = { scope.launch { clipboard.copyText(link) } }, tagKey = "copy")
}
```

:::table
| Platform | Sheet | `ShareResult` |
| :--- | :--- | :--- |
| Android | The system's chooser, `Intent.ACTION_SEND` with `text/plain`; the title is the subject (`EXTRA_SUBJECT`) and the chooser's heading | `Started`: the chooser does not say what its reader chose |
| iOS | `UIActivityViewController`; on an iPad a popover with no arrow in the middle of the window; the title is a mail's subject | `Shared` or `Cancelled` |
| Web | `navigator.share`, the title the page's title | `Shared`; `Cancelled` where it was closed; `Failed` where it was refused |
| Desktop | None: `rememberShareSheet()` gives `null` | — |
:::

*   **A link is sent as its text.** Every app the sheet lists takes it so.
*   **A press on the web.** `share` is called from a button's `onClick`, with no wait in between: a browser refuses a sheet no press asked for.
*   **The result may be `Started`.** On Android "sent" is not said: the reader may have closed the sheet.

### 3.2. A picture or a file

The form of `share` that takes files takes `PantrixFile`s, with a text and a title beside them: a picture the app made in memory, the file a chart exports, a file the user chose.

```kotlin
val sheet = rememberShareSheet()
val saver = rememberFileSaver()
val card = PantrixFile(name = "result.png", bytes = png)
if (sheet != null && sheet.takesFiles) {
    PantrixButton(
        text = appWords.share,
        onClick = { sheet.share(files = listOf(card), text = "$words $link") { result -> onShared(result) } },
        tagKey = "share"
    )
} else {
    // On the desktop and in a browser whose sheet takes no files: saving the picture.
    PantrixButton(text = appWords.save, onClick = { saver.save(card) { result -> onSaved(result) } }, tagKey = "save")
}
```

:::table
| Platform | How the files go | `takesFiles` |
| :--- | :--- | :--- |
| Android | Each is copied to the cache under its own name and lent by an address of the library's provider: `ACTION_SEND`, and `ACTION_SEND_MULTIPLE` for several | `true` |
| iOS | By their addresses: a file in memory is first written to the temporary folder, and taken away once the sheet has closed | `true` |
| Web | As the browser's own `File`, `navigator.share({ files, text, title })` | What `navigator.canShare` says |
| Desktop | No sheet | — |
:::

*   **There is nothing to declare on Android.** `foundation`'s manifest adds a provider to the app: `<the app's id>.com.pantrixui.shared`. It is not exported (`exported="false"`), opens only its own folder of the cache, and a file is read only by the app the reader chose, only by the address it was given. Its class is the library's own: it does not clash with a `FileProvider` of the app's. An app that never shares a file can take it out in its manifest with `tools:node="remove"`.
*   **The copies stay for a day.** The app that took a file may read it long after the sheet has closed, as a mail that is a draft does. Each share takes away the copies older than a day.
*   **A text and a file together are a request.** Some apps take both and some only one: a link that matters can stand on the picture too.
*   **Kind by kind.** A browser does not share some kinds of file; the result is `Failed` then. A picture, a PDF and a text file pass.

### 3.3. Testing

`PantrixTestTheme` gives the screen a `TestShareSheet` of its own: no system sheet opens. A test that reads what was sent gives its own inside the theme, and a test of a platform without a sheet gives none:

```kotlin
val sheet = TestShareSheet()
setContent {
    PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides sheet) { ShareScreen(link) } }
}
onPantrixNode("Button", "send").performClick()
assertEquals(listOf(SharedText(link, title = "Orders")), sheet.shared)

// The desktop's screen, which copies the link:
setContent { PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides null) { ShareScreen(link) } } }
onPantrixNode("Button", "copy").assertExists()
```

`TestShareSheet(result = ShareResult.Cancelled)` answers as a reader who closes the sheet. The files sent are in `sheet.sharedFiles`, those of each share with its text and title; `TestShareSheet(takesFiles = false)` is the sheet of a browser that takes no files.

## 4. Without Pantrix {#without}

In a project without the library each platform makes its own call, and common code reaches it through an `expect fun`:

:::table
| Platform | Call | Mind |
| :--- | :--- | :--- |
| Android | `context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), title))` | Outside an activity it needs `FLAG_ACTIVITY_NEW_TASK` |
| iOS | `top.presentViewController(UIActivityViewController(listOf(text), null), true, null)` | `top` is the controller presented on top; on an iPad `popoverPresentationController` is given a `sourceView` and a `sourceRect` |
| Web | `navigator.share({ text: text, title: title })` | From inside a press; in a browser without it `typeof navigator.share` is `"undefined"` |
| Desktop | None | Copying to the clipboard |
:::

For a file the app declares the provider itself on Android; its pieces are in section 3 of [the chart export guide](/docs/guides/chart-export). On iOS `activityItems` is given the file's `NSURL`, on the web `navigator.share` an array of `File`s, once `navigator.canShare({ files })` was asked.

## 5. Pitfalls {#pitfalls}

*   **A popover with no source on an iPad.** A `UIActivityViewController` given no `sourceView` crashes the app on an iPad. Pantrix places it in the middle of the window.
*   **A share with no press.** `navigator.share` called after a wait or a network request is rejected with `NotAllowedError`: `Failed`. The text to share, and a file's bytes, are ready before the press.
*   **"Sent" is not said on Android.** The chooser does not tell the reader's choice; a screen does not show `Started` as a success.
*   **A sheet made of a function takes no files.** `ShareSheet { text, title, onResult -> … }` sends texts alone: its `takesFiles` is `false`, and a file given to it is answered with `Failed`. A sheet that is to take files too implements the interface in a class.

## 6. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| The sheet given is the screen's, and none where none is given | `ui/foundation/src/commonTest/.../platform/ShareSheetTest.kt` (JVM, Android, iOS, JS, Wasm) |
| Android: the lent file's address, name, size, bytes and the grant to read it; two files of one name; what their types have in common; copies a day old taken away | `ShareSheetOnAndroidTest.kt` (Robolectric) |
| Web: the name, type and size of the `File` handed to the browser and the text beside it; a kind it refuses; a sheet that takes no files (with the test's own `navigator.canShare`) | `ShareSheetOnTheWebTest.kt` (JS, Wasm) |
| Android: the chooser's `ACTION_SEND` intent, `text/plain`, the text, the subject and the chooser's heading; no subject for a text without a title; `Started` | `ui/foundation/src/androidHostTest/.../platform/ShareSheetOnAndroidTest.kt` (Robolectric) |
| iOS: `Cancelled` in a test binary that has no application | `ui/foundation/src/iosTest/.../platform/ShareSheetOnIosTest.kt` |
| Web: the text and title handed to `navigator.share`, a text without a title; `Shared`, `Cancelled`, `Failed`; no sheet without `navigator.share` (with the test's own `navigator.share`) | `ui/foundation/src/webTest/.../platform/ShareSheetOnTheWebTest.kt` (JS, Wasm) |
| Desktop: no sheet | `ui/foundation/src/jvmTest/.../platform/ShareSheetOnTheDesktopTest.kt` |
| `TestShareSheet` and the test theme's own sheet | `ui/testing/src/commonTest/.../TestDoublesTest.kt`, `PantrixTestThemeTest.kt` |
:::

### Looked at by hand

*   **On the Android emulator (2026-11-11):** "Sending to another app" on the demo's Clipboard page: the chooser opened with the link, under the system's title ("Sharing link"); closed with the back key, the card said "The share sheet opened", not knowing the choice.
*   **In the iOS simulator (iPhone 18 Pro Max, 2026-11-11):** in the same example `UIActivityViewController` opened with the link; with "Copy" chosen the card said "Sent", and with a press outside the sheet "The sheet was closed".
*   **On the web (the built-in browser, 2026-11-11):** there was no `navigator.share`, and the button offered to copy the link. With a stand-in `navigator.share` given to the page, the button became the share button, the stand-in got the text and the title, and the card said "Sent"; with the switch on, the copy button came back.
*   **On the Android emulator (2026-12-30):** in "Sending a file" on the same page the button opened the chooser with the file under its name ("Sharing 1 file", `order-4821.csv`), and Drive and Gmail offered to take it. The library's provider was installed with the app under the app's own id.
*   **In the iOS simulator (iPhone 18 Pro Max, 2026-12-30):** in the same example the share sheet opened with the file under its name (`order-4821.csv`) and with "Save to Files".

### Not verified

*   The receiving app opening the file: no app was chosen in the chooser or the share sheet. On Android the bytes being read was tested.
*   The popover on an iPad.
*   The absence of `navigator.share` in Firefox: tested by hiding it.

## 7. Where it is in this repository {#repository toc="7. In the repository"}

*   `ui/foundation/src/commonMain/kotlin/com/pantrixui/foundation/platform/ShareSheet.kt`, and the platforms' `ShareSheet.*.kt`.
*   `ui/testing/src/commonMain/kotlin/com/pantrixui/testing/TestShareSheet.kt`.
*   Android's provider: `ui/foundation/src/androidMain/AndroidManifest.xml`, `SharedFiles.android.kt`, `res/xml/pantrix_shared_files.xml`.
*   The demo: `app/shared/src/commonMain/kotlin/com/pantrixui/cmp/demo/samples/ClipboardSamples.kt` ("Sending to another app", "Sending a file").
