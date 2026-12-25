---
title: Languages and words
description: This guide is about the language of an app that uses the library: what the components say by themselves, how the theme chooses the language they say it in, how an app offers a language other than the device's, how a language is added and a word is changed, and what a language written from the right asks for. It also says how the app's own texts stay in step.
---

## 1. The problem {#problem}

A screen has texts from three places, and each finds its language in its own way:

:::table
| Whose text | Example | Where its language comes from |
| :--- | :--- | :--- |
| The library's | "Close", "Loading", "Page 3 of 10", what VoiceOver hears | The theme's `locale` |
| The app's | "Send the order" | The language iOS started the app in |
| The system's | The share sheet, the question about notifications | The language iOS started the app in |
:::

As long as the app speaks the language iOS started it in, all three agree with nothing to do. They come apart in two
cases: when the app lets the person choose a language on a screen of its own, and when one of the three has no words in
the language the others speak.

:::sketch language
:::

## 2. What the library says, and in which languages {#what-the-library-says-and-in-which-languages}

The components speak where an app's text cannot: the name of a button that is an icon, the state a screen reader is
told, a calendar's months, the message of a date that is not whole. Those words are a `PantrixStrings`, more than two
hundred of them. Whatever an app names itself, a label, a title, an error, is a parameter and never one of them.

**English, Turkish and Arabic** come with the library. In any other language the components speak English until the app
gives them a pack: section 5.

The words are written in Swift and not in a String Catalog. They add no language to the app, and they are the same in a
preview, in a test and on a device.

A view reads the words and the language of the theme around it:

```swift
struct SaveBar: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixText(theme.locale.language)                 // tr
        PantrixText(theme.strings.close)                   // Kapat
        PantrixText(theme.strings.pageOf(3, count: 10))    // Sayfa 3 / 10
        PantrixText(theme.strings.list(["Ada", "Grace"]))  // Ada ve Grace
    }
}
```

## 3. How the theme chooses {#how-the-theme-chooses}

`PantrixTheme` takes the first of these that is there:

1. The `locale` it is given. 2. The language of the theme around it. 3. The `locale` of SwiftUI's environment, which is
the language iOS chose for the app, with the person's region.

So an app that offers no choice of its own gives the theme nothing. iOS chooses among the languages the app has, in the
order of the person's list in Settings. For an app with two or more of them Settings can offer a language of its own,
and the app then starts in that one.

**The languages an app has are those in its project.** On an iPhone in Turkish an app whose project has English alone
runs in English, and the components speak English with it. Add Turkish under the project's Localizations, with the app's
texts in it, and both turn Turkish.

`PantrixLocale` is what the theme keeps of a language: its tag, the side its lines start at and the day its week starts
on.

```swift
PantrixLocale("tr-TR")                              // left to right, the week from Monday
PantrixLocale("ar-EG")                              // right to left, the week from Saturday
PantrixLocale("en-GB", firstDayOfWeek: 1)           // English, the week from Monday
PantrixLocale("en", layoutDirection: .rightToLeft)  // to look at a mirrored screen in
```

- The first day of the week goes by the language alone, and is Sunday in every one but Turkish and Arabic. Give
  `firstDayOfWeek` for German or for British English.
- The region matters to a date field, which writes `en-GB` and `en-US` in different orders.
- Compare `locale.language`, `tr`, and not the whole tag. One that comes from the system has its script and its region
  in it, `tr-Latn-TR`.

## 4. A language chosen in the app {#a-language-chosen-in-the-app}

iOS's own way is the best one where it is enough: Settings has a page for the app, with its language on it. iOS starts
the app again in the chosen language, and the three kinds of text agree. `UIApplication.openSettingsURLString` opens
that page.

For a choice on a screen of the app's, set SwiftUI's `locale` around the outermost theme. The theme reads it, and so do
SwiftUI's own texts and formats:

```swift
struct ShopTheme<Content: View>: View {
    /// The language chosen in the app, `tr` or `en-GB`, or empty for the device's.
    @AppStorage("language") private var chosen = ""
    @Environment(\.locale) private var deviceLocale
    @ViewBuilder let content: Content

    var body: some View {
        PantrixTheme { content }
            .environment(\.locale, chosen.isEmpty ? deviceLocale : Locale(identifier: chosen))
    }
}
```

The components change at once, without the app being started again. The app's own texts need one thing more.
`String(localized: "Save")` reads the language the app was started in, whatever the environment says. A
`LocalizedStringResource` can be told another:

```swift
extension PantrixThemeValues {
    /// One of the app's texts in the theme's language.
    func text(_ resource: LocalizedStringResource) -> String {
        var resource = resource
        resource.locale = Locale(identifier: locale.languageTag)
        return String(localized: resource)
    }
}

struct SaveButton: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixButton(theme.text("Save"), tagKey: "save") { save() }
    }
}
```

A view that reads its texts so is drawn again as the language changes, since it reads the theme. In an app that offers
no choice of its own, `String(localized:)` is right and shorter, and the rest of this guide writes that.

What the system draws stays in the language the app was started in: the share sheet, the file picker, a permission's
question.

## 5. A language of the app's own, and a word changed {#a-language-of-the-app-s-own-and-a-word-changed}

A pack is a copy of another that sets the words it has. What it does not set is said as the pack it was copied from says
it:

```swift
extension PantrixStrings {
    static let german = english.copy { words in
        words.close = "Schließen"
        words.loading = "Wird geladen"
        words.pageOfTemplate = "Seite {page} von {count}"
        words.decimalSeparator = ","
        words.groupSeparator = "."
    }

    /// The words of the app for a language.
    static func ofTheApp(in locale: PantrixLocale) -> PantrixStrings {
        switch locale.language {
        case "de": german
        case "tr": turkish.copy { $0.close = "Bitti" }
        default: forLocale(locale)
        }
    }
}

struct AppTheme<Content: View>: View {
    @Environment(\.locale) private var locale
    @ViewBuilder let content: Content

    var body: some View {
        let language = PantrixLocale(locale)
        PantrixTheme(locale: language, strings: .ofTheApp(in: language)) { content }
    }
}
```

- **A template has places in braces**, `{page}`. A pack whose template lacks one it cannot do without stops the app
  where the pack is made.
- **Numbers and dates are part of a pack**: the marks, the digits, the names of the months and the order of a date. The
  [number format guide](/docs/guides/number-format) lists the marks.
- **Time has phrases and not templates**, since a language counts by its own grammar. `timeWords` takes a type of the
  app's that is a `PantrixTimeWords`, eleven phrases such as `last(15, .minutes)`.
- **A new version of the library may bring a new word.** The pack goes on compiling, and says that one in English. The
  test of section 10 finds it.
- **The diagnostics tell of a language without words.** While they are on, a theme in a language the library has no pack
  for, and that was given none, is reported once.

Set `strings` together with `locale`, as above. A theme that is given a pack alone keeps it in every language.

## 6. The app's own texts {#the-app-s-own-texts}

A component takes a `String`, so an app writes `String(localized:)` where SwiftUI would take a key:

```swift
PantrixButton(String(localized: "Send", comment: "The button that sends an order"), tagKey: "send") { send() }
```

Xcode collects these into the app's String Catalog as it builds, with the comment for whoever translates them.

- **In a package**, name the package's bundle: `String(localized: "Send", bundle: .module)`. Without it the text is
  looked for in the app.
- **`tagKey` is not a text.** It stays the same in every language, so that a test finds the button in all of them.
- **`String(localized:locale:)` does not choose the language.** Its `locale` writes the numbers in the text, and the
  words stay in the language the app runs in.

### Plurals

A sentence with a count is one text, and its forms are the catalog's work. Give the count as a number:

```swift
PantrixText(String(localized: "\(orders.count) orders"))
```

In the String Catalog choose "Vary by Plural" for it. English then has two forms, Turkish one and Arabic six. A count
that was made a text first, `\(theme.strings.number(count))`, is a text to the catalog, and varies nothing.

The library's own sentences are written so that no noun has to agree with a number: "Items: 3", "3 selected". Only the
phrases of `timeWords` count.

## 7. A language written from the right {#a-language-written-from-the-right}

The theme lays its content out by its language: Arabic, Hebrew, Persian, Urdu, Pashto, Sindhi, Uyghur and Yiddish start
at the right. It sets SwiftUI's `layoutDirection`, so what is written with `leading` and `trailing` turns round by
itself.

- **Icons that point** turn round, such as the arrow of a back button, and the others do not. An icon of the app's own
  says so: `PantrixVector("next", isMirrored: true, lines: …)`. For an image it is SwiftUI's
  `flipsForRightToLeftLayoutDirection(true)`.
- **What is the same in every language stays**: the lines of code, the digits of a time, the way a progress circle
  fills.
- **What is measured from the left does not turn**: an `offset(x:)`, a drag's `translation.width`. Read
  `@Environment(\.layoutDirection)` there.
- **A `Shape` of the app's own turns round.** One that must not, such as a check mark, says so by a
  `layoutDirectionBehavior` of `.fixed`.
- **Text of both directions on one line**, such as a phone number in an Arabic sentence, needs care of its own:
  [text order](/docs/guides/text-order).

A part of a page in another language is a theme inside the theme: `PantrixTheme(locale: .arabic) { … }`. It has that
language's words and direction, and the brand's look goes on.

## 8. Searching, sorting and capitals {#searching-sorting-and-capitals}

They belong to the language too. In Turkish the small letter of `I` is `ı`, and `ç` stands between `c` and `d`:

```swift
let found = cities.filter { theme.locale.contains($0, query) }
let sorted = cities.sorted(by: theme.locale.areInOrder)
let initial = name.prefix(1).uppercased(with: Locale(identifier: theme.locale.languageTag))
```

The select, the command palette, the trees and the JSON view search this way by themselves. A table orders its rows by
the screen's comparators: [text order](/docs/guides/text-order) has the sorting of lists.

## 9. Pitfalls {#pitfalls}

- **The components speak English on a Turkish iPhone.** The project has no Turkish: section 3.
- **Half of a screen in each language.** The theme was given a language, and the app's texts were read with
  `String(localized:)`: section 4.
- **A language chosen without its region.** `en` alone writes a date field in the American order. Offer `en-GB`, or put
  the device's region after the language.
- **Xcode's right-to-left pseudolanguage does not mirror the content of a theme.** The theme's language is still
  English, and it lays out by that. Use `PantrixLocale("en", layoutDirection: .rightToLeft)`.
- **A sentence put together from pieces.** `String(localized: "Delete") + " " + name` has English's order in every
  language. Write one text with a place in it.
- **`uppercased()` with no locale.** It makes `I` out of a Turkish `i`.
- **A test that looks for words.** It fails in the next language. Look for the tag.

## 10. Testing {#testing}

`PantrixTestTheme(locale: .turkish)` draws a screen with the library's Turkish words, and its texts too where they are
read by `theme.text`. Texts read with `String(localized:)` are in the simulator's language there. A UI test starts the
app in a language, as Settings would: `app.launchArguments += ["-AppleLanguages", "(tr)", "-AppleLocale", "tr_TR"]`.

This finds the words a pack of the app's own has left in English:

```swift
@Test func `the German pack says everything in German`() {
    let english = Mirror(reflecting: PantrixStrings.english.words).children
    let german = Mirror(reflecting: PantrixStrings.german.words).children
    let left = zip(english, german).compactMap { one, other in
        "\(one.value)" == "\(other.value)" ? one.label : nil
    }
    // What German writes as English does.
    let alike: Set = ["digits", "minusSign", "listSeparator", "namedTemplate", "valueRangeTemplate"]
    #expect(Set(left).subtracting(alike).isEmpty, "\(left)")
}
```

Look at a screen once in a language with long words, German or Turkish, once from the right, and once at a large text
size. Words that fit in English are the first to be cut.

## 11. What holds this {#verification}

- `LanguageTests`: every word of the three packs beside the Compose Multiplatform library's, the sentences, dates and
  lists, the alphabet's order, searching.
- `TimeWordsTests`: the phrases of time in the three languages, Arabic's forms of a count among them.
- `ThemeTests`: a theme's language, its words and its direction, and a theme inside another.
- `DatePickerTests`: the pickers in Arabic, from the right.
- `DrawingTests`: which icons turn round.

In the demo, the page "Language and words" has the packs, a German one of the app's own, the words of time and the
search. The demo's settings change its language and its direction at once, and "Nested theme" has a part of a page in
Arabic.
