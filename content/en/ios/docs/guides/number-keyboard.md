---
title: Fields for numbers
description: This guide is about a field a number is typed in: which keyboard it asks for on an iPhone and an iPad, how the number is sent from a keyboard without a return key, what the field lets in, and how an amount of money is typed, shown and read.
---

## 1. The problem {#problem}

iOS has a pad of large digits for numbers, and it leaves three things to the app:

- **An iPhone's number pad has no return key.** It has ten digits and a key that deletes. A field that is to send its
  number, or go on to the next field, has nothing there to do it with. `submitLabel` and `onSubmit` are never seen.
- **A keyboard is no rule.** It is what iOS shows, not what the field takes. A paste, dictation and an attached keyboard
  put letters in a field with a number pad.
- **The decimal pad has one mark, and it is the region's.** On an iPhone set to Türkiye it is a comma, whatever language
  the app is in. The text is then `12,5`, and `Double("12,5")` is nil.

Nothing of this shows in a test, where text is put in the field without a keyboard.

:::sketch number-keyboard
:::

## 2. Asking for the keyboard {#asking-for-the-keyboard}

`numberKeyboard(decimal:withReturnKey:)` goes on a field, one of the library's or SwiftUI's own:

:::table
| Call | The keyboard | Return key |
| :--- | :--- | :--- |
| `.numberKeyboard()` | The number pad: digits alone | None on an iPhone |
| `.numberKeyboard(decimal: true)` | The decimal pad: digits and the region's mark | None on an iPhone |
| `.numberKeyboard(withReturnKey: true)` | Numbers and punctuation, a full keyboard that opens on its digits | Yes |
:::

- With `withReturnKey` the other parameter changes nothing: that keyboard has every mark.
- Autocorrection is off in all three.
- The date and the time fields and `PantrixPageJump` ask for the third by themselves.

Which one to take depends on what the field does. A field in the middle of a form, with a button under it, is best with
the pad: its keys are larger. A field that does something as it is finished needs the return key.

## 3. A number that is sent {#a-number-that-is-sent}

```swift
struct QuantityField: View {
    @State private var quantity = ""
    let onQuantity: (Int) -> Void

    var body: some View {
        PantrixTextField(
            text: $quantity,
            label: String(localized: "Quantity"),
            maxLength: 4,
            showCharacterCount: false,
            inputTransformation: PantrixInputTransformation { digits(of: $0) },
            tagKey: "quantity"
        )
        .numberKeyboard(withReturnKey: true)
        .submitLabel(.done)
        .onSubmit { if let number = Int(quantity) { onQuantity(number) } }
    }
}

/// The digits of a text, in any script, as `0` to `9`.
func digits(of text: some StringProtocol) -> String {
    text.compactMap(\.wholeNumberValue).filter { $0 < 10 }.map(String.init).joined()
}
```

- **`submitLabel`** says what stands on the return key, and **`onSubmit`** what it does. Both are SwiftUI's.
- **In a form**, give the last field the `form`: its return key then submits it. The fields before it move the focus in
  `onSubmit`.
- **With the pad instead**, the page needs another way to put the keyboard away: a button, a tap beside the field, or a
  bar over the keyboard. The [keyboard dismissal guide](/docs/guides/keyboard-dismissal) has them.

## 4. What the field lets in {#what-the-field-lets-in}

`inputTransformation` sees every change before it is in the field, typed or pasted, and gives the text to keep.
`digits(of:)` above leaves out what is no digit, and turns the digits of any script into `0` to `9`.

The second half matters. On an iPhone in Arabic the number pad can write `٤٥`, and `Int("٤٥")` is nil. `isNumber` is no
test for a digit either: it is true of `½` and of `²`. `wholeNumberValue` gives the digit.

`maxLength` counts what the transformation leaves, and turns down an edit that passes it whole.

## 5. An amount {#an-amount}

An amount is three things at once, and it helps to keep them apart:

:::table
| | Turkish | English | Arabic |
| :--- | :--- | :--- | :--- |
| What the field keeps | `1250000,5` | `1250000.5` | `1250000٫5` |
| What it shows | `1.250.000,5` | `1,250,000.5` | `١٬٢٥٠٬٠٠٠٫٥` |
| What the app counts with | `Decimal`, 1250000.5 | The same | The same |
:::

```swift
/// An amount as a person types it, in the marks of a theme's language.
struct AmountText {
    let strings: PantrixStrings

    /// What the field keeps of what was typed: digits, and the language's mark with two digits after it.
    func kept(_ typed: String) -> String {
        let marks = ".,\u{066B}"
        let parts = typed.split(omittingEmptySubsequences: false) { marks.contains($0) }.map { digits(of: $0) }
        // Between two marks stand three digits: the ones before the last mark only set the thousands apart.
        let isGrouped = parts.dropFirst().dropLast().allSatisfy { $0.count == 3 }
        let isOwnMark = typed.filter(marks.contains) == strings.decimalSeparator
        let last = parts[parts.count - 1]
        guard parts.count > 1, !isGrouped || isOwnMark || last.count < 3 else {
            return String(parts.joined().prefix(12))
        }
        let whole = isGrouped ? parts.dropLast().joined() : parts[0]
        let fraction = isGrouped ? last : parts[1]
        return whole.prefix(12) + strings.decimalSeparator + fraction.prefix(2)
    }

    /// What the field shows: the thousands set apart, in the language's digits.
    func shown(_ kept: String) -> String {
        let parts = kept.split(separator: strings.decimalSeparator, omittingEmptySubsequences: false)
        let written = parts.map { $0.compactMap(\.wholeNumberValue).map(strings.number) }
        let whole = written[0].enumerated().map { place, digit in
            let startsAGroup = place > 0 && (written[0].count - place).isMultiple(of: 3)
            return (startsAGroup ? strings.groupSeparator : "") + digit
        }
        return whole.joined() + written.dropFirst().map { strings.decimalSeparator + $0.joined() }.joined()
    }

    /// The amount to count with, or nil while there is none.
    func value(_ kept: String) -> Decimal? {
        let plain = kept.replacing(strings.decimalSeparator, with: ".")
        return digits(of: kept).isEmpty ? nil : Decimal(string: plain, locale: Locale(identifier: "en_US_POSIX"))
    }
}
```

`kept` takes the comma and the point alike, since the pad writes its region's. One mark with at most two digits after it
is the amount's, whichever it is. So `12.5` typed in a Turkish form is `12,5`, and `1.250,50` or `1,250.50` pasted from
anywhere is the same amount. A single mark with three digits after it is read by the language: `1.250` is 1250 in
Turkish and 1.25 in English.

The field puts the three to work:

```swift
struct TransferAmount: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var amount = ""

    var body: some View {
        let text = AmountText(strings: theme.strings)
        PantrixAutoResizeTextField(
            text: $amount,
            label: String(localized: "Amount"),
            placeholder: theme.strings.number(0),
            textStyle: theme.typography.headline,
            inputTransformation: PantrixInputTransformation { text.kept($0) },
            outputTransformation: PantrixOutputTransformation { text.shown($0) },
            tagKey: "amount",
            trailingIcon: { PantrixText("TL") }
        )
        .numberKeyboard(decimal: true)
        PantrixButton(String(localized: "Send"), tagKey: "send") { send(text.value(amount)) }
            .disabled(text.value(amount) == nil)
    }
}
```

- **What is only shown is not in the text.** An `outputTransformation` may put characters between the text's own, and
  the caret passes them by. `amount` has no thousands marks.
- **`PantrixAutoResizeTextField`** sets the amount smaller as it grows, so that all of it is seen. A `PantrixTextField`
  takes the same parameters.
- **Read the amount where it is used**, as the button does. A number kept beside the text would have to follow it at
  every key.

## 6. Other fields of digits {#other-fields-of-digits}

:::table
| What is typed | Keyboard | Besides |
| :--- | :--- | :--- |
| A PIN | `.numberKeyboard()` on a `PantrixSecureTextField` | `maxLength` |
| A code that came in a message | `.numberKeyboard()` | `.textContentType(.oneTimeCode)`: iOS offers the code |
| A phone number | `.keyboardType(.phonePad)` | `.textContentType(.telephoneNumber)`. This pad has no return key either |
| A card's number | `.numberKeyboard()` | An `outputTransformation` that sets groups of four apart |
| A day, a time | A date or a time field | Nothing: [dates and times](/docs/guides/date-time) |
:::

A phone number, a code and a card's number are texts and no numbers: keep them as a `String`, since a nought at the
start is part of them. In a language written from the right they need a mark of direction too:
[text order](/docs/guides/text-order).

## 7. An iPad, and an attached keyboard {#an-ipad-and-an-attached-keyboard}

- **An iPad shows a number pad in its own way**: as a small pad that floats, or as the whole keyboard, open on its
  digits. Whether it has a return key depends on which of the two it is. Lay nothing out by its size, and ask with
  `withReturnKey: true` where the field needs the key.
- **With an attached keyboard there is no pad at all**, and every letter is there. The transformation of section 4 keeps
  them out. Return calls `onSubmit` whichever keyboard type was asked for.

## 8. What the library does not do {#limits toc="8. What it does not do"}

- It does not keep letters out by itself. `numberKeyboard` asks for a keyboard and no more.
- It does not read a number out of a text. `AmountText` above is the app's.
- It puts no "Done" bar over a number pad. SwiftUI's `ToolbarItemGroup(placement: .keyboard)` is there for one.
- It has no field with a plus and a minus button.

## 9. Pitfalls {#pitfalls}

- **`onSubmit` on a number pad.** It compiles, and on an iPhone nothing calls it. Ask for `withReturnKey: true`.
- **`Decimal(string:locale:)` for a pasted amount.** It stops at the first character it cannot read and gives what it
  has: `1.250,50` in Turkish comes out as 1. Give it a text with a point and no thousands marks, as `value` does.
- **A mark that is kept from another language.** `amount` holds the mark of the language it was typed in. Where the
  language changes with a half-typed amount on the screen, put it through `kept` again.
- **`.keyboardType` after `.numberKeyboard()`.** Both set one value, and the one nearer the field wins.
- **A minus.** The number pad and the decimal pad have none. For a number that may be under nought take
  `withReturnKey: true`, and let the minus through in the transformation.

## 10. Testing {#testing}

A test does not see the keyboard. What it can see is the rule, which is why `AmountText` is a type of its own and not a
closure in the field:

```swift
@Test func `an amount is kept in the language's mark, however it was typed`() {
    let turkish = AmountText(strings: .turkish)
    for typed in ["1250,50", "1250.50", "1.250,50", "1,250.50", "١٢٥٠٫٥٠"] {
        #expect(turkish.kept(typed) == "1250,50")
    }
    #expect(turkish.kept("1.250") == "1250", "a point sets thousands apart in Turkish")
    #expect(turkish.shown("1250000,5") == "1.250.000,5")
    #expect(turkish.value("1250,5") == Decimal(string: "1250.5"))
}
```

Open every field that takes a number once on an iPhone, with the Simulator's software keyboard on (I/O, Keyboard, Toggle
Software Keyboard). That the return key is there and does its work is seen only so.

## 11. What holds this {#verification}

- `InteractionTests`: which keyboard each call asks for.
- `FieldEditTests` and `TextFieldTests`: what a transformation does to a text that is typed and pasted, and where the
  caret goes.
- `DateFieldTests`: the fields that ask for the third keyboard, typed into and pasted into.

In the demo, "A field of numbers and the return key" on the page "Text Field", and "An amount set large" on "Auto Resize
Text Field".
