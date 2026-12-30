---
title: Picking, dropping and saving files
description: This guide is about files that go between a person and an app: a document they choose, a photo they add, a file they drag in on an iPad, and a file the app made that they want to keep. It says how each is asked for, what comes back, what can go wrong, and how a test does all of it without a window of the system's.
---

## 1. The problem {#problem}

SwiftUI has a piece for each of these, and every piece works in its own way:

- `fileImporter` and `fileExporter` are modifiers with a flag. The press that opens the window and the code that takes
  the file stand in two places.
- Photos come from a second window, `PhotosPicker`, with a type of its own for what was chosen.
- What is dropped arrives as `NSItemProvider`, which lends a file for a moment and takes it back.
- What `fileImporter` gives is outside the app's own folders. It can be read only between two calls that open and close
  the access to it.
- A test cannot press a button in a window of the system's, and it cannot drag a file in from another app.

:::sketch files
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| Name | Module | What it does |
| :--- | :--- | :--- |
| `PantrixFileDrop` | `PantrixComponents` | A zone that opens the picker when it is pressed, takes what is dropped on it, and sorts out what does not fit |
| `PantrixFileItem` | `PantrixComponents` | The row of a file: name, size, progress, error, a cross |
| `@Environment(\.pantrixFilePicker)` | `PantrixFoundation` | The system's window for choosing, for a button of the app's own |
| `fileDropTarget(enabled:onOver:onFiles:)` | `PantrixFoundation` | Dropping on any view |
| `@Environment(\.pantrixFileSaver)` | `PantrixFoundation` | The system's window for keeping a file |
| `PantrixFile` | `PantrixFoundation` | A file: name, size, kind, and its content when it is asked for |
| `PantrixFileType` | `PantrixFoundation` | A kind of file |
:::

A file is a `PantrixFile` in all of them, wherever it came from. None of the windows needs a permission or an entry in
`Info.plist`: the person chooses, and the app gets what they chose and no more.

## 3. A zone for attachments {#a-zone-for-attachments}

```swift
struct Attachments: View {
    @State private var attachments: [PantrixFile] = []
    @State private var refused: [PantrixRejectedFile] = []

    var body: some View {
        PantrixFileDrop(
            accept: [.pdf, .images],
            multiple: true,
            maxSize: 10_000_000,
            supportingText: refused.isEmpty
                ? String(localized: "PDF or a picture, each at most 10 MB") : message(for: refused),
            error: !refused.isEmpty,
            tagKey: "attachments"
        ) { files in
            attachments += files
            refused = []
        } onRejected: { files in
            refused = files
        }
        ForEach(attachments, id: \.self) { file in
            PantrixFileItem(name: file.name, size: file.size, tagKey: file.name) {
                attachments.removeAll { $0 == file }
            }
        }
    }
}
```

- **The zone keeps nothing.** The app holds the files and shows them as rows under the zone.
- **Both closures may be called for one choice.** `onFiles` runs first with the files that fit, then `onRejected` with
  the others. That is why the example clears the old message in the first and sets the new one in the second.
- **The reason is the zone's, the sentence is the app's.** Each `PantrixRejectedFile` has its `file` and a `reason`:

```swift
func message(for refused: [PantrixRejectedFile]) -> String {
    refused.map { file in
        switch file.reason {
        case .type: String(localized: "This kind is not taken: \(file.file.name)")
        case .size: String(localized: "Too large: \(file.file.name)")
        case .count: String(localized: "Only one file is taken: \(file.file.name)")
        }
    }
    .joined(separator: " · ")
}
```

- **VoiceOver** finds the zone as one button. After a choice it is told how many files were taken and how many were not,
  in the reader's language. With `error` the supporting text is read as the zone's value.
- **Words.** `label`, `actionLabel` and `dragOverLabel` are the zone's three lines: what it says first, what it says of
  dropping, and what it says while a file is held over it. Left out, they are the theme's, in the reader's language.
- **A form that is being sent** disables the zone with `.disabled(true)`. It is not pressed then, and takes nothing that
  is dropped.

A row shows more than a name. `progress`, from 0 to 1, draws a line under it; `error` stands in the place of the size,
in the danger colour. A long name is cut in its middle, so that its extension stays in sight.

```swift
PantrixFileItem(
    name: upload.file.name,
    size: upload.file.size,
    progress: upload.isDone ? nil : upload.share,
    error: upload.hasFailed ? String(localized: "Could not be sent") : nil,
    tagKey: upload.file.name
) {
    cancel(upload)
}
```

## 4. Kinds and sizes {#kinds-and-sizes}

### 4.1. Kinds

:::table
| `PantrixFileType` | Which files |
| :--- | :--- |
| `.any` | Every file |
| `.images`, `.videos`, `.audio` | `image/*`, `video/*`, `audio/*`, and the extensions people know them by |
| `.pdf` | PDF documents |
| `.text` | `text/*`: plain text, CSV, Markdown, logs |
| `PantrixFileType("application/json", extensions: ["json"])` | A kind of the app's own |
:::

- A file is of a kind when its MIME type fits **or** its extension is in the list. Giving both catches a file whose type
  nobody knows.
- An extension is written without its dot. `".json"` stops the app, as does a MIME type without its slash.
- The system's window lets a person choose what iOS knows under those kinds. Where iOS knows none of the kinds asked
  for, neither by type nor by extension, every file can be chosen. A zone still refuses the wrong ones with `.type`.
- A kind says what a file is called, not what is in it. Before an app trusts a file, it reads it as what it should be.

### 4.2. Sizes

`maxSize` is in bytes, and a megabyte is a million of them: `10_000_000` is what the row of the file writes as "10 MB".
To write a size in a sentence of the app's own use `theme.strings.fileSize(bytes)`, which follows the reader's language.

A file whose size is not known, `size == nil`, is let through. An app with a strict limit looks at the bytes again once
it has read them.

## 5. A button of the app's own {#a-button-of-the-app-s-own}

```swift
struct OfferButton: View {
    @Environment(\.pantrixFilePicker) private var picker
    @Binding var offers: [PantrixFile]

    var body: some View {
        PantrixButton(String(localized: "Choose an offer"), variant: .outline, tagKey: "pick_offer") {
            Task {
                let request = PantrixFilePickRequest(accept: [.pdf], multiple: true)
                let chosen = await picker?.pick(request) ?? []
                if !chosen.isEmpty { offers = chosen }
            }
        }
    }
}
```

- **Which window opens.** Where only pictures are asked for, the person's photos. For anything else, Files. `imagesOnly`
  of the request says which of the two it is.
- **Pictures from Files.** A screen that wants both sources offers two buttons: one asks for `[.images]`, the other for
  `[.images, .pdf]` or for `[.any]`.
- **Closed is empty.** `pick(_:)` returns no files when the person closes the window. That is no error: leave the screen
  as it was.
- **The photos window shows every photo.** Asked for PNG alone it still lets a HEIC be chosen. `PantrixFileDrop` refuses
  it; a button of the app's own checks with `request.accepts(file)`.
- **`nil` outside a theme.** `PantrixTheme` puts the picker into the environment. A view outside every theme has none.

## 6. Dropping on a view of the app's own {#dropping-on-a-view-of-the-app-s-own}

On an iPad a person drags a file from Files, Photos or Mail over this app and lets it go. `PantrixFileDrop` takes it
already. Another view takes it with `fileDropTarget`:

```swift
struct Board: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isOver = false
    @State private var files: [PantrixFile] = []

    var body: some View {
        PantrixText(isOver ? String(localized: "Drop") : String(localized: "Drag files here"))
            .frame(maxWidth: .infinity, minHeight: 160)
            .background(isOver ? theme.colors.primary.container : theme.colors.surface, in: theme.shapes.md)
            .contentShape(.rect)
            .fileDropTarget {
                isOver = $0
            } onFiles: {
                files += $0
            }
    }
}
```

- `onOver` says `true` when something is held over the view and `false` when it leaves or is dropped. Show it: the
  person has to see where a file would land.
- Nothing is sorted out here. Every file that is dropped comes to `onFiles`, whatever it is and however many there are.
- A file that could not be loaded is left out, and `onFiles` is not called when none is left.
- Dropping is never the only way. On an iPhone there is mostly no app beside this one, and a person who uses VoiceOver
  or a keyboard does not drag. Put a button beside it, or use `PantrixFileDrop`, which is one.

## 7. Reading, and where the file is {#reading-and-where-the-file-is}

```swift
func send(_ file: PantrixFile) async throws {
    var request = URLRequest(url: URL(string: "https://example.com/attachments")!)
    request.httpMethod = "POST"
    request.setValue(file.mimeType, forHTTPHeaderField: "Content-Type")
    if let url = file.url {
        _ = try await URLSession.shared.upload(for: request, fromFile: url)
    } else {
        _ = try await URLSession.shared.upload(for: request, from: try await file.readBytes())
    }
}
```

- `readBytes()` reads the whole file into memory, away from the main thread. It throws where the file is gone or cannot
  be read.
- `url` is the file on the disk, for what reads in parts: an upload, a film, a PDF of a thousand pages. It is `nil` for
  a file the app made in memory with `PantrixFile(name:data:)`.

### 7.1. Chosen files are copies

What comes from the picker, the photos or a drop is a **copy** in the app's temporary folder. The original is not
changed by the app, and there is no access to open and close around it. Two things follow:

- **A file that has to stay is moved.** iOS empties the temporary folder when it wants to.
- **A large file that is done with is deleted.** The library takes its copies of photos and dropped files away after a day,
  as the next one is made. Until then they take room.

```swift
/// Moves a chosen file to where the app keeps its own.
func keep(_ file: PantrixFile) throws -> PantrixFile {
    guard let url = file.url else { return file }
    let folder = URL.applicationSupportDirectory.appending(path: "Attachments/\(UUID().uuidString)")
    try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
    let kept = folder.appending(path: url.lastPathComponent)
    try FileManager.default.moveItem(at: url, to: kept)
    return PantrixFile(url: kept)
}
```

The folder of its own for each file lets two files have the same name.

### 7.2. Files that are opened in place

An app that works on the original, a text editor or an app that watches a folder, uses `fileImporter` or iOS's document
picker itself. The address it gets leads outside the app's folders and is **security-scoped**: it has to be opened
before anything is read, and closed afterwards. `PantrixFile` does not do that by itself.

```swift
/// Reads a file at an address that `fileImporter` gave.
func readInPlace(_ url: URL) async throws -> Data {
    let isOpened = url.startAccessingSecurityScopedResource()
    defer { if isOpened { url.stopAccessingSecurityScopedResource() } }
    return try await PantrixFile(url: url).readBytes()
}
```

Make the `PantrixFile` inside the access too: its `size` is read as it is made. To open the same file at the next start,
keep a bookmark of the address (`bookmarkData()`), not the address.

## 8. Saving a file the app made {#saving-a-file-the-app-made}

```swift
struct SaveReportButton: View {
    @Environment(\.pantrixFileSaver) private var saver
    @Environment(\.pantrixSnackbars) private var snackbars
    let csv: String

    var body: some View {
        PantrixButton(String(localized: "Save the report"), tagKey: "save_report") {
            let report = PantrixFile(name: "report.csv", data: Data(csv.utf8))
            Task {
                switch await saver?.save(report) ?? .failed {
                case .saved: await snackbars?.show(String(localized: "Report saved"), tone: .success)
                case .cancelled: break
                case .failed: await snackbars?.show(String(localized: "The report was not saved"), tone: .danger)
                }
            }
        }
    }
}
```

iOS's window opens, and the person chooses the place in it, on the device or in a cloud folder.

:::table
| `PantrixFileSaveResult` | What happened | What to say |
| :--- | :--- | :--- |
| `.saved` | The file is where the person put it | That it was saved. Where is not told to the app |
| `.cancelled` | The person closed the window | Nothing |
| `.failed` | The file could not be read or prepared, or there is no window to show anything over | That it was not saved |
:::

- The kind is read from the name's extension. Give `mimeType` only where the extension does not say it.
- A slash in the name becomes a hyphen: a date in a name is better written `2026-10-29` than `29/10/2026`.
- Saving keeps the file in Files. To send it to another app, share it: [the guide to sharing](/docs/guides/sharing). A chart
  makes its own file: [the guide to exporting a chart](/docs/guides/chart-export).

## 9. When something goes wrong {#when-something-goes-wrong}

:::table
| What happened | What the app gets | What to do |
| :--- | :--- | :--- |
| The person closed the window | No files, or `.cancelled` | Leave the screen as it was |
| A file of the wrong kind, too large, or one too many | `onRejected`, with the reason | Say which file and why, under the zone |
| A photo or a dropped file could not be loaded, as one still in the cloud with no network | The others, without it | Compare the number where it matters |
| The file is gone or cannot be read later | `readBytes()` throws | Show it in the file's row: `error` |
| The file could not be kept | `.failed` | Say so, and leave the button there to try again |
:::

## 10. Pitfalls {#pitfalls}

- **Holding the bytes of every file.** Keep the `PantrixFile` in the state and read it when it is sent. Bytes that are
  kept beside it take memory for as long as the screen is there.
- **Keeping `file.url` in a database.** The copy is temporary, and the app's folders get another path with an update.
  Move the file first, and keep its place inside the folder.
- **The name as an identity.** Two photos can both be `IMG_0001.jpeg`. Give each attachment an identifier of its own
  where the list can hold both.
- **Taking a photo.** The photos window shows the pictures that are there. A camera of its own is the app's work, with
  its own permission.
- **Names in the analytics.** The library reports how many files were taken and refused, never what they are called.
  Keep it so in the app's own events.

## 11. Testing {#testing}

`PantrixTestTheme` stands in for all of the system's windows. A test that chooses or saves hands over its own picker and
saver:

```swift
let picker = PantrixTestFilePicker(files: [PantrixFile(name: "offer.pdf", data: Data(count: 48_000))])
let saver = PantrixTestFileSaver(result: .cancelled)
let screen = PantrixTestTheme(filePicker: picker, fileSaver: saver) { OfferScreen() }
```

How a test shows `screen` and presses its buttons is in [the guide to testing](/docs/guides/testing).

:::table
| Stand-in | What it gives | What it keeps |
| :--- | :--- | :--- |
| `PantrixTestFilePicker` | The files that fit the request, one where one is asked for. With no files it is a window the person closed | `requests`: what the screen asked for |
| `PantrixTestFileSaver` | The `result` the test gave | `files`: every file that was to be saved |
:::

`PantrixTestFilePicker` gives only what fits the request. A file that is too large reaches a zone's `onRejected` through
it, and one of the wrong kind does not. To see that message too, give the zone a picker that lets everything through:

```swift
struct UnfilteredPicker: PantrixFilePicker {
    func pick(_ request: PantrixFilePickRequest) async -> [PantrixFile] {
        [PantrixFile(name: "notes.txt", data: Data("a".utf8))]
    }
}
```

What is done with a file is tested without a screen, since a `PantrixFile` can be made in memory:

```swift
import Testing

@MainActor
struct MessageTests {
    @Test func `a file that is too large is named`() {
        let film = PantrixFile(name: "film.mov", data: Data(count: 12))
        let said = message(for: [PantrixRejectedFile(film, reason: .size)])
        #expect(said.contains("film.mov"))
    }
}
```

Dropping needs no test of its own where `onFiles` calls the same function as the picker. In a UI test and in a preview
give the screen a picker with `.environment(\.pantrixFilePicker, …)`, as the page of the demo does. The zone's tag is
`FileDrop_<tagKey>`, a row's `FileItem_<tagKey>`, and its cross `FileItem_<tagKey>.IconButton_remove`.

## 12. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| A file in memory and on the disk, kinds by type and by extension, when the photos are opened | `FileTests` |
| Copies of files that are lent or kept: their names, and a name that would lead out of its folder | `TemporaryFileTests` |
| What keeping a file comes to: saved, closed, and a file that is gone | `FileSaverTests` |
| The zone: kind, size and number, the press, the error, disabled, its colours; the row and its cross | `FileDropTests` |
| The stand-ins, and that the test theme hands them to a screen | `TestingTests` |
:::

The system's own windows, a drop from another app and the photos of a device are in no test: they are tried by hand.

The demo has two pages: "File Drop", with attachments, a profile picture and the reasons a file is refused, and "Files",
with the picker, dropping and saving without a component, and a screen that is given a picker and a saver of its own.
