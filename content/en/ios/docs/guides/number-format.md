---
title: Numbers and amounts
description: This guide is about writing a number for a person: an amount, a percentage, a count, a file's size. It says where the marks and the digits come from, what a table and a chart write by themselves, and what an app does with money.
---

## 1. The problem {#problem}

- **A number has no language.** `"\(1234567.891)"` is `1234567.891` on every screen. A Turkish reader expects
  `1.234.567,89`.
- **Foundation's formatters read the device.** `total.formatted()` follows the device's region and its setting "Number
  Format". In an app whose language is chosen in the app, a screen in Turkish then has numbers written for the device's
  region.
- **The marks come from the system's language data.** An update of iOS can change a space or an abbreviation, and a test
  that compares texts fails.
- **A half is rounded to the even digit.** Foundation writes 2.5 with no fraction as `2`, and 3.5 as `4`.
- **A `Double` holds no 1.005.** It holds a number a hair under it. Foundation writes that with two digits as `1.00`,
  where a person expects `1.01`.

:::sketch number-format
:::

## 2. The library's answer {#the-library-s-answer}

The theme's words, `theme.strings`, write numbers too. They reckon the digits themselves and ask nothing of the system,
so one value is the same text on every device and in every test.

- **The marks are the language's.** The decimal mark, the mark between groups of three, the ten digits, the minus and
  the patterns of the percentage and of the short form are fields of `PantrixStrings`, beside the words.
- **A half goes away from nought.** 2.5 becomes 3 and -2.5 becomes -3.
- **What is rounded is the number as it was written.** 1.005 with two digits is `1.01`.

```swift
struct Totals: View {
    let revenue: Double
    let followers: Int
    let done: Double
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixText(strings.decimal(revenue))
        PantrixText(strings.compact(Double(followers)))
        PantrixText(strings.percent(done))
    }
}
```

:::table
| Call | English | Turkish | Arabic |
| :--- | :--- | :--- | :--- |
| `decimal(1_234_567.891)` | `1,234,567.89` | `1.234.567,89` | `١٬٢٣٤٬٥٦٧٫٨٩` |
| `decimal(2.5, minFractionDigits: 2)` | `2.50` | `2,50` | `٢٫٥٠` |
| `decimal(1_234_567.5, grouped: false)` | `1234567.5` | `1234567,5` | `١٢٣٤٥٦٧٫٥` |
| `compact(1234)` | `1.2K` | `1,2 B` | `١٫٢ ألف` |
| `compact(2_500_000)` | `2.5M` | `2,5 Mn` | `٢٫٥ مليون` |
| `percent(0.256)` | `26%` | `%26` | `٢٦٪` |
| `percent(-0.05)` | `-5%` | `-%5` | `-٥٪` |
| `number(2026)` | `2026` | `2026` | `٢٠٢٦` |
| `fileSize(1_234)` | `1.2 KB` | `1,2 KB` | `١٫٢ كيلوبايت` |
:::

- **`decimal`** writes a quantity. It has two digits after its mark at the most and no noughts at the end, unless
  `fractionDigits` and `minFractionDigits` say otherwise.
- **`compact`** counts in thousands, millions, billions and trillions. What rounds to a thousand of one is written in
  the next: 999,950 is `1M`, and not `1000K`.
- **`percent`** takes a share, 1 for the whole. A percentage that is 25.6 already is divided by a hundred first.
- **`number`** writes a whole number that names or counts something, in one run: a year, a page. `decimal(2026)` would
  be `2,026`.
- **`fileSize`** counts by the thousand, as iOS does.

What is not a number is written `NaN` and what has no end `∞`. A quantity under nought that rounds to nought has no
minus.

## 3. Money {#money}

An app keeps an amount as a `Decimal`, which holds 0.10 exactly. The library writes a `Double`, which has fifteen digits
that can be trusted: enough to write any amount up to a trillion with its cents.

```swift
extension PantrixStrings {
    /// An amount with its two digits after the mark, and no currency: `1.250,50` in Turkish.
    func money(_ amount: Decimal) -> String {
        decimal(NSDecimalNumber(decimal: amount).doubleValue, minFractionDigits: 2)
    }
}
```

The currency is not part of it, since its sign stands before the number in one language and after it in another. There
are two ways:

- **One currency: a text of the app's.** `String(localized: "\(theme.strings.money(total)) TL")` is a sentence with a
  place in it. Each language's translation puts the sign where the language has it.
- **Any currency: Foundation's format.** It knows the sign, its place and how many digits a currency has. Give it the
  theme's language:

```swift
struct Price: View {
    let amount: Decimal
    /// The currency by ISO 4217: `TRY`, `JPY`.
    let currency: String
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let locale = Locale(identifier: theme.locale.languageTag)
        PantrixText(amount.formatted(.currency(code: currency).locale(locale)))
    }
}
```

Use one of the two on a screen. Foundation rounds a half to the even digit, and takes its digits from the language's
data: for `ar` without a region it writes `1,250.50`, where the library's Arabic writes `١٬٢٥٠٫٥٠`.

## 4. In a table {#in-a-table}

A `PantrixDataTable` writes what it is given. A column of numbers takes three things: its text, its order and its side.

```swift
struct OrderTable: View {
    let orders: [Order]
    @Environment(\.pantrixTheme) private var theme
    @State private var sort = [PantrixDataTableSort("total", descending: true)]

    var body: some View {
        let strings = theme.strings
        let columns: [PantrixDataTableColumn<Order>] = [
            .text(key: "customer", header: String(localized: "Customer"), sortable: true) { $0.customer },
            .text(
                key: "total",
                header: String(localized: "Total"),
                alignment: .trailing,
                comparator: { $0.total < $1.total }
            ) { strings.decimal($0.total, minFractionDigits: 2) }
        ]
        PantrixDataTable(rows: orders.sorted(by: sort.comparator(columns)), columns: columns, sort: $sort)
    }
}
```

- **`comparator` compares the numbers.** Without it a sortable column of text is ordered by its text, where 10 comes
  before 9.
- **The same digits after the mark in every row.** With `minFractionDigits: 2` and `.trailing` the marks stand under
  each other.

## 5. In a chart {#in-a-chart}

A chart writes its values by itself, in the theme's language:

:::table
| Where | What it writes |
| :--- | :--- |
| Beside the axis | In full where the axis ends under ten thousand, and short from there on, `12K`, unless its marks would then read alike |
| In the tooltip and to a screen reader | In full, with `decimal` |
| Beside a mark, with `PantrixChartDataLabels` | As the axis is told to; in full under ten thousand and short from there on where it is told nothing |
:::

`PantrixChartAxis(format:)` gives an axis a writing of its own, which holds in all three places.
`PantrixChartTooltip(format:)` gives the tooltip another:

```swift
struct SalesChart: View {
    let months: [Month]
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixChart(
            series: [
                PantrixBarSeries(
                    key: "orders",
                    name: String(localized: "Orders"),
                    data: months,
                    x: { $0.name },
                    y: { $0.orders }
                ),
                PantrixLineSeries(
                    key: "returns",
                    name: String(localized: "Return rate"),
                    data: months,
                    x: { $0.name },
                    y: { $0.returnRate },
                    axis: .second
                )
            ],
            yAxis: PantrixChartAxis(format: { strings.compact($0) }),
            secondYAxis: PantrixChartAxis(format: { strings.percent($0, fractionDigits: 1) })
        )
    }
}
```

Each value is written by its own axis: the orders as a count and the rate as a percentage. Do not give the tooltip a
`format` in such a chart, since one closure would write both.

A place along the chart that is a whole number, such as a year, is written in the theme's digits in one run.

## 6. What the components count by themselves {#what-the-components-count-by-themselves}

These write their numbers in the theme's language with nothing to do for the app: the count of a `PantrixBadge` (`99+`,
or `1.2K` with `compact`), a text field's counter of characters, the pages of a `PantrixPagination`, the size of a file
in a `PantrixFileItem`, the zoom of a `PantrixGraph` and the days of a calendar. A share that a `PantrixProgressCircle`
tells a screen reader is a `percent`.

A text you write yourself is yours to format: `"\(count)"` in a label is in the digits of English beside a badge in the
digits of Arabic. Use `theme.strings.number(count)`.

## 7. Marks and digits of another language {#marks-and-digits-of-another-language}

The library has the marks of English, Turkish and Arabic. A theme in any other language writes numbers as English does
until the app gives it a pack:

```swift
extension PantrixStrings {
    static let german = english.copy { words in
        words.decimalSeparator = ","
        words.groupSeparator = "."
        words.percentTemplate = "{number}\u{00A0}%"
        words.thousandsTemplate = "{number}\u{00A0}Tsd."
        words.millionsTemplate = "{number}\u{00A0}Mio."
        words.billionsTemplate = "{number}\u{00A0}Mrd."
        words.trillionsTemplate = "{number}\u{00A0}Bio."
    }
}
```

`digits` holds the ten digits, nought first. The Arabic pack has Arabic's own. Arabic is written with English's digits
in part of the Gulf and in the Maghreb, and an app for readers there takes them, with the marks that belong to them:

```swift
extension PantrixStrings {
    /// Arabic as it is written with the digits 0 to 9.
    static let arabicWithWesternDigits = arabic.copy { words in
        words.digits = PantrixStrings.english.digits
        words.decimalSeparator = "."
        words.groupSeparator = ","
        words.percentTemplate = "{number}\u{200E}%\u{200E}"
        words.minusSign = "\u{200E}-"
    }
}
```

The marks of direction in it keep the percent sign and the minus on their side of the digits
([text order](/docs/guides/text-order)). The Arabic words that count time ("آخر ١٥ دقيقة") write Arabic's digits whatever
`digits` is. An app that shows them beside such numbers gives the pack `timeWords` of its own.

A pack that could not be read stops the app where it is made: with no decimal mark, with one that is the same as the
group's, with other than ten digits, or with a pattern that has no `{number}`.

## 8. What the library does not do {#limits toc="8. What it does not do"}

- **Currencies.** Section 3.
- **Groups of other sizes.** India's `12,34,567` is written `1,234,567`, and four digits are grouped in every language.
- **Units.** `12 km` is a text of the app's, or Foundation's `Measurement`.
- **Plurals.** "1 file" and "2 files" are the app's texts: the [language guide](/docs/guides/language) has plurals.
- **Reading.** Nothing here goes from a text back to a number. The [number keyboard guide](/docs/guides/number-keyboard) reads
  an amount that was typed.
- **The device's "Number Format" setting.** The theme's language decides.

## 9. Pitfalls {#pitfalls}

- **An invisible space.** The space in `1,2 B` is a no-break space, U+00A0, so that the number is not parted from its
  word at a line's end. A test that compares with a plain space fails. Write `"1,2\u{00A0}B"`.
- **Marks of direction.** The Arabic percentage ends with an invisible U+061C, and the Arabic minus begins with one.
- **A whole number of more than fifteen digits.** It loses its last ones on the way through a `Double`. Such a number is
  mostly an identifier: write it as a text.
- **A year with `decimal`.** `2,026`. Use `number`.
- **Two formatters on one screen.** Foundation's and the library's do not agree on every half, space and digit. Choose
  one for each kind of number.
- **A written number is for the eyes.** Send the number itself to a server, and never read one back out of a label.

## 10. Testing {#testing}

The functions need no view and no simulator's language:

```swift
@Test func `a total is written as Turkish writes it`() {
    #expect(PantrixStrings.turkish.decimal(1_234_567.891) == "1.234.567,89")
    #expect(PantrixStrings.turkish.compact(1_234_567) == "1,2\u{00A0}Mn")
    #expect(PantrixStrings.turkish.percent(0.256) == "%26")
}
```

A screen is tested in a language with `PantrixTestTheme(locale: .turkish)`. Its numbers are then Turkish on every
machine, whatever the simulator's region is. A number that was written with `formatted()` and no locale shows itself
there.

## 11. What holds this {#verification}

- `NumbersTests`: the marks and digits of the three languages, the rounding, hundredths up to two thousand written back,
  the short form, percentages, packs of an app's own.
- `LanguageTests`: the size of a file, and that the marks are the same as the Compose Multiplatform library's.
- `ChartDrawingTests`: what a chart writes beside its axes and its marks.

In the demo, "Three packs" on the page "Language and words" writes one number in three languages, and the pages of the
charts give their axes formats of their own.
