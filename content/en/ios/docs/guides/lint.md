---
title: Lint rules for your app
description: This guide is about pantrix-lint, a command that reads an app's sources for three mistakes the compiler lets pass. It says what each rule finds, how the command is run by hand, in Xcode and on a build server, and how a finding is let off with its reason.
---

## 1. The problem {#problem}

These three lines compile, and look right to whoever wrote them:

```swift
PantrixButton(String(localized: "Save")) { save() }
PantrixImage(photo)
Image(systemName: "chevron.left")
```

- The button has no `tagKey`. A test has to look for it by its text, and in the analytics it is one of many.
- The picture does not say what it shows. VoiceOver has nothing to say for it, or it was meant as decoration and nobody
  can tell.
- The arrow points to the left in Arabic too, where back is to the right.

A review finds such a line once. In a hundred screens the next one is not found.

:::sketch lint
:::

## 2. The rules {#the-rules}

:::table
| Rule | What it finds | Weight |
| :--- | :--- | :--- |
| `UntaggedControl` | One of Pantrix's controls without a `tagKey` | Warning |
| `ImageWithoutDescription` | A `PantrixImage` that does not say what it shows, or whose name is blank. A `PantrixIcon` whose name is blank | Warning |
| `FixedSide` | A side that does not turn with the language | Error |
:::

**`UntaggedControl`** knows the library's controls by name, `pantrixCommandPalette` among them.

- Some are controls only when they are pressed: a chart with `onSelect`, a list's row, a card or a tag with an action, a
  chip with an action, a binding or a cross. Without it they are only read, and not found.
- `tagKey: nil` is no key. A field that is bound to a form with `field:` has the key of its form field, and needs none.
- A control with `.pantrixTestTag(_:)` or `.accessibilityIdentifier(_:)` after it is left alone, since a test finds it.
  The analytics do not: an event carries the tag that was made of the `tagKey`, and no other.

**`ImageWithoutDescription`** is content with an `accessibilityLabel`, with one that is `nil` for a picture that is
decoration, and with `.accessibilityLabel(_:)` or `.accessibilityHidden(_:)` after the picture. An icon mostly stands
beside its word, so it is found only where its name is blank.

**`FixedSide`** finds three things, and names what turns in their place:

:::table
| Found | In its place |
| :--- | :--- |
| `view.leftAnchor`, `view.rightAnchor` | `leadingAnchor`, `trailingAnchor` |
| `label.textAlignment = .left`, `NSTextAlignment.right` | `.natural` |
| The symbols `chevron.left`, `arrow.right.circle` and the like | `chevron.backward`, `arrow.forward.circle` |
:::

Only symbols that mean back or forward are found. `sidebar.left` and `arrow.left.and.right` are left alone.

## 3. Running it by hand {#running-it-by-hand}

The command is part of the package in `Tools/`, which is apart from the library: nothing of it reaches the app. It is
there already, in the copy of the library that the Swift Package Manager has fetched. For an app that is a package:

```bash
swift run -c release --package-path .build/checkouts/pantrix-ui-ios/Tools pantrix-lint Sources
```

The first run builds the command, and `swift-syntax` with it, which takes a few minutes. After that it takes a second.
It is given files and folders, as many as there are.

:::table
| Option | What it does |
| :--- | :--- |
| `--strict` | Every finding is an error |
| `--without <rule>` | Leaves a rule out |
| `--control <component>` | Holds a control of the app's own to `UntaggedControl` too |
| `--exclude <pattern>` | Leaves out the paths a pattern matches. A star stands for any run of characters: `"*/Generated/*"` |
| `--help` | Lists the rules and the options |
:::

- **An option that takes a value is given once for each value:** `--control AppButton --control AppField`.
- **What is not read:** folders whose name ends in `Tests`, and what is not the app's own: `.build`, `build`,
  `DerivedData`, `SourcePackages`, `Pods` and `Carthage`. In a `#Preview` only a fixed side is found.

**A control of the app's own.** An app that wraps `PantrixButton` in an `AppButton` has the same mistake one level up.
Give the wrapper a `tagKey` that it hands on, and name it to the command:

```swift
struct AppButton: View {
    let title: String
    var tagKey: String?
    let action: () -> Void

    var body: some View {
        PantrixButton(title, fullWidth: true, tagKey: tagKey, action: action)
    }
}
```

The `PantrixButton` in it is no finding: it is given a key, whatever the key turns out to be. With `--control AppButton`
each `AppButton` without one is.

## 4. Reading what it says {#reading-what-it-says}

A finding is one line, in the form Xcode reads:

```text
Shop/CartPage.swift:41:9: warning: `PantrixButton` has no `tagKey` and carries no automation tag: neither a test nor the analytics tell it from another [UntaggedControl]
Shop/BackButton.swift:12:15: error: `chevron.left` points one way in every language: `chevron.backward` [FixedSide]
```

The file, the line and the column come first, then the weight, what is wrong and what to write, and the rule at the end.
The exit code says how it went:

:::table
| Code | What it means |
| :--- | :--- |
| 0 | Nothing was found, or warnings alone |
| 1 | An error among the findings |
| 2 | The command was called wrongly: an option or a rule there is not, a path that leads nowhere, or no path |
:::

## 5. Letting a finding off {#letting-a-finding-off}

Some findings are meant. They are let off where they stand, and with the reason:

```swift
label.textAlignment = .left  // lint:allow FixedSide: Code is written from the left in every language.
```

Where the line has no room, the comment stands alone on the line before:

```swift
// lint:allow UntaggedControl: The preview of the theme is not a real button, and nobody counts it.
PantrixButton(String(localized: "Sample"), variant: .outline) {}
```

- **It counts for one line and one rule.** The line is the one the finding names, where the call begins. For
  `pantrixCommandPalette`, which is written after a view, that is the line the view begins on.
- **A reason is part of it.** Without one the comment is a finding itself, `Allowance`.
- **So is a comment that lets nothing off.** The button got its key and the comment stayed: it would hide the next
  mistake on that line.
- **There is no file of exceptions.** A list somewhere else is read by nobody, and the rule looks as if it were kept.

A comment that names a rule of another tool is left alone.

## 6. In Xcode {#in-xcode}

A build phase shows the findings on their lines at each build. In the target's **Build Phases** add a **New Run Script
Phase**, and in it:

```bash
# The library's checkout: beside the app's folder, at the version the app takes.
checkout="$SRCROOT/../pantrix-ui-ios"
env -i HOME="$HOME" PATH="$PATH" xcrun swift run -c release \
  --package-path "$checkout/Tools" pantrix-lint "$SRCROOT/Shop"
```

Two settings go with it:

- Set the target's build setting **User Script Sandboxing** (`ENABLE_USER_SCRIPT_SANDBOXING`) to **No**. In the sandbox
  a script reads only the files that are listed for it, and cannot build the command.
- Take the tick off **Based on dependency analysis** in the phase. It has no output that Xcode could compare, and is to
  run each time.

And three things in the script are there for a reason:

- **`env -i`** starts it without the variables that Xcode sets for the app. With them the package is built as the app
  is, for iOS, and it is a command for the Mac.
- **`"$SRCROOT/Shop"`** is an absolute path. Xcode opens the line of a finding only where it is given one.
- **The checkout beside the app** is the steady way. The copy Xcode has fetched itself is in derived data, under
  `SourcePackages/checkouts/pantrix-ui-ios`, a folder whose name Xcode makes up and which goes when derived data is
  deleted. From a build phase it is at `${BUILD_DIR%/Build/*}/SourcePackages/checkouts/pantrix-ui-ios`.

A warning lets the build go on. An error ends it, a `FixedSide` always, and with `--strict` each finding. The first
build after the library was updated waits for the command to be built again.

## 7. On a build server {#on-a-build-server}

There the command should fail for a warning too, or nobody reads it. For a package:

```bash
swift package resolve
swift run -c release --package-path .build/checkouts/pantrix-ui-ios/Tools pantrix-lint --strict Sources
```

For an app with an Xcode project, let Xcode fetch the packages into a folder you name:

```bash
xcodebuild -resolvePackageDependencies -project Shop.xcodeproj -scheme Shop -clonedSourcePackagesDirPath .packages
swift run -c release --package-path .packages/checkouts/pantrix-ui-ios/Tools pantrix-lint --strict Shop
```

- **It needs a Mac** with macOS 15 or newer and the Xcode the library is built with, and no simulator.
- **Keep the folder `Tools/.build` between two runs.** Building the command is what takes the time.
- **The rules come with the library.** An update may know a new control, and find what was not found before. Update the
  package and mend its findings in one change.

An app that takes the rules on late begins with one of them: `--strict --without UntaggedControl` holds the other two at
once, while the keys are given screen by screen.

## 8. What it does not see {#what-it-does-not-see}

It reads the text of the sources, and not what becomes of it:

- **A value.** An `accessibilityLabel` that is an empty variable, a symbol whose name is in a constant, two controls
  that end up with one tag. [The diagnostics](/docs/guides/diagnostics) find a blank name and a doubled tag on the running
  screen.
- **SwiftUI's own views.** A `Button` without an identifier and an `Image` without a label are not looked at.
- **Whether a key is a good one.** `tagKey: customer.email` is a key to this command, and a person's data to an
  analytics product: [the analytics guide](/docs/guides/analytics).

## 9. Pitfalls {#pitfalls}

- **A modifier further out does not count.** `.accessibilityIdentifier(_:)` on the stack round a button leaves the
  button a finding, and rightly: the stack is what a test would find.
- **A wrapper hides what it holds.** Only the names that are given with `--control` are looked at. Add the option when
  you add the wrapper.
- **A pattern is matched against the path as it was given.** `--exclude "Shop/Generated/*"` leaves nothing out when the
  command is given `"$SRCROOT/Shop"`. `"*/Generated/*"` does in both.
- **A comment two lines up lets nothing off.** The reason has to fit on the one line before.

## 10. What holds this {#verification}

- `AppLintTests`, in `Tools/Tests`: what each rule finds and leaves alone, the weights, the form of a line, the
  allowances and the folders that are not read. One of them compares the list of controls with the library's public API,
  so that a new component with a `tagKey` is not forgotten.
- The demo and the sample app are held to the same rules by `./pantrix lint`, where a warning counts as an error. What
  they let off is written as in section 5.
