---
title: Sharing
description: This guide is about handing something from an app to another one: a link that goes into a message, an address that goes into a note, a report that is sent by mail. iOS has one window for it, the share sheet. The guide says how the library opens it for a text and for a file, what is known afterwards, where it stands on an iPad, and how a test does it without the sheet.
---

## 1. The problem {#problem}

SwiftUI has `ShareLink`, a button that opens the share sheet. It is enough for a link that is known when the screen is
drawn. It leaves three things open:

- It is a button of its own. It cannot be opened from code: after a link was asked for from a server, from the row of a
  menu, or from a `PantrixButton`.
- It does not tell the app how the sharing ended.
- A test that presses it opens the system's sheet, whose content belongs to another process and to the apps on that
  device.

Under it is UIKit's `UIActivityViewController`. It answers the first two, and asks for a view controller to stand on
and, on an iPad, for a place to point at. Without that place the app stops with an error.

:::sketch sharing
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| Name | Module | What it does |
| :--- | :--- | :--- |
| `@Environment(\.pantrixShareSheet)` | `PantrixFoundation` | The system's share sheet inside a `PantrixTheme`, unless a test or the app gives another, or `nil` for none |
| `share(_:title:)` | `PantrixFoundation` | Shows the sheet for a text and returns how it ended |
| `share(files:text:title:)` | `PantrixFoundation` | The same for files, with a text beside them |
| `PantrixShareResult` | `PantrixFoundation` | `.shared`, `.cancelled`, `.failed` |
| `PantrixShareSheet` | `PantrixFoundation` | The protocol, for a sheet of the app's own |
| `PantrixTestShareSheet` | `PantrixTesting` | Keeps what was shared, and opens nothing |
:::

A link is a text too. Files are in section 5.

## 3. Sharing a text or a link {#sharing-a-text-or-a-link}

```swift
struct ShareOrderButton: View {
    @Environment(\.pantrixShareSheet) private var sheet
    @Environment(\.pantrixSnackbars) private var snackbars
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Share the order"), tagKey: "share_order") {
            Task {
                let title = String(localized: "Order \(order.number)")
                if await sheet?.share(order.link, title: title) == .failed {
                    await snackbars?.show(String(localized: "The order could not be shared"), tone: .danger)
                }
            }
        }
    }
}
```

- **The text** is what the chosen app gets. A sentence with its link is one text: `"\(sentence)\n\(link)"`.
- **The title** says what it is about. The sheet shows it over the apps, and a mail takes it as its subject. Other apps
  do not get it, so nothing that matters may stand in the title alone. With `nil` the sheet shows the text itself.
- **The call waits** until the sheet is gone. Work that comes first belongs in the same `Task`: ask the server for the
  link, then share it.

### 3.1. What the result says

:::table
| `PantrixShareResult` | What happened | What to say |
| :--- | :--- | :--- |
| `.shared` | The person chose something in the sheet and it was done | Mostly nothing |
| `.cancelled` | The person closed the sheet | Nothing |
| `.failed` | The chosen app gave an error, or there is no window to show the sheet over | That it could not be shared |
:::

`.shared` does not mean "sent". Copying is in the sheet too, and so is keeping the text in a note. The app is not told
which of them the person chose. A message such as "Your invitation was sent" says more than the app knows.

### 3.2. Where there is no sheet

The environment's value is optional. It is `nil` outside every `PantrixTheme`, and where the app or a test gives none on
purpose: an app on a shop's counter has nobody's messages to send from. A screen that can be there offers to copy:

```swift
struct ShareOrCopy: View {
    @Environment(\.pantrixShareSheet) private var sheet
    @Environment(\.pantrixClipboard) private var clipboard
    let link: String

    var body: some View {
        if let sheet {
            PantrixButton(String(localized: "Send with another app"), tagKey: "send_link") {
                Task { _ = await sheet.share(link, title: nil) }
            }
        } else {
            PantrixButton(String(localized: "Copy the link"), variant: .outline, tagKey: "copy_link") {
                Task { _ = await clipboard.copyText(link) }
            }
        }
    }
}
```

`.environment(\.pantrixShareSheet, nil)` around a part of the app takes the sheet away there. What to say after a copy
is in [the guide to the clipboard](/docs/guides/clipboard).

## 4. On an iPad {#on-an-ipad}

On an iPhone the sheet comes up from the bottom. On an iPad iOS shows it as a popover, and a popover points at
something. The library does not know which button opened it, so it shows the popover in the **middle of the window**,
without an arrow. Nothing has to be given for it, and the app does not stop with the error that
`UIActivityViewController` alone gives there.

A popover that opens beside its button is what a person expects of a button in a bar. Where that matters, use
`ShareLink`: iOS opens its sheet at the button itself.

```swift
ShareLink(item: order.link, subject: Text("Order \(order.number)")) {
    PantrixText(String(localized: "Share"), color: theme.colors.primary.color)
}
```

What is lost with it is section 1's list: it cannot be opened from code, it does not say how it ended, and a test cannot
stand in for it.

## 5. Sharing a file {#sharing-a-file}

```swift
struct SendReportButton: View {
    @Environment(\.pantrixShareSheet) private var sheet
    let report: Report

    var body: some View {
        if let sheet, sheet.takesFiles {
            PantrixButton(String(localized: "Send the report"), tagKey: "send_report") {
                Task {
                    let file = PantrixFile(name: "Report October.pdf", data: report.pdf())
                    _ = await sheet.share(files: [file], text: String(localized: "October's report is attached."))
                }
            }
        }
    }
}
```

- **A `PantrixFile`** is one the app made, or one on the disk: `PantrixFile(url: url)`. The other app sees its name, so name
  it for the person who gets it: `Report October.pdf`, not `tmp-4821.pdf`.
- **The text beside it** is for the apps that take both. Each app takes the files, the text or both, as it is made to:
  nothing that matters may stand in the text alone.
- **`takesFiles`** is true for the system's sheet. A sheet of the app's own may take texts alone, and answers `.failed` for a
  file.
- **A copy** is made of a file in memory, in the temporary folder. The library takes it away where nobody took it, and
  after a day where somebody did: an app may read it after the sheet has gone.

`ShareLink` does it without a button of the library's, and where nothing is to be made while the person only looks at the
screen.

**A file that is made when it is asked for** is a type that says how it is written. Nothing is made while the person
only looks at the screen:

```swift
import CoreTransferable
import UniformTypeIdentifiers

struct ReportFile: Transferable {
    let report: Report

    static var transferRepresentation: some TransferRepresentation {
        FileRepresentation(exportedContentType: .pdf) { file in
            let url = URL.temporaryDirectory.appending(path: "Report.pdf")
            try file.report.pdf().write(to: url)
            return SentTransferredFile(url)
        }
    }
}
```

```swift
ShareLink(
    item: ReportFile(report: report),
    preview: SharePreview(String(localized: "Report"))
) {
    PantrixText(String(localized: "Share the report"), color: theme.colors.primary.color)
}
```

- `preview` is what the sheet shows over the apps, as the title does for a text.
- To keep a file rather than send it, `pantrixFileSaver` opens the window for that, says how it ended, and has a
  stand-in for tests: [the guide to files](/docs/guides/files).
- A chart makes its own file: [the guide to exporting a chart](/docs/guides/chart-export).

## 6. Pitfalls {#pitfalls}

- **Saying "Sent".** Section 3.1: the app does not know it.
- **A reward for sharing.** `.shared` comes for a copy to the clipboard too, so it proves nothing.
- **Private links.** What is shared leaves the app for good. A link that opens an account belongs in no share sheet;
  share an address that ends, or that asks who is there.
- **The text in the analytics.** `ShareLink` and the sheet report nothing of themselves. Where the app reports a
  share, it reports that it happened and never the text.
- **A second sheet at once.** Leave the button disabled while the link is being asked for, or two presses open two
  sheets.

## 7. Testing {#testing}

`PantrixTestTheme` gives every screen a sheet that opens nothing. A test that looks at what was shared hands over its
own:

```swift
let sheet = PantrixTestShareSheet()
let screen = PantrixTestTheme(shareSheet: sheet) {
    ShareOrCopy(link: "https://example.com/orders/4821")
}
```

After the button is pressed `sheet.shared` has each text with its title, the first one first:

```swift
#expect(sheet.shared == [PantrixSharedText("https://example.com/orders/4821")])
```

`sheet.sharedFiles` has the files, those of one sheet together, with their text and their title. A
`PantrixTestShareSheet(takesFiles: false)` is a sheet that takes none.

How a test shows `screen` and presses the button is in [the guide to testing](/docs/guides/testing). The other two results are
given by the test: `PantrixTestShareSheet(result: .cancelled)` answers as a person who closes the sheet, and `.failed`
as one that could not be shown.

- **The screen without a sheet** is one `.environment(\.pantrixShareSheet, nil)` inside the test theme. The test theme
  itself always gives one.
- **A UI test** starts the app with an argument and gives it a sheet of its own around `PantrixTheme`, as
  [the guide to the clipboard](/docs/guides/clipboard) shows for the clipboard. The system's sheet lists the apps of that
  device, and a test that reads it fails on the next one.
- **`ShareLink`** has no stand-in. Test what makes its file, and that the link is on the screen.

A sheet of the app's own, for a test or a preview, is one function. It takes no files until it says so with `takesFiles` and
has a `share(files:text:title:)`:

```swift
struct SilentShareSheet: PantrixShareSheet {
    func share(_ text: String, title: String?) async -> PantrixShareResult { .shared }
}
```

## 8. What holds it {#verification}

`TestingTests` holds that the test theme hands its sheet to the screen, and that the text and the title reach it.
`ShareSheetTests` opens the system's own sheet and holds that files are given under their names, and that a copy nobody took
is taken away. Its popover on an iPad and what the chosen app does are in no test of the library: they are tried by hand.

The demo shows it on the page "Clipboard", under "Sending to another app": a button that shares a link and says how it
ended, and a switch that takes the sheet away, so that the button copies instead. "Sending a file" sends a small table the
app makes. The page's flow, `clipboard.yaml`, presses the button without a sheet.
