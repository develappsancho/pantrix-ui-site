---
title: Runtime diagnostics
description: This guide is about defects that only a running screen shows: a colour that cannot be read, a control without a name, one tag on two views. It says what a theme looks for while its diagnostics are on, how an app turns them on in its debug build alone, how a finding is read and put right, and what a test does with them.
---

## 1. The problem {#problem}

Some mistakes are in no line of the source, and no picture shows them:

- A brand's colour comes from a server or from the person's own choice. The compiler sees a `Color`. Whether white can
  be read on it is known when it is drawn.
- An icon button's label is a variable, and it is empty today. The screen looks right, and VoiceOver says nothing there.
- A list's row and the page it opens use the same tag. Each is fine alone. While both are on the screen, a test finds
  two.
- A screen and a field in it have the same keyboard shortcut. The outer one runs, and nobody notices that the inner one
  never does.
- The app opens in German, for which the library has no words. "Close" and "Clear" stay in English.

A linter reads the source and does not know the values. A person who looks at the screen does not see a name, a tag or
the area that takes a press.

:::sketch diagnostics
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| Name | What it does |
| :--- | :--- |
| `PantrixTheme(diagnostics:)` | Turns the checks on for everything in the theme, and says who takes what they find |
| `.off` | Looks for nothing. A theme does that unless it is told otherwise |
| `.log` | Writes each finding into the system's log |
| `PantrixFindings` | Keeps the findings, for a list on the screen or for a test. `PantrixFindings(then: .log)` writes them too |
| `PantrixDiagnosticsInspector` | A button over the app with the number of findings, and their list |
| `checkName(_:name:)`, `checkContrast(_:pairs:)`, `checkTouchTarget(min:beyond:)`, `checkGraphCycles(_:cycles:)` | Bring a view of the app's own into the checks |
| `contrastRatio(of:on:)` | How far two colours stand apart, as WCAG 2.2 measures it |
:::

The checks stand in the components themselves. A button knows the two colours it draws in, so nothing has to be guessed
out of a picture.

## 3. Turning them on in a debug build {#turning-them-on-in-a-debug-build}

The library does not know what kind of build it is in. The app says it:

```swift
struct ShopTheme<Content: View>: View {
    @State private var findings = PantrixFindings(then: .log)
    @ViewBuilder let content: Content

    var body: some View {
        #if DEBUG
            PantrixTheme(diagnostics: findings) {
                PantrixDiagnosticsInspector(findings: findings, tagKey: "app") { content }
            }
        #else
            PantrixTheme { content }
        #endif
    }
}
```

- **One object, kept.** `PantrixFindings` is made once, in a `@State` as here or in the app itself.
- **A theme inside another** reports where the outer one does, unless it is given `diagnostics` of its own.
- **`#if` and not `if`.** An inspector that comes and goes with an `if` gives its content another place in the view
  tree, and everything typed and scrolled in it starts anew. For a switch in the app's settings the inspector stays
  where it is, and the theme is given `isOn ? findings : nil`. Without findings the inspector shows nothing, so call
  `clear()` when it is turned off.

## 4. The seven checks {#the-seven-checks}

:::table
| `PantrixCheck` | What is found | Told after | What puts it right |
| :--- | :--- | :--- | :--- |
| `lowContrast` | Text under 4.5 to 1. Large text, a mark or an edge a control is told by under 3 to 1 | At once | Colours further apart |
| `missingName` | A control or a picture whose name is empty or only spaces | 1.5 s | A name in the app's language that says what it is or does |
| `smallTouchTarget` | A control pressed in less than 44 points either way | 0.5 s | More room between it and its neighbours |
| `duplicateTestTag` | One automation tag on two views of a window | 1.5 s | A `tagKey` for each, or a `PantrixTestScope` round each |
| `noStringsForLanguage` | A theme whose language is not English, and whose words are | At once | `PantrixTheme(strings:)` with words in that language |
| `shadowedShortcut` | A shortcut that a view around has too | At once | Another key for one of them, or the outer one turned off |
| `graphCycle` | A graph whose links run in a circle | At once | The link taken out or turned round |
:::

- **A finding has to last.** A page that goes and the one that comes stand side by side for a moment, and a screen that
  opens squeezes what it holds. What is over before its time is not told.
- **Each thing is told once for as long as it lasts.** Ten buttons in the same two colours are one finding. If it goes
  and comes back, it is told again.
- **The theme's own colours are measured too:** 34 pairs. For each of the six roles they are its content on its fill,
  its content on its container, and the role on the `background` and on the `surface`. The three texts, the strong
  border and the focus ring are measured on both grounds.
- **`nil` is no missing name.** `accessibilityLabel: nil` says that a picture is decoration. An empty text says nothing.
  A field, a checkbox or a select with neither a label nor an `accessibilityLabel` is found.
- **A button is seldom too small.** Pantrix's buttons, checkboxes and switches keep 44 points in any room, and lie over
  what is beside them. What is found are controls that are drawn small and pressed past their edge, such as the items of
  a status bar whose `gap` was set to 4 points.

## 5. Reading a finding {#reading-a-finding}

A finding is a `PantrixFinding`. For a preset that writes white on a pale yellow it holds:

:::table
| Field | Here |
| :--- | :--- |
| `check` | `lowContrast` |
| `component`, `testTag`, `screen` | `nil`: it is the theme. For a component its name, its tag and the `PantrixTestScope` |
| `message` | The primary.onColor on primary.color of the theme reads at 1.29:1, under the 4.50:1 text needs. Choose colours further apart. |
| `values` | `ratio` 1.29, `needed` 4.50, `foreground` #FFFFFF, `background` #FFE082 |
:::

The message says what is wrong and what to do about it, in English in every app: a developer reads it. `values` has the
same numbers for a tool. A `ground` among them says that the fill lets through what is under it, and on which of the
theme's grounds it was measured.

**In the log** the findings are warnings of the subsystem `com.pantrixui`. Type that into the filter of Xcode's console
or of the Console app, or follow the simulator from a terminal:

```bash
xcrun simctl spawn booted log stream --predicate 'subsystem == "com.pantrixui"'
```

**On the screen** the inspector shows a button with the number of findings, in the `danger` colour, in the bottom corner
at the end, or where its `alignment` says. A press opens the list. Choosing a finding closes it and outlines the
component until the screen is next pressed. One whose component is gone says that it is not on the screen. "Clear"
empties the list, and what still lasts is not told again.

## 6. Letting a finding off {#letting-a-finding-off}

There is no list of exceptions. Most findings are put right. Where one is meant, there are two ways, and both belong
beside a line that says why:

```swift
// A picture of the old brand, colours and all. Nobody has to read it.
PantrixTheme(diagnostics: .off) { OldBrandPoster() }
```

This turns every check off for that part, so make the part small. A theme inside another starts the base text again at
its `label`: a part that was set in another role sets it once more.

The other way is for a finding that is known and stays: a class that hands on every other.

```swift
final class WithoutKnownFindings: PantrixDiagnostics {
    private let next: any PantrixDiagnostics

    init(then next: any PantrixDiagnostics) { self.next = next }

    func report(_ finding: PantrixFinding) {
        // People draw this graph themselves, and a circle in it is theirs.
        if finding.check == .graphCycle, finding.testTag == "Graph_teams" { return }
        next.report(finding)
    }
}
```

`PantrixFindings(then: WithoutKnownFindings(then: .log))` keeps the finding in the inspector and out of the log. The
other way round, with the class given to the theme and the findings after it, the finding is in neither. The inspector
outlines the others all the same.

## 7. A view of the app's own {#a-view-of-the-app-s-own}

A view says what only it knows, its name and its colours:

```swift
struct Swatch: View {
    let name: String
    let fill: Color
    let ink: Color
    let tagKey: String
    @Environment(\.pantrixTestScope) private var screen

    var body: some View {
        PantrixText(name, color: ink)
            .padding(12)
            .background(fill)
            .checkName("Swatch", name: name)
            .checkContrast("Swatch") { [PantrixContrastPair("name", ink, on: fill, need: .text)] }
            .pantrixTestTag(pantrixTestTagOf("Swatch", tagKey: tagKey, scope: screen))
    }
}
```

- **The tag comes last.** A check reads the tag from what is around it. Written before the checks, the tag is not in
  what they find.
- **The colours are asked for only while the diagnostics are on,** and again when they change. A view that cannot be
  used gives an empty list, since nobody is asked to read it.
- **A small control** says how far beyond its edges it is pressed:
  `.checkTouchTarget(min: theme.platform.minTouchTarget, beyond: CGSize(width: 2, height: 10))`. It changes nothing
  about the press itself. `.minTouchTarget(_:)` gives a control the room, and then there is nothing to check.
- **A see-through colour** is measured on the theme's `background` and `surface`, and the worse is told. On a fill that
  gives what it holds a colour, as a filled `PantrixCard` does, it is not measured: what is under it is not known. A
  container of the app's own that sets `\.pantrixContentColor` tells its fill as well, with
  `.environment(\.pantrixGround, fill)`.

## 8. What the checks do not see {#what-the-checks-do-not-see}

- **What is not Pantrix's.** SwiftUI's own `Button` and `Text`, and a tag set with `.accessibilityIdentifier`. For the
  whole screen there are Xcode's Accessibility Inspector and `performAccessibilityAudit()` in a UI test.
- **What is not on the screen.** The dark theme, another language, the error of a field. Each has to be shown once.
- **Words on a picture or a gradient.** There is no one colour under them.
- **Tags, while they are off.** With `testTagPolicy: .off` no view carries one, and no two can be the same.

There are no levels. Every finding has a kind, and the app decides which one stops a release.

## 9. What a release build costs {#what-a-release-build-costs}

A theme that is given no `diagnostics` looks for nothing. The checks stay in the views as modifiers that read the theme
and stop: no colour is asked for, no frame is measured, no task is started, and nothing is written. What is left out by
`#if` is the inspector.

With the diagnostics on, each tagged view tells its frame and each check looks again as its values change. Measure how
fast a screen is with them off.

## 10. Testing {#testing}

`settled()`, of `PantrixTesting`, waits as long as the slowest check needs and gives what was found. One line at the end
of a screen's test holds it to all seven:

```swift
@Test(arguments: [false, true]) @MainActor func `nothing is wrong with the checkout`(dark: Bool) async throws {
    let findings = PantrixFindings()
    let screen = try await HostedView {
        PantrixTestTheme(dark: dark, findings: findings) { PantrixTheme(preset: ShopBrand()) { CheckoutScreen() } }
    }
    #expect(await findings.settled().isEmpty)
    withExtendedLifetime(screen) {}
}
```

- **The brand goes inside.** `PantrixTestTheme` has Pantrix's own colours. The preset in it brings the app's, light and
  dark, and reports to the same findings.
- **`HostedView`** is a file of the library's tests that an app copies: [the testing guide](/docs/guides/testing).
- **A pair of colours needs no screen:** `#expect(contrastRatio(of: ink, on: fill) >= PantrixContrastNeed.text.ratio)`.
- **In a UI test** the inspector's button is the answer. Its tag is made of the inspector's key, and it is there only
  when something was found:

```swift
let app = XCUIApplication()
app.launch()
XCTAssertFalse(app.buttons["Button_app_findings"].waitForExistence(timeout: 2), "the diagnostics found something")
```

## 11. Pitfalls {#pitfalls}

- **`findings.all` right after the screen opened is empty.** The checks need their time. Use `settled()`.
- **Two inspectors with one key,** or a preview page with the same screen twice, are duplicate tags themselves. Give
  each its own `tagKey`.
- **A theme inside with findings of its own** keeps them to itself. The app's inspector and a test of the whole screen
  do not hear them.
- **A cleared list is not a clean screen.** What lasts is told once. Open the screen again to see whether it is gone.
- **An app's shortcut at the root** shadows the same one on every screen. A screen that is tested alone does not show
  it.

## 12. What holds this {#verification}

- `DiagnosticsTests`: each of the checks, what is no finding, that nothing is measured while they are off, and where a
  finding stands. `TestingTests`: `settled()`.
- `OverlayTests`: the inspector lists what was found and clears it. `ScreenshotTests`: its picture, light and dark.
- Most components have a test that ends in `findings.settled()`. For the buttons, the controls to choose with and the
  fields it runs in the light and in the dark theme.
- The demo's pages "Diagnostics" and "Diagnostics Inspector", one defect to an example, and their flows. The demo runs
  with its diagnostics on, and turns them off in "Settings".
