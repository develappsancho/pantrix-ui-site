---
title: Typography
description: Pantrix's type scale, the typeface it is set in and where its files are, what text given no style is set in, and the size of what is typed into a text field.
---

## 1. The scale {#the-scale}

`PantrixTypography` holds nine roles. Sizes and line heights are in sp, and grow with the system's text size.

:::table
| Role | Size / line | Weight | Its job |
| :--- | :--- | :--- | :--- |
| `display` | 36 / 42 | Bold | A page's title |
| `headline` | 28 / 34 | Bold | A section's title |
| `title` | 22 / 28 | SemiBold | The title of a card, a panel, a dialog |
| `callout` | 18 / 26 | Medium | Text that stands out |
| `body` | 16 / 24 | Medium | A paragraph; what is typed into a text field |
| `label` | 14 / 20 | Medium | A control's label; **the base text** |
| `footnote` | 12 / 16 | Medium | Supporting text, an error's explanation |
| `caption` | 11 / 14 | Medium | A timestamp, a counter |
| `code` | 14 / 20 | Medium, monospace | An identifier, a piece of code |
:::

:::sketch typography
:::

## 2. Naming it by its role: `TypeRole` {#naming-it-by-its-role-typerole}

A component's style holds no typeface; it only says which role it is set in. The typeface is the theme's:

```kotlin
val style: TextStyle = PantrixTheme.typography[TypeRole.Body]
```

`TypeRole` has a value for each role (`Display` … `Code`). Where a style's `TypeRole?` field is left empty, the
preset's holds.

## 3. The base text: `LocalPantrixTextStyle` {#the-base-text-localpantrixtextstyle}

The style of text given no style. `PantrixText`, `PantrixLink` and `PantrixAutoText` take it when they are given no
`style`.

*   `PantrixTheme` starts it at its scale's `label`. A theme inside another starts it again at its own scale's `label`.
*   A section gives a base text of its own. The fields it gives win, and the ones it does not stay those around it:

```kotlin
ProvidePantrixTextStyle(PantrixTheme.typography.body) {
    PantrixText("The paragraphs of this section are set in body.")
    ProvidePantrixTextStyle(TextStyle(fontWeight = FontWeight.SemiBold)) {
        PantrixText("Only the weight changes; the size stays body's.")
    }
}
```

*   A `style` given outright stands above the base text.
*   Outside a `PantrixTheme` the value is `TextStyle.Default`.

### Compose foundation's `BasicText` does not read this value

A `BasicText` given no style is set in `TextStyle.Default`: the system's typeface, 14sp. Material's `LocalTextStyle`,
too, is read by Material's own components alone. An app's own `BasicText` has to take the base text itself:

```kotlin
BasicText(text = words, style = LocalPantrixTextStyle.current)
```

The library itself has no `BasicText` without a style: all of its text goes through `PantrixText`.

## 4. The size of what is typed into a text field {#the-size-of-what-is-typed-into-a-text-field}

A text field's style says which role it types in with `textRole`: `TextFieldStyle.textRole` and
`FilledTextFieldStyle.textRole`. On Android it is `Body`, 16sp, as a phone's keyboard and Android's own fields have it.

What is set in that role:
*   What is typed and the placeholder, in every kind of field: outlined, filled, secure and self-sizing fields.
*   A filled field's label inside it, while it rests. Once it rises it is `footnote`.
*   Select's box and the search field in its list. Select's "as wide as its options" is measured in it as well.
*   The pagination's field that jumps to a page.

The label above the box (the `label` role) and the supporting text (`footnote`) do not change.

### Compared with Material 3

:::table
| Part | Material 3 | Pantrix |
| :--- | :--- | :--- |
| What is typed | `bodyLarge` (16/24, Regular) | `body` (16/24, Medium) |
| Placeholder | `bodyLarge` | the same as what is typed |
| The label inside | `bodyLarge` at rest, `bodySmall` (12/16) once risen | `body` at rest, `footnote` (12/16) once risen |
| Supporting text | `bodySmall` | `footnote` |
:::

In Material 3 these come with `OutlinedTextFieldTokens.InputFont = BodyLarge`; `MaterialTheme` also gives
`LocalTextStyle` `bodyLarge`. Pantrix's `label` matches Material 3's `labelLarge` (14/20, Medium), but M3 uses that for
the text of buttons and tabs.

### Changing it for the whole app

```kotlin
PantrixTheme(
    styles = pantrixStyles(
        TextFieldStyle.override(TextFieldStyle(textRole = TypeRole.Label)),
        FilledTextFieldStyle.override(FilledTextFieldStyle(textRole = TypeRole.Label))
    )
) { App() }
```

For a single field, `PantrixTextField(style = TextFieldStyle(textRole = TypeRole.Callout))` is enough.

## 5. The typeface and its files {#the-typeface-and-its-files}

Pantrix sets its scale in Plus Jakarta Sans, which `ui/foundation` carries as an Android font resource,
`res/font/plus_jakarta_sans.ttf`, with its licence, the SIL Open Font License, in its assets
(`assets/licenses/plus_jakarta_sans_ofl.txt`). `code` is set in the system's monospace family.

*   **A brand's typeface** is its font resources, a `PantrixFont` each, with the weight and the style the file is
    for:

```kotlin
val Brand = PantrixTypeface(
    PantrixFont(R.font.brand_regular),
    PantrixFont(R.font.brand_bold, FontWeight.Bold)
)

PantrixTheme(typography = rememberPantrixTypography(Brand, codeTypeface = BrandMono)) { App() }
```

*   **Android reads a font where it is asked for:** the first frame is set in the typeface, and no text is drawn in a
    fallback face first.
*   **A variable font** is one file, given once for each weight it is to be drawn in. Android draws its axes from API
    26; on API 24 and 25 `rememberPantrixFontFamily` registers the file once, at its normal weight, and Android makes
    the SemiBold and heavier weights bold itself.
*   **A character the typeface lacks,** an Arabic letter in a Latin face, is drawn in the system's fonts.

## 6. "fi" in Turkish: the i that keeps its dot {#fi-in-turkish-the-i-that-keeps-its-dot}

Many typefaces, Plus Jakarta Sans among them, draw an `f` and an `i` beside each other as one letter, and that letter's
i has no dot. In English this is a nicety; in Turkish the dotless ı is another letter, and "grafik" is read "grafık".

The typeface often has a rule for it: in a text whose language is Turkish the dot stays. But unless a text says its
language, Android tells the typeface the device's, and not the theme's: a Turkish theme on a phone set to English lost
the dot.

Pantrix's theme sees to this itself. A theme whose `locale` is Turkish, Azerbaijani, Crimean Tatar, Gagauz, Kazakh or
Tatar gives every role of its scale so that the two letters are drawn apart:

```kotlin
PantrixTheme(locale = PantrixLocale.Turkish) {
    PantrixText("Grafik") // the i keeps its dot
}
```

*   **The code's role is left out:** `code` is written in no language, and a monospaced face joins no such letters.
*   **What a style asks for itself stays.** A role given `fontFeatureSettings = "tnum"` asks for that and for the letters
    apart; one that says itself what becomes of its ligatures (`"liga 1"`) is let be.
*   **A part in another language is written in its own:** `PantrixTheme(locale = PantrixLocale.English) { … }` inside a
    Turkish page brings the joined letter back.
*   **An app's own `TextStyle` does not pass through the theme.** One made from the scale
    (`PantrixTheme.typography.body.copy(…)`) carries the setting; one written from nothing asks for it itself, and so it
    is in a Compose app without Pantrix:

```kotlin
TextStyle(fontFamily = brand, fontSize = 20.sp, fontFeatureSettings = "liga 0")
```

## 7. Pitfalls {#pitfalls}

*   **The field's size does not change.** The box's height is a least height. A single-line field stays the same
    size; a multi-line field's lines are as tall as `body`'s, 24sp.
*   **A font's licence goes with it.** An app that ships a brand's typeface ships its licence too, as the library
    does in its assets.
*   **A style is a look, not a role.** Text set in a heading's style is no heading to TalkBack: `PantrixText`'s `role`
    parameter says that.

## 8. Files {#files}

:::table
| File | What is in it |
| :--- | :--- |
| `ui/foundation/.../token/typography/PantrixTypography.kt` | The scale, `buildPantrixTypography`, `rememberPantrixTypography` |
| `ui/foundation/.../token/typography/PantrixTypeface.kt` | `PantrixTypeface`, `PantrixFont`, `rememberPantrixFontFamily` |
| `ui/foundation/.../token/typography/TypeRole.kt` | `TypeRole`, `PantrixTypography[role]` |
| `ui/foundation/.../token/typography/LettersApart.kt` | How the scale is written in a language: the letters drawn apart |
| `ui/foundation/.../token/typography/PantrixTextStyle.kt` | `LocalPantrixTextStyle`, `ProvidePantrixTextStyle` |
| `ui/components/.../inputs/textfield/TextFieldStyle.kt` | `textRole` and its preset |
| `ui/components/.../inputs/filledtextfield/FilledTextFieldStyle.kt` | `textRole` and its preset |
| `app/.../samples/TypographySamples.kt` | The demo: "The base text of a part" |
:::
