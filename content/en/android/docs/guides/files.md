---
title: Picking, dropping and saving files
description: Why, in Jetpack Compose, a user's giving the app a file (by choosing it in the system's picker, or by dragging it over an area and dropping it) takes more than one call, what the library gives for it, how the file is read, and how it is tested; and the app's having a file it made saved by the user too. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app that takes files from its user or gives them files.
---

What is said here of Compose was read in the sources of Compose UI 1.13.0 (`DragAndDrop.kt`, `DragAndDrop.android.kt`). What was seen in a test or on the emulator, and what could not be verified, is written apart in section 8.

## 1. The problem {#problem}

:::aside files
### Symptom

*   Compose has no file picker. Behind a "Choose a file" button there is an activity's result: the documents' picker (`ACTION_OPEN_DOCUMENT`) or the photo picker, each registered with the activity and answered later.
*   The file chosen is a content `Uri`. Its name, its size and its type are asked of its provider; its bytes are read through the `ContentResolver`.
*   For dropping, Compose has `Modifier.dragAndDropTarget`, but the `DragAndDropEvent` it gives wraps Android's `DragEvent`: the files are the `Uri`s in its `ClipData`, and another app's cannot be read without asking for the right while the drop lasts.
*   There is no window for saving either: an activity's result that asks for a new document (`ACTION_CREATE_DOCUMENT`), whose answer is a place to write the bytes to.
*   Dragging a file in needs another app beside this one, in a split screen or a window of its own: on a phone there is most often nothing to drag. An area that takes files by dropping alone cannot be used on a phone or with a keyboard.
:::

### Cause

:::table
| Job | What Android gives | What the app has to do |
| :--- | :--- | :--- |
| Choosing | `ActivityResultContracts.OpenDocument`, `OpenMultipleDocuments`, `PickVisualMedia`, `PickMultipleVisualMedia` | Register a launcher with the activity, open it inside a press, and take the answer when it comes |
| Reading | A content `Uri` | Ask the provider for its name and size (`OpenableColumns`), for its type (`getType`), and open its bytes (`openInputStream`) off the main thread |
| Dropping | `DragAndDropEvent.toAndroidDragEvent()`: a `DragEvent` | Read the `Uri`s in the items of `clipData`; for another app's, `Activity.requestDragAndDropPermissions(event)` while the drop lasts |
| Saving | `ActivityResultContracts.CreateDocument(mimeType)` | Register it, open it with a name, and write the bytes to the `Uri` that comes, off the main thread |
:::

## 2. The solution: five parts {#fix}

In foundation (`com.pantrixui.android.foundation.files`):

1.  **`PantrixFile`**: its name, its size (`null` where it is not known), its MIME type and `suspend fun readBytes()`. Nothing is read until `readBytes` is called. Android's own address is there too: `file.uri`. For tests and for files the app makes itself it has a builder from memory: `PantrixFile(name, bytes, mimeType)`.
2.  **`PantrixFileType`**: a MIME type (its subtype may be `*`) and extensions. The ready ones: `Any`, `Images`, `Videos`, `Audio`, `Pdf`, `Text`. A file fits a type when its MIME type fits **or** its extension is in the list; a file whose type its provider does not say is known by its name too.
3.  **`FilePicker` and `rememberFilePicker()`**: `pick(FilePickRequest(accept, multiple)) { files -> … }`. It opens the system's documents' picker; where only images are asked for (`FilePickRequest.imagesOnly`), the photo picker. None asks for a permission. `FilePicker` is an interface of one method: a test gives its own picker. Where **`LocalFilePicker`** gives a picker, `rememberFilePicker()` returns it in place of the system's: a test or a preview gives all the areas of a screen the same picker at once.
4.  **`Modifier.fileDropTarget(enabled, onOver) { files -> … }`**: turns what is dropped into a list of `PantrixFile`, and asks the activity for the right to read another app's. `onOver` says `true` when something that may hold files comes over it, and `false` when it leaves.
5.  **`FileSaver` and `rememberFileSaver()`**: `save(file) { result -> … }`. It opens the system's window for a new document, writes the file where the user chooses and says what became of it (`FileSaveResult`). `LocalFileSaver` gives a screen a saver of its own.

In the components (`com.pantrixui.android.components.elements.filedrop`), **`PantrixFileDrop`** (the area that opens the picker when pressed, takes what is dropped on it, and screens what comes by type, size and number) and **`PantrixFileItem`** (the row of a file taken) stand on these.

## 3. With Pantrix {#with}

### 3.1. A form's attachments

```kotlin
var attachments by remember { mutableStateOf(emptyList<PantrixFile>()) }
var refused by remember { mutableStateOf(emptyList<RejectedFile>()) }

PantrixFileDrop(
    onFiles = { files -> attachments += files },
    accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images),
    multiple = true,
    maxSize = 10_000_000,
    onRejected = { refused = it },
    supportingText = if (refused.isEmpty()) "A PDF or an image, 10 MB at most" else "Not taken: ${refused.first().file.name}",
    error = refused.isNotEmpty(),
    tagKey = "attachments"
)
attachments.forEach { file ->
    PantrixFileItem(name = file.name, size = file.size, onRemove = { attachments -= file })
}
```

*   The area holds no state: the app keeps what is taken and lays it out as rows.
*   What does not fit goes to `onRejected` with its reasons (`FileRejection.Type`, `Size`, `Count`); what is said of it is the app's.
*   TalkBack is told, politely, how many files were taken and how many were not.

### 3.2. Reading the file

```kotlin
scope.launch {
    val bytes = file.readBytes() // off the main thread
    upload(file.name, file.mimeType, bytes)
}
```

Whoever wants to read a large file as a stream uses Android's own address: `context.contentResolver.openInputStream(file.uri!!)`.

### 3.3. Without the area

An app with a design of its own can use foundation's parts alone:

```kotlin
val picker = rememberFilePicker()
var over by remember { mutableStateOf(false) }
Box(
    Modifier
        .fileDropTarget(onOver = { over = it }) { files -> attach(files) }
        .clickable { picker.pick(FilePickRequest(listOf(PantrixFileType.Images))) { attach(it) } }
)
```

### 3.4. Having a file saved

Giving the user a file the app made (a theme's file, a report, a chart's picture) is picking's other way round: the user chooses its place and its name, and the app writes it there.

```kotlin
val saver = rememberFileSaver()
PantrixButton(
    text = stringResource(R.string.download_theme),
    onClick = {
        saver.save(PantrixFile("Theme.kt", source.encodeToByteArray(), "text/plain")) { result ->
            message = when (result) {
                FileSaveResult.Saved -> saved
                FileSaveResult.Cancelled -> null
                FileSaveResult.Failed -> failed
            }
        }
    },
    tagKey = "download"
)
```

*   The window for a new document opens (`ACTION_CREATE_DOCUMENT`): the user chooses the provider, the folder and the name. No permission is asked for.
*   `onResult` is called once, on the main thread: `Saved`, `Cancelled` or `Failed`.
*   Where `LocalFileSaver` gives a saver, `rememberFileSaver()` returns it, as `LocalFilePicker` does.

## 4. Without Pantrix {#without}

What follows are the shortest forms that can be copied into a project without the library; Pantrix's code (`ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/files/`) does the same with its tests and its edge cases.

**The picker** (`androidx.activity`'s `activity-compose`):

```kotlin
val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> /* … */ }
launcher.launch(arrayOf("application/pdf", "image/*"))
// Images alone: ActivityResultContracts.PickVisualMedia(), PickVisualMediaRequest(PickVisualMedia.ImageOnly)
```

**Dropping:**

```kotlin
Modifier.dragAndDropTarget(
    shouldStartDragAndDrop = { event -> event.toAndroidDragEvent().clipDescription?.hasMimeType("*/*") == true },
    target = object : DragAndDropTarget {
        override fun onDrop(event: DragAndDropEvent): Boolean {
            val drag = event.toAndroidDragEvent()
            activity.requestDragAndDropPermissions(drag) // while the drop lasts
            val uris = (0 until drag.clipData.itemCount).mapNotNull { drag.clipData.getItemAt(it).uri }
            return uris.isNotEmpty()
        }
    }
)
```

**Saving:**

```kotlin
val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
    if (uri != null) scope.launch(Dispatchers.IO) { resolver.openOutputStream(uri)?.use { it.write(bytes) } }
}
launcher.launch("note.txt")
```

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **Reading as a stream.** `readBytes()` takes the whole file into memory. For a stream, Android's own address is used (3.2).
*   **The camera.** The photo picker shows the user's pictures; it does not have a photo taken there and then.
*   **The share sheet.** `FileSaver` writes the file where the user chooses; it does not give it to Android's share sheet (to add it to a message, an email). `ShareSheet.share(files = …)` opens that (the [sharing](/docs/guides/sharing) guide, 3.2).
*   **A lasting permission.** The read permission of a file chosen lasts while the app runs; it is not made lasting with `takePersistableUriPermission`.
*   **A result that comes when the activity is built again.** If Android kills the activity and builds it again while the picker is open, the result comes to the new registration, but since there is no `onPicked` waiting it is let go.
*   **Checking the type while dragging.** The area does not tell apart what does not fit while it is dragged; it refuses it when it is dropped.

## 6. Testing {#testing}

*   **Replacing the picker.** `PantrixFileDrop(picker = …)` takes a test's picker: `FilePicker { request, onPicked -> onPicked(listOf(PantrixFile("a.pdf", bytes))) }`. The types and the number asked for are read in `request`. Apps test their own forms this way too.
*   **The whole screen's picker.** A test whose areas stand deep in a screen writes `CompositionLocalProvider(LocalFilePicker provides picker) { Screen() }` rather than giving the picker one by one: every place that calls `rememberFilePicker()`, `PantrixFileDrop`'s default among them, takes that picker, and the system's picker does not open.
*   **Replacing the saver.** `CompositionLocalProvider(LocalFileSaver provides saver) { Screen() }`: every place that calls `rememberFileSaver()` takes that saver, and no window opens. The test module's `TestFileSaver` keeps what is saved; `PantrixTestTheme` always gives the screen a `TestFileSaver` of its own.
*   **Dropping.** Compose's tests cannot make a drop event. The code that turns what is dropped into files is tested with made-up `ClipData` and `ClipDescription`.
*   **The system's pickers.** Robolectric keeps the intent the activity started and gives the system's answer (`shadowOf(activity).nextStartedActivityForResult`, `receiveResult`): the action the picker opens, its MIME types and the files that come are tested so. Saving's window for a new document is tested so too: the type asked for and the name offered, the bytes written where the user chose, the window closed and a place that cannot be written.

## 7. Pitfalls {#pitfalls}

*   **The window needs a `ComponentActivity`.** The picker and the saver use the activity's register of results; in an activity that keeps no results they stop with an error that says so.
*   **The photo picker's names.** By Android's privacy, a picture that comes from the photo picker may carry a media number as its name (`1000000648.png`), not the name it was saved under.
*   **Another app's drop.** Without `requestDragAndDropPermissions` while the drop lasts, the `Uri`s of another app's drop cannot be read; Pantrix asks for it in `onDrop`.
*   **Cutting in the middle.** A file's row writes its name with `TextOverflow.MiddleEllipsis`, which Compose cuts in the middle where the room ends, `Quarterly rep…2026.pdf`, so that its extension shows; TalkBack is told the full name. A `PantrixText` of one line takes the same `overflow`, and `TextOverflow.StartEllipsis` to be cut at its start.

## 8. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| Matching types, the MIME table, the file in memory, the picker's request | `PantrixFileTest`, `PantrixFileTypeTest`, `FilePickRequestTest` (`ui/foundation`) |
| The documents' and the photo picker, the kinds asked for, one document or several, a closed picker, the picker `LocalFilePicker` gives taking their place | `FilePickerTest` (`ui/foundation`) |
| The window for a new document: the bytes written where it gives, closed without a place, a place that cannot be written, the saver `LocalFileSaver` gives | `FileSaverTest` (`ui/foundation`) |
| The kinds of a drag of files, the addresses of a drop | `FileDropTargetTest` (`ui/foundation`) |
| The area: press and keyboard, screening, words, announcement, analytics; the row; cutting in the middle; colours; styles | `FileDropTest`, `FileScreeningTest`, `FileItemTest`, `MiddleCutTest`, `FileDropColorsTest`, `FileDropStyleTest` (`ui/components`) |
:::

The tests run under Robolectric (`testDebugUnitTest`).

### Seen on the emulator

On the Android emulator (API 34, 2026-11-27), on the demo's Files page:

*   "Having a file chosen" opened the system's documents' picker; among its recent files it listed the PDF and not the text file that stood beside it in Downloads. The PDF chosen was written underneath with its name.
*   "Having a file saved" opened the window for a new document in Downloads, with the file's name (`note.txt`); the back key closed it, and the line said `Cancelled`.
*   The size of the file chosen was written as `1 KB` for 193 bytes, by the example's own sum; the example now writes it with `PantrixStrings.fileSize`.

### Not verified

*   Dropping from another app in a split screen, and the right asked for it.
*   The photo picker's names.
*   Saving's `Saved`: the window was closed, not used to write.
*   TalkBack's reading of the area and of the rows.

## 9. Where it is in this repository {#repository toc="9. In the repository"}

*   Foundation: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/files/` (`PantrixFile.kt`, `PantrixFileType.kt`, `FilePicker.kt`, `FileDropTarget.kt`, `FileSaver.kt`).
*   Components: `ui/components/src/main/kotlin/com/pantrixui/android/components/elements/filedrop/`, the name's row in `FileItem.kt`.
*   Words: `chooseFiles`, `orDropHere`, `dropToAdd`, `filesAdded`, `filesRejected`, `fileSize` in `PantrixStrings`.
*   The demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/FileDropSamples.kt`, `FilesSamples.kt`.

## 10. What is left open {#open}

Reading as a stream, the camera, checking the type while dragging, and dropping from another app on a device.
