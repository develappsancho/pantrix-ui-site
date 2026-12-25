---
title: Typography
description: This guide is about the type of an app: the scale a theme sets its texts in, PantrixText, a typeface of the app's own, and what happens when a person makes the text of their iPhone larger. It also covers the height of lines, digits that stand under one another, text that has to stay on one line, and a sentence in which one part looks different.
---

## 1. The problem {#problem}

SwiftUI has fonts and no type scale of an app's own:

- A `Font` is a size and a weight. The height of a line and the space between letters are modifiers beside it, and a
  designer's "16 on 24" is written anew at each text.
- Nobody can ask a `Font` what it is. A view that has to be as tall as two lines of text cannot find out.
- The system's text styles grow with Dynamic Type. A size that is written as a number does not, and an app's own font
  needs its name in `Info.plist` and the right spelling at each use.
- `.font(.system(size: 28, weight: .bold))` in fifty places is fifty places to change when the brand does.

:::sketch typography
:::

## 2. The scale {#the-scale}

`theme.typography` has nine roles. A text asks for its role by what it is for, and the theme says how that looks:

:::table
| Role | Size / line | Weight | Letter spacing | What it is for |
| :--- | :--- | :--- | :--- | :--- |
| `display` | 36 / 42 | Bold | -0.75 | A page's title, mostly one to a screen |
| `headline` | 28 / 34 | Bold | -0.5 | A section's heading |
| `title` | 22 / 28 | Semibold | -0.2 | The title of a card, a panel, a dialog |
| `callout` | 18 / 26 | Medium | 0 | A lead paragraph, the description of an empty screen |
| `body` | 16 / 24 | Medium | 0 | A paragraph, and what is typed into a field |
| `label` | 14 / 20 | Medium | 0 | A control's label, and any text that is given no style |
| `footnote` | 12 / 16 | Medium | 0 | A form's help, the explanation of an error |
| `caption` | 11 / 14 | Medium | 0.1 | A time, a counter, a detail in a table |
| `code` | 14 / 20 | Medium, monospaced | 0 | An order number, a piece of code |
:::

The numbers are points at the usual type size. Each role is a `PantrixTextStyle`, which holds a family, a weight, a
size, a line height, a letter spacing, a slant and a colour. What a style leaves out it takes from another one:

```swift
let heavy = theme.typography.body.merged(with: PantrixTextStyle(weight: .bold))
let small = theme.typography[.caption]
```

`PantrixTypeRole` names a role where a style is chosen and not read: `theme.typography[.caption]` is
`theme.typography.caption`.

## 3. Setting a text {#setting-a-text}

```swift
struct OrderHeader: View {
    @Environment(\.pantrixTheme) private var theme
    let order: Order

    var body: some View {
        VStack(alignment: .leading, spacing: theme.spacing.xs) {
            PantrixText(
                String(localized: "Your order"),
                style: theme.typography.headline,
                role: .heading(level: 1)
            )
            PantrixText(order.summary, style: theme.typography.body)
            PantrixText(order.updated, style: theme.typography.caption, color: theme.colors.textSecondary)
        }
    }
}
```

- **A style is a look, and `role` is what the text is.** A large bold text is no heading to VoiceOver.
  `.heading(level:)` makes it one, and a person who goes from heading to heading stops there. `.decorative` hides a text
  that something else says already.
- **The colour** is the one that is given, or the style's own, or the one that reads where the text stands: on a filled
  card that is the card's content colour, on the theme's own grounds `textPrimary`.
- **`tagKey`** gives the text an automation tag, `Text_<tagKey>`, for a test that reads it.

SwiftUI's own `Text` is set by the same styles, with a modifier. That is the way to an icon among the words:

```swift
Text("\(Image(systemName: "lock.fill")) \(String(localized: "Paid securely"))")
    .pantrixTextStyle(theme.typography.footnote)
    .foregroundStyle(theme.colors.textSecondary)
```

`pantrixTextStyle(_:)` sets the font, the lines and the spacing. It sets a colour only if the style has one, so give a
`Text` its colour as here.

## 4. A text that is given no style {#a-text-that-is-given-no-style}

A `PantrixText`, a `PantrixLink` or a `PantrixAutoText` without a `style` is set in the base text of where it stands. A
theme starts it at `label`. Inside a card, a dialog and a popover it is `body`. A part of a screen sets its own with the
same modifier:

```swift
VStack(alignment: .leading, spacing: theme.spacing.md) {
    PantrixText(String(localized: "The paragraphs of this part are set in body."))
    PantrixText(String(localized: "This one is heavier, and as large as the others."))
        .pantrixTextStyle(PantrixTextStyle(weight: .bold))
}
.pantrixTextStyle(theme.typography.body)
```

What a part sets goes over what is around it, piece by piece. A `style` that is given to a text itself stands over both.
A theme inside another starts the base text again, at its own `label`.

The components name roles too, and hold no typeface. A text field types in `body`, 16 points, by the `textRole` of its
style. An app that wants its fields smaller says so once:

```swift
PantrixTheme(
    styles: PantrixStyles(PantrixTextFieldStyle(textRole: .label), PantrixFilledTextFieldStyle(textRole: .label))
) {
    ContentView()
}
```

## 5. A typeface of the app's own {#a-typeface-of-the-app-s-own}

The scale is set in Plus Jakarta Sans, which the library brings along with its licence. A brand's own typeface is made
of its font files, each with the weight it is drawn for:

```swift
extension PantrixTypeface {
    static let brand = PantrixTypeface(
        fonts: [("Regular", Font.Weight.regular), ("Medium", .medium), ("SemiBold", .semibold), ("Bold", .bold)]
            .compactMap { name, weight in
                Bundle.main.url(forResource: "Brand-\(name)", withExtension: "ttf")
                    .map { PantrixFont(resource: $0, weight: weight) }
            }
    )
}
```

```swift
PantrixTheme(typography: PantrixTypography(typeface: .brand)) { ContentView() }
```

- **The files need no line in `Info.plist`.** Each is read and registered when a text is first drawn in it.
- **Three weights carry the scale:** medium, semibold and bold. One the typeface has no file for is drawn in the nearest
  it has, and nothing is made bold by force. A variable font is one file, given once for each weight.
- **A letter the typeface lacks** is drawn in the system's font, as everywhere on iOS: an Arabic letter in a Latin face.
- **Headings and code can have a family of their own:**
  `PantrixTypography(family: .typeface(.brand), headingFamily: .system)`. `code` is set in the system's monospaced font
  unless `codeFamily`, or `codeTypeface` beside `typeface`, says another.
- **`.system` is San Francisco:** `PantrixTypography(family: .system)` is the scale without any font file.

The sizes are the scale's in any typeface. An app that wants others changes the roles it means, and a preset is where a
brand keeps them:

```swift
struct ShopBrand: PantrixDesignPreset {
    let name = "Shop"

    func colors(dark: Bool) -> PantrixColors { dark ? .dark : .light }

    func typography() -> PantrixTypography {
        var scale = PantrixTypography(typeface: .brand)
        scale.display = scale.display.merged(with: PantrixTextStyle(size: 32, lineHeight: 38))
        return scale
    }
}
```

## 6. Dynamic Type {#dynamic-type}

Every role grows and shrinks with the text size a person sets in iOS, in the library's typeface and in the app's. The
size, the line height and the letter spacing change together, all by the curve iOS has for body text. So a heading stays
as much larger than the text under it as the scale says.

At the largest of the accessibility sizes text is about three times as large. The controls grow taller with their
labels. What can break is a layout of the app's own:

- **Do not fix a height** round a text. Give a `minHeight`, or none.
- **Let a row become a column.** `ViewThatFits`, or `@Environment(\.dynamicTypeSize)` with its `isAccessibilitySize`,
  puts one under the other what no longer fits side by side.
- **Let sizes of your own grow along.** `@ScaledMetric private var height: CGFloat = 220` follows the same curve, unless
  it is told another.

The library sets no limit. Where one part cannot grow further, such as a bar over a map, SwiftUI's own modifier holds
it:

```swift
MapToolbar().dynamicTypeSize(...DynamicTypeSize.accessibility1)
```

Keep that to small parts, and leave what is to be read without a limit. An avatar's initials do not grow, since the
avatar keeps its size.

## 7. The height of lines {#the-height-of-lines}

- **`lineHeight` is the distance from one line to the next.** A text of one line is as tall as its font has it, whatever
  the style says of lines.
- **`minLines` keeps room.** Two cards side by side whose names take one line and two are as tall as each other with
  `minLines: 2, maxLines: 2`.
- **Large headings are closer on iOS 26.** The lines of `display` and `headline` are lower than the font's own, and
  SwiftUI sets them so from iOS 26 on. Before it, a heading that wraps has lines a few points further apart.

## 8. Digits that stand under one another {#digits-that-stand-under-one-another}

In many typefaces a 1 is narrower than a 0. In Plus Jakarta Sans it is half as wide. In a sentence that looks right. In
a column of amounts, or in a timer that counts, the digits jump. SwiftUI's own modifier asks the font for digits of one
width:

```swift
VStack(alignment: .trailing, spacing: theme.spacing.sm) {
    ForEach(amounts, id: \.self) { PantrixText($0, style: theme.typography.body) }
}
.monospacedDigit()
```

- It reaches every text inside, so one round a column is enough.
- It is up to the font. Plus Jakarta Sans and San Francisco have such digits. A typeface without them is drawn as
  before: look at one column in the app's own.
- The library does not set it by itself, not in a table either.
- `code` has all its letters of one width. It is for an order number, and not for an amount.

How a number is written, with its marks and its currency, is in [the number format guide](/docs/guides/number-format).

## 9. One line, and text that is cut {#one-line-and-text-that-is-cut}

:::table
| What is wanted | How |
| :--- | :--- |
| Two lines at the most, with an ellipsis | `PantrixText(name, maxLines: 2)` |
| A file's name that keeps its ending | `PantrixText(file, maxLines: 1, overflow: .middle)` |
| A path that keeps its last folder | `PantrixText(path, maxLines: 1, overflow: .head)` |
| One line, wherever the width ends | `PantrixText(name, softWrap: false)` |
| An amount that gets smaller before it is cut | `PantrixAutoText(total, style: theme.typography.display)` |
:::

`PantrixAutoText` is as large as its style while it fits, and gets smaller when it does not, down to `minFontSize`. That
is the theme's `footnote` unless it is given, and it grows with Dynamic Type too. Past it the text is cut.

- **It needs a room that ends.** In a `ScrollView` that goes sideways, or under `fixedSize()`, it is offered all it
  wants and never shrinks.
- **It is one line unless `maxLines` says more.** Then it wraps first and shrinks after. `maxLines: .max` fits it to a
  height.
- **It is for amounts and names.** A sentence that shrinks is hard to read just for those who made their text larger.
  Let it wrap.

VoiceOver reads the whole of a text that is cut. Everybody else needs another way to it: a press that opens it, or
`selectable: true`, with which the text is held and copied.

## 10. A part that looks different {#a-part-that-looks-different}

A second `PantrixText` takes an `AttributedString`. What a part does not say, it has from the style:

```swift
struct DueNotice: View {
    @Environment(\.pantrixTheme) private var theme

    private var notice: AttributedString {
        var warning = AttributedString(localized: "Your card is about to expire.")
        warning.foregroundColor = theme.colors.danger.color
        let due = AttributedString(localized: "Due on **28 October**, by the [terms](https://example.com/terms). ")
        return due + warning
    }

    var body: some View { PantrixText(notice, style: theme.typography.body) }
}
```

- **Write the sentence whole.** `AttributedString(localized:)` reads `**bold**` and `[a link](…)` out of the text. The
  translator gets one sentence and puts the bold part where it belongs in theirs. Pieces that are added up keep the
  English order.
- **A link** is in the theme's `primary` and underlined, unless it has attributes of its own. A press goes to SwiftUI's
  `openURL`, which a screen answers itself with `.environment(\.openURL, …)`.
- **A font of a part's own** replaces the style's for that part, size and all. A style gives its font for that:
  `number.font = theme.typography.code.font(for: typeSize)`, with `typeSize` out of `@Environment(\.dynamicTypeSize)`, so
  that the part grows with the text around it. The height of the lines and the space between the letters stay the text's.
- **A fixed size stays small** in a text that got large. A font that is not the scale's is `.system(.callout, design:
  .monospaced)`, or has its size out of `@ScaledMetric`.
- **`PantrixAutoText`** takes an `AttributedString` too. A part with a font of its own shrinks with the rest.

## 11. Pitfalls {#pitfalls}

- **A file that is not found is not heard of.** `Bundle.main.url(…)` gives `nil` for a name with a mistake in it, and
  the weight is drawn in its neighbour. If none is found the app stops: a typeface is made of at least one font. Test
  the count of `fonts`.
- **`.font(_:)` on a `PantrixText` does nothing.** The style inside is nearer to the text. Give `style`.
- **A font's licence goes with it.** Many ask for their text in the app. Plus Jakarta Sans is under the SIL Open Font
  License, and its text is in the library's resources.
- **A text of another direction** inside a line, such as an address in an Arabic screen:
  [the text order guide](/docs/guides/text-order).

## 12. Testing {#testing}

Look at each screen in the largest sizes, in the longest language. `PantrixTestTheme` sets the size, whatever the
simulator has:

```swift
@Test(arguments: [DynamicTypeSize.large, .accessibility3]) @MainActor
func `the total is on the screen`(size: DynamicTypeSize) async throws {
    let screen = try await HostedView {
        PantrixTestTheme(dynamicTypeSize: size) { CartScreen() }
    }
    let total = try screen.element(tagged: "AutoText_total")
    #expect(CGRect(x: 0, y: 0, width: 402, height: 874).contains(total.frame))
}
```

```swift
@Test func `every weight of the brand's typeface is in the app`() {
    #expect(PantrixTypeface.brand.fonts.count == 4)
}
```

- `HostedView` is in [the testing guide](/docs/guides/testing), a large type size in a preview in
  [the previews guide](/docs/guides/previews).
- A test that measures a text needs the font. In a test without an app `Bundle.main` is not the app's, and the files are
  not there.

## 13. What holds this {#verification}

- `TokenTests`: the nine roles are those of the Compose Multiplatform library, number by number; a brand's families take
  their places; a style goes over another part by part.
- `TextStyleTests`: the distance of the lines in each role, that a text grows with the type size, the weights, the slant
  and the letter spacing, measured on what is drawn.
- `ElementTests`: `role`, the lines a text is cut at and keeps room for, and a text that shrinks to fit. `ThemeTests`:
  the base text. `StyleAndLayoutTests`: controls grow taller with the type size.
- `ScreenshotTests`: the pictures of `PantrixText` and `PantrixAutoText`, light and dark.
- The demo's pages "Typography", "Text" and "Auto Text".
