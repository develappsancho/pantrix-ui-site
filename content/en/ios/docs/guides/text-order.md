---
title: The order of text
description: This guide is about two orders. The first is the order on a line, where a text written from the right holds one written from the left: a phone number, a code or a file's name in Arabic or Hebrew. The second is the order of a list, by the alphabet of its language. It says what the library does by itself and what is left to the app.
---

## 1. The problem on a line {#the-problem-on-a-line}

A phone number looks right in every test and in an English screen. In an Arabic one its groups change places, and it is
another number:

:::table
| The text | What it looks like in a line written from the right |
| :--- | :--- |
| `+90 532 123 45 67` | `67 45 123 532 90+` |
| `1042-A` | `A-1042` |
| `2026 report.pdf` | `report.pdf 2026` |
| `C++` | `++C` |
| `-5` | `5-` |
| `https://example.com/` | `/https://example.com` |
| `2026-10-18`, after an Arabic word | `18-10-2026` |
:::

The text itself is not changed. Its characters are drawn in another order, by the rules of Unicode, and nothing is wrong
with the font or the layout.

It happens the other way round too. In an English screen `"\(name): \(count)"` with an Arabic name draws the number at
the left of the name.

:::sketch text-order
:::

## 2. How a line is put in order {#how-a-line-is-put-in-order}

- **A letter has a direction.** Latin letters run to the right, Arabic and Hebrew letters to the left. Letters of one
  direction that stand together are a run, and are never torn apart.
- **A line has a direction.** The runs are set out in it: from the right in an Arabic screen.
- **A digit takes sides.** The digits of one number run to the right in every language. Where the number stands goes by
  the letters before it, or by the line.
- **A space and a sign have none.** They go with what is on both sides of them, or with the line.

`+90 532 123 45 67` has no letter. In a line from the right it is therefore five numbers with spaces between them, set
out from the right, and not one thing. `A-1042` starts with a letter that holds the rest together, and stays as it is.
So do an e-mail address, an IBAN, `18/10/2026` and `14:05`.

Unicode has a remedy: marks that nobody sees, which set a piece of text apart. What is inside is put in order by itself,
and the line around it treats it as one thing.

```swift
extension String {
    /// This text as one piece that is written from the left: a phone number, a code, an address.
    var leftToRight: String { "\u{2066}\(self)\u{2069}" }

    /// This text as one piece in the direction of its own first letter: a name somebody typed, a file's name.
    var isolated: String { "\u{2068}\(self)\u{2069}" }
}
```

`leftToRight` is for what has one direction in the whole world. `isolated` is for what a person wrote, in a language the
app does not know.

## 3. What is done already {#what-is-done-already}

By Foundation:

- **A text that is put into a localized sentence is set apart.** `String(localized: "Call \(phone)")` puts the marks
  around `phone` where they are needed. The same is true of a `LocalizedStringResource`. It is not true of
  `String(format:)`, of `+`, nor of `"\(name): \(phone)"` without `String(localized:)`.

By the library:

- **`PantrixText` writes in the direction of the screen**, whatever its first letter is, from iOS 26 on. A Latin name in
  an Arabic list starts at the right, under the others. Before iOS 26 a text goes by its own first letter, as SwiftUI's
  `Text` does.
- **Fields start at the side of the screen**, from iOS 26 on: an e-mail address in an Arabic form stands at the right,
  under its label. Before iOS 26 digits and Latin letters start at the left of the field, as they do in the system's
  own.
- **The marks of numbers are in the pack.** The Arabic minus and percent sign carry a mark that keeps them at their
  place beside the digits.
- **A time runs from the left.** The columns of the time picker stand hour, minute in every language, and only the half
  of the day changes its side.
- **Code runs from the left.** The code block, the code editor, the JSON view and the comparison keep their lines so in
  every screen.
- **A chart writes its labels in the direction of the screen**, on the screen and in the files it makes.

The library sets nothing apart by itself. It cannot tell a phone number from a sentence.

## 4. What the app does {#what-the-app-does}

Three places are left: a text that stands alone, a text that is put together without `String(localized:)`, and a name
that is handed to a component.

```swift
struct OrderRow: View {
    let order: Order
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixText(order.phone.leftToRight)
        PantrixText(order.code.leftToRight)
        PantrixText(strings.named(order.customer.isolated, strings.number(order.items)))
        PantrixText(strings.list(order.people.map(\.isolated)))
        PantrixFileItem(name: order.invoice.isolated, size: order.invoiceSize)
    }
}
```

- **A text that stands alone** is the one that is forgotten, since nothing seems to be around it. The screen is.
- **A name in a sentence of the library's**, by `named`, `list`, `remove` and the others, is put in as it is given. So
  is the name of a chart's series and of a slice.
- **What comes from a person goes through `isolated`**: names, titles, file names, in an English screen as well.
- **In a table** the marks go into what the column writes, `{ $0.phone.leftToRight }`. Sort and search the value itself.
- **A stretch is left alone.** `09:00 – 18:00` is drawn `18:00 – 09:00` in an Arabic line, and that is right: its reader
  starts at the right. Set each end apart where it needs it, and not the whole.

To write a whole part from the left, such as a licence key with its buttons, turn the part and not the text:
`.environment(\.layoutDirection, .leftToRight)`. Its leading edge is then the left one.

## 5. A field for a phone number or a code {#a-field-for-a-phone-number-or-a-code}

A field keeps the digits and shows them in groups by its `outputTransformation`. One mark before the first digit,
U+200E, makes the groups one run from the left, whichever direction the line has:

```swift
struct PhoneField: View {
    @State private var phone = ""

    var body: some View {
        PantrixTextField(
            text: $phone,
            label: String(localized: "Phone number"),
            maxLength: 10,
            showCharacterCount: false,
            inputTransformation: PantrixInputTransformation { digits(of: $0) },
            outputTransformation: PantrixOutputTransformation { inGroups($0) },
            tagKey: "phone"
        )
        .keyboardType(.phonePad)
        .textContentType(.telephoneNumber)
    }

    /// `5321234567` as `532 123 45 67`.
    private func inGroups(_ number: String) -> String {
        guard !number.isEmpty else { return number }
        return "\u{200E}" + number.enumerated().map { ([3, 6, 8].contains($0) ? " " : "") + String($1) }.joined()
    }
}
```

`digits(of:)` is the one of the [number keyboard guide](/docs/guides/number-keyboard). The mark is only shown and is no part of
`phone`. A card's number and a code of digits take the same. An e-mail address and a code that starts with a letter need
nothing.

## 6. A pack for Hebrew {#a-pack-for-hebrew}

A pack the app makes is a copy of the English one, whose minus is a plain `-`. In a line from the right it falls behind
the number. Give the minus a mark, as Hebrew's language data has it:

```swift
extension PantrixStrings {
    static let hebrew = english.copy { words in
        words.minusSign = "\u{200E}-"
        words.close = "סגירה"
    }
}
```

The percent sign after a digit stays there by itself in Hebrew. In Arabic it needs the mark, which the library's pack
has. An Arabic pack with the digits 0 to 9 is in the [number format guide](/docs/guides/number-format).

An amount with a currency needs no thought where Foundation writes it. One that you put together, `"$" + amount`, is set
apart with `leftToRight`.

## 7. The order of a list {#the-order-of-a-list}

`sorted()` compares texts by the numbers of their letters in Unicode, which is no language's alphabet. In a list of
Turkish customers "Çelik", "İpek" and "Şahin" come after "Zeynep", and so does "ada".

```swift
["zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam"].sorted()
// cam, iğne, zeytin, Çay, çilek, öğle, ılık, şeker
```

The theme's language has its alphabet. `areInOrder` is what `sorted(by:)` takes, and `textOrder` tells how two texts
stand to each other:

```swift
let names = customers.map(\.name).sorted(by: theme.locale.areInOrder)
let sorted = customers.sorted { theme.locale.areInOrder($0.name, $1.name) }
```

- **Capitals make no difference**: "ada" and "Ada" stand together.
- **Accents do**: "resume" comes before "résumé".
- **Digits are letters**: "Order 10" comes before "Order 9". Sort by the number where there is one. For the names of
  files Foundation has `localizedStandardCompare`, in the device's language.

A table's column of text takes the order with `textOrder`:

```swift
struct CustomerTable: View {
    let customers: [Customer]
    @Environment(\.pantrixTheme) private var theme
    @State private var sort = [PantrixDataTableSort("name")]

    var body: some View {
        let columns: [PantrixDataTableColumn<Customer>] = [
            .text(
                key: "name",
                header: String(localized: "Customer"),
                sortable: true,
                textOrder: theme.locale.textOrder
            ) { $0.name },
            .text(key: "city", header: String(localized: "City")) { $0.city }
        ]
        PantrixDataTable(rows: customers.sorted(by: sort.comparator(columns)), columns: columns, sort: $sort)
    }
}
```

A column without it is sorted without regard to case, by the numbers of the letters. A table whose pages come from a
server is sorted there, since two sorters do not agree on every letter.

## 8. Pitfalls {#pitfalls}

- **The marks travel with the text.** A text with marks that is copied, sent or stored has them in it, and a phone
  number with one is refused elsewhere. Put them on where the text is shown, and never on the value:
  `clipboard.copyText(order.phone)`, `tel:` with `order.phone`. In a `PantrixText` with `selectable: true` a person
  copies them too.
- **Comparing with what is on the screen.** `label == "Call +90 532"` is false in an Arabic app, where Foundation put
  marks in. Find the text by its tag.
- **Marks that are not closed.** U+2066 and U+2068 want a U+2069 after them. Use the two helpers and not the characters.
- **The old marks of embedding**, U+202A to U+202E. They change what stands beside them. The isolates came to replace
  them.
- **Turning the text round by hand.** A string that was reversed for the eye is wrong for VoiceOver, for a search and in
  the other language.
- **A look at an English text in a mirrored layout.** `PantrixLocale("en", layoutDirection: .rightToLeft)` shows the
  layout. Mixed lines are seen with Arabic or Hebrew words and real phone numbers.

## 9. Testing {#testing}

A test cannot tell how a line is drawn. The text of a label is the same characters in every order. Look at the screen,
in `PantrixTestTheme(locale: .arabic)` or in a preview, with a phone number, a code that starts with a digit, a file's
name and an amount under nought.

What can be tested is that the marks are there, and the order of a list:

```swift
@Test func `customers are in the order of the Turkish alphabet`() {
    let names = ["Zeynep", "Çelik", "İpek", "ada", "Cem", "Ilgın"]
    let sorted = names.sorted(by: PantrixLocale.turkish.areInOrder)
    #expect(sorted == ["ada", "Cem", "Çelik", "Ilgın", "İpek", "Zeynep"])
}
```

## 10. What holds this {#verification}

- `TextFieldTests`: a time, an e-mail address and an Arabic word start on their form's side, in English and in Arabic.
- `NumbersTests`: the marks in the Arabic minus and percentage.
- `DatePickerTests`: the hour stands before the minute in Arabic, and the week runs from the right.
- `LanguageTests`: the Turkish alphabet, letter by letter, and the names of a list.
- `ScreenshotTests`: pictures from the right of a chart, a breadcrumb and a pagination.

How a line with both directions is put in order is Unicode's and the system's work, and no test here looks at one.

In the demo, "Right to left" on the page "Text Area" has an Arabic field, "Sorting by a press on a header" on the page
"Data Table" sorts by the alphabet, and the switch "Right to left" in the settings mirrors every page.
