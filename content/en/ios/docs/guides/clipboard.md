---
title: The clipboard
description: This guide is about copying from an app and pasting into it: a button that copies a link, a code that is pasted, a password that must not stay on the clipboard. It says what the library gives for each, when iOS asks the person for permission, and how all of it is tested.
---

## 1. The problem {#problem}

Copying a text is one line in iOS: `UIPasteboard.general.string = text`. What stands around that line is the work:

- iOS says nothing when an app copies. The app has to tell the person itself, on the screen and to VoiceOver.
- When an app reads what another app copied, iOS asks the person first. The question comes up in the middle of the app's
  own work, and the person can say no.
- A text on the clipboard stays there until something else is copied, and goes to the person's other devices nearby.
  That is wrong for a password.
- A test that presses the button writes on the device's own clipboard, where the next test finds it.
- A component with a copy button of its own needs the same clipboard as the rest of the app.

:::sketch clipboard
:::

## 2. What the library gives {#what-the-library-gives}

All of it is in `PantrixFoundation`:

:::table
| Name | What it does |
| :--- | :--- |
| `@Environment(\.pantrixClipboard)` | The clipboard of the screen: the device's own, unless a test or the app gives another |
| `copyText(_:)` | Puts a text on it and returns whether it got there |
| `readText()` | Returns the text on it, or `nil` where there is none |
| `traits` | What the clipboard can do, a `PantrixClipboardTraits`: `writable`, `readable`, `announcedBySystem` |
| `PantrixSystemClipboard` | The device's own clipboard, over `UIPasteboard.general` |
| `PantrixClipboard` | The protocol, for a clipboard of the app's own |
| `onPaste(enabled:perform:)` | Hears `⌘V` on a keyboard while the view or something in it has the focus |
:::

`PantrixClipboard` is for plain text. Pictures, links and files go straight to `UIPasteboard`: section 7.

## 3. Copying a text and saying so {#copying-a-text-and-saying-so}

```swift
struct CopyLinkButton: View {
    @Environment(\.pantrixClipboard) private var clipboard
    @Environment(\.pantrixSnackbars) private var snackbars
    let link: String

    var body: some View {
        PantrixButton(String(localized: "Copy the link"), tagKey: "copy_link") {
            Task {
                let isCopied = await clipboard.copyText(link)
                if isCopied, clipboard.traits.announcedBySystem { return }
                await snackbars?.show(
                    isCopied ? String(localized: "Link copied") : String(localized: "The link could not be copied"),
                    tone: isCopied ? .success : .danger
                )
            }
        }
    }
}
```

- **Wait for the answer.** The button says what happened, not that it was pressed. The device's own clipboard always
  answers `true`; one that the app or a test gives may answer `false`.
- **Say it on iOS.** `announcedBySystem` is `false` for the device's clipboard, because iOS shows nothing after a copy.
  Asking for it costs a line, and a clipboard that does tell the person is not repeated.
- **Say it once.** A snackbar is read out by VoiceOver as well as shown. No announcement of the app's own is needed
  beside it. `pantrixSnackbars` is there inside a `PantrixScaffold` that was given its `snackbars`.
- **Say what was copied.** "Link copied" tells more than "Copied" on a screen with several things to copy.

## 4. Copying from the library's own components {#copying-from-the-library-s-own-components}

`PantrixCodeBlock` and `PantrixJsonView` have a copy button. It copies the whole code or the whole document, whatever is
in view, and writes to the clipboard of the environment.

```swift
PantrixCodeBlock(
    "swift package resolve",
    language: "Shell",
    tagKey: "install",
    onCopy: { isCopied in
        if !isCopied { problem = String(localized: "The command could not be copied") }
    }
)
```

- After a copy the button shows a tick for two seconds and VoiceOver says "Copied" in the reader's language. The app has
  nothing to add. After a copy that failed the button shows nothing: `onCopy` tells the app, and the app tells the
  person.
- `copyable: false` leaves the button out.
- The button is tagged `CodeBlock_<tagKey>.Button_copy` or `JsonView_<tagKey>.Button_copy`, and each press is reported
  to the analytics as the action `copy` with whether it was `copied`. The text itself is not reported.

A text can also be copied by a finger held on it, through iOS's own menu: a `PantrixText` with `selectable: true`, and a
line of a code block, a JSON view or a `PantrixDiffView` unless `selectable: false`. That menu is the system's. It
writes on the device's clipboard, not on the one of the environment, and the app is not told.

## 5. Pasting {#pasting}

### 5.1. When iOS asks

Since iOS 16 the system asks the person before an app reads what **another** app copied, unless the person showed that
they want to paste. In Settings the person can also choose, for each app, that it is always asked, always refused or
always allowed.

:::table
| How the text is read | Does iOS ask |
| :--- | :--- |
| The person pastes into a text field, `PantrixTextField` included, by iOS's own menu or by `⌘V` | No |
| The person presses `PasteButton`, SwiftUI's own | No |
| The person presses `⌘V` and `onPaste` hears it | Apple's documentation counts `⌘V` as the person's wish to paste, for which iOS does not ask |
| A button of the app calls `readText()` | Yes, for a text that comes from another app |
| The app calls `readText()` by itself, as a screen opens | Yes, and the person does not know why |
:::

Where the person refuses, `readText()` returns `nil`, as it does for an empty clipboard. Treat the two alike: "There was
no text to paste" is right in both.

So read the clipboard only after a press, and give the person a text field or a `PasteButton` wherever the text is
likely to come from another app. A text this app copied itself is read without a question.

### 5.2. A button that does not ask

`PasteButton` is drawn by iOS, which is how the system knows that the person really pressed it:

```swift
PasteButton(payloadType: String.self) { texts in
    code = texts.first ?? ""
}
.buttonBorderShape(.capsule)
.tint(theme.colors.primary.color)
```

- Its word and its icon are the system's, in the device's language. The colour, the shape and `labelStyle(_:)` are the
  app's.
- iOS disables it while the clipboard holds nothing of the kind it takes.
- It reads the device's clipboard and not `pantrixClipboard`. A test gives its text another way: section 9.

### 5.3. A button of the app's own

Where the system's look does not fit, a `PantrixButton` reads with `readText()`, and iOS asks:

```swift
struct PasteCodeButton: View {
    @Environment(\.pantrixClipboard) private var clipboard
    @Binding var code: String

    var body: some View {
        PantrixButton(String(localized: "Paste the code"), variant: .outline, tagKey: "paste_code") {
            Task {
                if let text = await clipboard.readText() { code = text }
            }
        }
        .disabled(!clipboard.traits.readable)
    }
}
```

`readable` says whether this clipboard can be read at all, not whether something is on it. To know that without a
question, ask iOS what kind of thing is there: `UIPasteboard.general.hasStrings`, `hasURLs` and `hasImages` do not read
the content, so the person is not asked.

### 5.4. A keyboard's paste, outside a text field

`onPaste` is for a view that takes a paste and is no text field: a board, a list of files, a canvas.

```swift
struct PasteZone: View {
    @FocusState private var isFocused: Bool
    @State private var pasted = ""

    var body: some View {
        PantrixCard(variant: .outlined, tagKey: "paste_zone") {
            PantrixText(pasted.isEmpty ? String(localized: "Press, then ⌘V") : pasted)
        }
        .focusable()
        .focused($isFocused)
        .onPaste { pasted = $0 }
        .onTapGesture { isFocused = true }
    }
}
```

- The key goes to the view that has the focus and to the views around it. A tap does not give a card the focus: the
  example gives it.
- Of two `onPaste` around the focus the inner one takes the text. One with `enabled: false` leaves it to the outer one.
- It is not called while the clipboard has no text.
- It hears a keyboard's `⌘V` alone. On a phone without a keyboard the person needs a button too.
- It reads through `readText()`, so it works on the clipboard of the environment, a test's as well.

From iOS 27 on SwiftUI has `onPasteCommand(of:perform:)` and `pasteDestination(for:action:)`, which take pictures and
files too. `onPaste` works from iOS 18 on, and gives plain text.

## 6. Passwords and codes {#passwords-and-codes}

`copyText(_:)` of the device's clipboard puts a text there with no end, and iOS carries it to the person's other devices
nearby. For a password, a recovery code or a card's number give the part of the screen that shows it a clipboard of its
own, which keeps the text on this device and takes it away after a while:

```swift
import UIKit

/// Puts a text on the clipboard of this device alone, for two minutes.
struct SecretClipboard: PantrixClipboard {
    static let seconds: TimeInterval = 120

    let traits = PantrixClipboardTraits()

    func copyText(_ text: String) async -> Bool {
        UIPasteboard.general.setItems(
            [[UIPasteboard.typeAutomatic: text]],
            options: [.localOnly: true, .expirationDate: Date.now.addingTimeInterval(Self.seconds)]
        )
        return true
    }

    func readText() async -> String? { UIPasteboard.general.string }
}
```

- `.localOnly` keeps the text from the person's other devices.
- `.expirationDate` has iOS take the text away at that time, whether the app is running or not. A timer of the app's own
  would stop with the app.

Give it to the part that needs it. The components inside copy to it as well, here the button of a code block:

```swift
PantrixCodeBlock(recoveryCodes, title: String(localized: "Recovery codes"), selectable: false, tagKey: "recovery")
    .environment(\.pantrixClipboard, SecretClipboard())
PantrixText(String(localized: "What you copy here is removed from the clipboard after two minutes."))
```

`selectable: false` matters here: iOS's own menu would put a line on the clipboard with no end to it (section 4). Tell
the person that the text leaves, or a paste that finds nothing looks like a mistake.

Do not block pasting into a password field. A password manager may need it, and `PantrixSecureTextField` takes a paste
as any text field does.

## 7. More than text {#more-than-text}

For anything else an app calls `UIPasteboard` itself:

:::table
| What | Copying | Pasting |
| :--- | :--- | :--- |
| A link | `UIPasteboard.general.url = link` | `PasteButton(payloadType: URL.self)` |
| A picture | `UIPasteboard.general.image = picture` | `PasteButton(supportedContentTypes: [.image])` |
| One thing in several forms | `setItems(_:options:)`, a value for each type | Each app takes the form it knows |
:::

A table that goes to a note as text and to a spreadsheet as cells is one item with two forms:

```swift
import UniformTypeIdentifiers

UIPasteboard.general.setItems([[
    UTType.utf8PlainText.identifier: report.text,
    UTType.commaSeparatedText.identifier: Data(report.csv.utf8)
]])
```

Put such a call behind a protocol of the app's own, as `PantrixClipboard` is for text, and a test can stand in for it.
How a chart's picture is made is in [the guide to exporting a chart](/docs/guides/chart-export). A file that is to be kept is
better handed over in a window than on the clipboard: [the guide to files](/docs/guides/files).

## 8. Pitfalls {#pitfalls}

- **Reading as a screen opens.** To see whether the clipboard holds a code, an app reads it at each start, and the
  person is asked at each start. Look at `hasStrings` and offer a `PasteButton` instead.
- **Showing "Copied" before the answer.** Say it after `copyText(_:)` has returned.
- **Two notices for one copy.** The copy button of a code block says it already. A snackbar from `onCopy` for a copy
  that worked says it a second time.
- **A text of the person's in the analytics.** Report that something was copied, never what.
- **Calling `UIPasteboard.general` for a plain text.** It works on the device, and neither a test nor `SecretClipboard`
  can stand in for it.

## 9. Testing {#testing}

`PantrixTesting` has a clipboard that touches nothing of the device. `PantrixTestTheme` gives each screen one of its
own; a test that looks at what was copied hands over its own:

```swift
let clipboard = PantrixTestClipboard()
let screen = PantrixTestTheme(clipboard: clipboard) { InviteScreen() }
```

How a test shows `screen` and presses the button is in [the guide to testing](/docs/guides/testing). After the press
`clipboard.texts` has every text that was copied, the first one first, and `clipboard.text` the last one.

Logic that is kept apart from the view takes the clipboard as a parameter, and its test needs no screen:

```swift
import Testing

/// Copies a link and says what to tell the person.
@MainActor
func copyMessage(for link: String, to clipboard: any PantrixClipboard) async -> String {
    await clipboard.copyText(link)
        ? String(localized: "Link copied") : String(localized: "The link could not be copied")
}

@MainActor
struct CopyTests {
    @Test func `a link is copied and told of`() async {
        let clipboard = PantrixTestClipboard()
        let message = await copyMessage(for: "https://example.com/invite/42", to: clipboard)
        #expect(clipboard.texts == ["https://example.com/invite/42"])
        #expect(message == String(localized: "Link copied"))
    }

    @Test func `a clipboard that takes nothing is told of too`() async {
        let closed = PantrixTestClipboard(traits: PantrixClipboardTraits(writable: false))
        let message = await copyMessage(for: "https://example.com/invite/42", to: closed)
        #expect(closed.texts.isEmpty)
        #expect(message == String(localized: "The link could not be copied"))
    }
}
```

- **Pasting.** `clipboard.putText("4821")` puts a text there as another app would. `readText()` and `onPaste` then give
  it to the screen.
- **`PasteButton`.** It reads the device's clipboard, which a stand-in does not reach. Keep what it does with the text
  in a function, and test the function.
- **UI tests.** They run in an app of their own. What they put on the device's clipboard is another app's text, and iOS
  asks before the tested app reads it. Start the app with an argument and give it a clipboard of its own instead:

```swift
struct SampleClipboard: PantrixClipboard {
    let traits = PantrixClipboardTraits()

    func copyText(_ text: String) async -> Bool { true }

    func readText() async -> String? { "4821" }
}

@main
struct ShopApp: App {
    private var clipboard: any PantrixClipboard {
        ProcessInfo.processInfo.arguments.contains("-sample_clipboard") ? SampleClipboard() : PantrixSystemClipboard()
    }

    var body: some Scene {
        WindowGroup {
            PantrixTheme { ContentView() }
                .environment(\.pantrixClipboard, clipboard)
        }
    }
}
```

The same line gives a preview its clipboard.

## 10. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| The test clipboard: what is copied is kept, a closed one takes and gives nothing, the test theme hands it to the screen | `TestingTests` |
| The copy button of a code block: all of the code, the answer, the event, the tick's label | `DataTests` |
:::

No test of the library presses `⌘V` for `onPaste`, reads another app's text or looks at iOS's question: those are the
system's, and are tried by hand.

The demo's page "Clipboard" has a button that copies, one that reads, a card that hears `⌘V`, and a code block on a
clipboard that takes nothing. Its flow `clipboard.yaml` copies a text by a press and reads it back by another.
