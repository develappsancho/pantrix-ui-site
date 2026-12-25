---
title: Date and time
description: This guide is about the days, the times and the moments of an app: which types the pickers and the fields take, how a day and a time become a moment, what a time zone and daylight saving do to them, how they are written and read by the language, what "today" is, and how they are stored and sent.
---

## 1. The problem {#problem}

Foundation has one type for all of it, `Date`, and a `Date` is a moment: a number of seconds, the same everywhere. It is
the right type for "sent at". It is the wrong one for a birthday, a due date or an opening hour.

- **A moment falls on different days.** 17 October, half past midnight in Istanbul is still 16 October in London. A
  birthday kept as a `Date` moves by a day when it is read in another time zone.
- **SwiftUI's `DatePicker` gives a `Date` too.** A day chosen in it comes with a time and with the device's time zone,
  and the app has to take both away again.
- **A day is not 86,400 seconds.** On the day a clock is put forward it has 23 hours, and on the day it is put back 25.
- **`Calendar.current` is the person's.** On an iPhone set to the Buddhist calendar the year 2026 is 2569.
- **Today ends.** A screen that is left open over midnight shows yesterday as today, unless something draws it again.

The library keeps the three apart. A day is a `PantrixDate`, a time by the clock on the wall is a `PantrixTime`, and a
moment stays a `Date`.

:::sketch date-time
:::

## 2. The types {#the-types}

:::table
| Type | What it is | Example |
| :--- | :--- | :--- |
| `PantrixDate` | A day of the Gregorian calendar, with no time and no time zone | A birthday, a due date |
| `PantrixDateRange` | A stretch of days, its first and its last in it | A stay, a leave |
| `PantrixTime` | A time by the clock on the wall, 0:00 to 23:59:59, with no day and no time zone | An opening hour, an alarm |
| `Date` | A moment, the same everywhere | When a message was sent |
| `PantrixTimePoint` | A moment as a person says it: now, an amount of time from now, or a moment that does not move | "15 minutes ago" |
| `PantrixTimeRange` | A stretch between two such points | "The last 15 minutes" |
| `PantrixUTCOffset` | How far a clock is ahead of UTC at a moment, in seconds: a closure | The clock of a hotel |
| `PantrixClock` | The time a screen reads: what is now, and by which offset | The device's, or a test's |
:::

`PantrixDate`, `PantrixTime` and `PantrixDateRange` are checked as they are made: the 30th of February, 25 o'clock or a
stretch that ends before it starts stops the app. What comes from outside the app is read with `parse`, which gives nil
instead.

```swift
let due = PantrixDate(year: 2026, month: 10, day: 31)
due.adding(days: 1)                    // 2026-11-01
due.adding(months: 1)                  // 2026-11-30, the month's last day
due.dayOfWeek                          // 6: Monday is 1 and Sunday 7
due < PantrixDate.today()              // days are compared

let stay = PantrixDateRange(start: due, end: due.adding(days: 3))
stay.contains(due)                     // true
stay.end.epochDays - stay.start.epochDays   // 3 nights
```

`adding(months:)` and `adding(years:)` land on the month's last day where it is too short. Going back does not always
give the day you started from: 31 January and one month is 28 February, and a month before that is 28 January.

## 3. Having a day chosen {#having-a-day-chosen}

There are two ways, and a form often has both: a calendar for a day the person looks for, and a field for one they know.

:::table
| | `PantrixDatePicker` | `PantrixDateTextField` |
| :--- | :--- | :--- |
| What it is | A calendar that stands where you put it | A text field with a button that opens the calendar |
| Good for | A delivery day, a stay | A birthday, the start of a contract |
| Its binding | `PantrixDate?`, or `PantrixDateRange?` for a stretch | `PantrixDate?` |
:::

```swift
struct DeliveryForm: View {
    @State private var delivery: PantrixDate?
    @State private var leave: PantrixDateRange?

    var body: some View {
        PantrixToday { today in
            PantrixDateTextField(
                value: $delivery,
                label: String(localized: "Delivery day"),
                minDate: today.adding(days: 1),
                maxDate: today.adding(months: 1),
                isDateEnabled: { $0.dayOfWeek <= 5 },
                tagKey: "delivery"
            )
        }
        PantrixDatePicker(selectedRange: $leave, tagKey: "leave")
    }
}
```

- **Bounds.** `minDate` and `maxDate` are the first and the last day that can be chosen, and `isDateEnabled` leaves out
  some between them. In the calendar those days are faint. The field says under its box what is wrong with one that was
  typed.
- **A stretch.** The first press chooses its first day and the second its last. A press on a day before the first starts
  it again there. The binding is set once both are chosen.
- **The box.** `PantrixDateFilledTextField` is the same field with its label inside the box.
- **What the calendar opens in.** `presentation` is `.adaptive` unless you say otherwise: a sheet in a window as narrow
  as a phone, and a popover under the box in a wider one.
- **The first day of the week.** It is the language's, `theme.locale.firstDayOfWeek`: Monday in Turkish, Saturday in
  Arabic and Sunday in every other language. `firstDayOfWeek` changes it for one calendar. The
  [language guide](/docs/guides/language) says how to change it for the whole app.

## 4. What is typed and pasted {#what-is-typed-and-pasted}

A date field takes digits alone. The mark between the parts comes by itself: `18102026` shows as `18.10.2026` in Turkish
and `10182026` as `10/18/2026` in American English. The digits of any script are taken, and shown in the language's own.

The order and the mark come from the theme's language and region, by `PantrixDateFieldFormat.of(_:)`:

:::table
| Language | Shown as | Format |
| :--- | :--- | :--- |
| Turkish, German, Russian, Polish | `18.10.2026` | `.dayMonthYearDots` |
| British and most other English, French, Spanish, Arabic | `18/10/2026` | `.dayMonthYearSlashes` |
| American English, English with no region | `10/18/2026` | `.monthDayYearSlashes` |
| Canadian English, Swedish, a language the library has no order for | `2026-10-18` | `.iso` |
:::

`format` gives a field another. For a day that must never be misread, such as one on a contract, `.iso` reads the same
in every language.

**A day that is pasted** is read as it is written: in the field's order, or else with the year first. `2026-10-18`
pasted into a Turkish field becomes `18.10.2026`. A year of two digits is one of the hundred years around today, from 80
before it to 19 after. A text that is not read so, `10/18/2026` in a field that puts the day first, goes in by its
digits, and the field says that there is no such day. It does not guess which part is the month.

**The value is nil until the day is whole.** While the field is empty, half typed, or holds a day it does not take,
`value` is nil and what was typed stays on the screen. To tell an empty field from a half-typed one, keep a
`PantrixDateTextFieldState` and give it to the field as `state:`. Its `date` is the day, and its `text` the digits typed
so far.

In a form the field takes `field:`, and `PantrixRule.required(_:)` catches digits that make no day, since they leave the
value nil. The time field works the same way with `PantrixTimeTextFieldState` and its `time`.

## 5. Having a time chosen {#having-a-time-chosen}

`PantrixTimePicker` chooses a time from columns, and `PantrixTimeTextField` has it typed: `930` becomes `09:30`, and
`14:30`, `14.30`, `1430` and `2:30 PM` are read when they are pasted. Both take a `PantrixTime?`.

```swift
struct OpeningField: View {
    @State private var opens: PantrixTime?

    var body: some View {
        PantrixTimeTextField(
            value: $opens,
            label: String(localized: "Opens at"),
            minTime: PantrixTime(hour: 7, minute: 0),
            maxTime: PantrixTime(hour: 22, minute: 0),
            minuteStep: 15,
            is24Hour: Locale.autoupdatingCurrent.countsTwentyFourHours,
            tagKey: "opens"
        )
    }
}

extension Locale {
    /// Whether this locale's clock has twenty-four hours.
    var countsTwentyFourHours: Bool { hourCycle == .zeroToTwentyThree || hourCycle == .oneToTwentyFour }
}
```

- **Past midnight.** Where `minTime` is after `maxTime` the times run past midnight: 22:00 to 06:00 is a night.
- **The step is the picker's.** `minuteStep` sets the minutes of the picker's column. A minute between them can still be
  typed.
- **Twelve hours or twenty-four is yours to say.** `is24Hour` is true unless you say otherwise, in every language. The
  library does not read the person's setting. `countsTwentyFourHours` above does: the current locale's `hourCycle`
  follows the switch "24-Hour Time" in the device's Settings, and the region's habit where the person left it alone.

The time itself does not change: `10:00 PM` is `PantrixTime(hour: 22, minute: 0)` whichever way it is shown.

## 6. Writing them in the language {#writing-them-in-the-language}

The theme's words write days and times, in the language's order, names and digits:

```swift
let strings = theme.strings
PantrixText(strings.date(day: day.day, month: day.month, year: day.year))
PantrixText(strings.time(hour: time.hour, minute: time.minute, is24Hour: false))
```

:::table
| Call | English | Turkish | Arabic |
| :--- | :--- | :--- | :--- |
| `date(day:month:year:)` | `Oct 17, 2026` | `17 Eki 2026` | `١٧ أكتوبر ٢٠٢٦` |
| `fullDate(day:month:year:)` | `October 17, 2026` | `17 Ekim 2026` | `١٧ أكتوبر ٢٠٢٦` |
| `longDate(day:month:year:)` | `Saturday, October 17, 2026` | `17 Ekim 2026 Cumartesi` | `السبت، ١٧ أكتوبر ٢٠٢٦` |
| `dayMonth(day:month:)` | `Oct 17` | `17 Eki` | `١٧ أكتوبر` |
| `time(hour:minute:is24Hour:)`, by twelve | `2:05 PM` | `ÖS 2:05` | `٢:٠٥ م` |
| `clock(hour:minute:)` | `14:05` | `14:05` | `١٤:٠٥` |
:::

Amounts of time have words of their own, `theme.strings.timeWords`: `ago(2, .hours, approximate: true)` is "~ 2 hours
ago". Each language counts by its own grammar there.

For a form the library does not write, format the moment with Foundation, and give it the theme's language:
`moment.formatted(.dateTime.weekday().hour().locale(Locale(identifier: theme.locale.languageTag)))`.

## 7. Time zones and daylight saving {#time-zones-and-daylight-saving}

A day and a time become a moment on some clock. Without one it is the device's:

```swift
let moment = day.at(time)                                  // on the device's clock
let back = (PantrixDate(moment), PantrixTime(moment))      // the day and the time it shows there
```

For another place, give the offset of its clock. It is a closure and not a number, since the offset changes with the
seasons:

```swift
extension TimeZone {
    /// How far the clocks of this time zone are ahead of UTC at a moment.
    var utcOffset: PantrixUTCOffset { { moment in TimeInterval(secondsFromGMT(for: moment)) } }
}

extension Flight {
    /// When the flight leaves: its day and its time are written by the airport's clock.
    var departure: Date { day.at(time, offsetAt: airport.utcOffset) }
}
```

The day a moment falls on there is `PantrixDate(moment, offset: zone.utcOffset(moment))`.

Two nights a year are not like the others, where the clocks are changed:

- **A time that is skipped.** Where two o'clock becomes three, 02:30 does not exist. `at` gives the moment that is as
  far after the change as the time was asked for, 03:30.
- **A time that comes twice.** Where three o'clock becomes two again, 02:30 comes twice. `at` gives the first.

## 8. Today, and the clock of a screen {#today-and-the-clock-of-a-screen}

`PantrixToday` gives its content the day it is, and draws it again when midnight comes, when the person sets the
device's clock and when they travel into another time zone. Use it wherever a bound or a word depends on today, as in
section 3.

`PantrixDate.today()` reads the device once. It suits a computation that is done and over, and not a screen.

What a screen reads is `pantrixClock` in SwiftUI's environment: the device's, unless you put another there.
`PantrixToday`, the calendar's ring, the hour a time field's picker opens at, the ranges of the elastic date picker and
the moments of a chart all read it. An app for another place sets it once:

```swift
ReceptionScreen()
    .environment(\.pantrixClock, PantrixClock(now: { Date() }, utcOffset: hotel.utcOffset))
```

A calendar also takes a day of its own as `today`, for one place on a screen that has several.

## 9. Ranges that move with the clock {#ranges-that-move-with-the-clock}

"The last 15 minutes" is not two moments. It is another stretch each time it is read. `PantrixElasticDatePicker` chooses
such a range, and `resolve()` turns it into the two moments it is now:

```swift
struct Dashboard: View {
    @State private var range = PantrixTimeRange(start: .relative(-15, .minutes), end: .now)
    @State private var recent = PantrixRecentRanges()

    var body: some View {
        PantrixElasticDatePicker(
            range: $range,
            recentlyUsed: recent,
            onRefresh: { try await load(range) },
            tagKey: "dashboard"
        )
        .task(id: range) { try? await load(range) }
    }

    private func load(_ range: PantrixTimeRange) async throws {
        guard let moments = range.resolve() else { return }
        try await fetchEvents(from: moments.lowerBound, to: moments.upperBound)
    }
}
```

- **Resolve at each load.** Two moments that are read once and kept do not move. `onRefresh` runs when Refresh is
  pressed; a range that was changed is loaded by the app, here by `task(id:)`.
- **Rounding.** `.relative(-1, .days, roundTo: .days)` is yesterday from its midnight. As the end of a range a rounded
  point is the last millisecond of its unit, so today is 00:00:00.000 to 23:59:59.999.
- **Units.** Seconds, minutes and hours are time that passes. Days, weeks, months and years are the calendar's, also
  over a night the clocks are changed.
- **In an address.** `range.toDateMath()` writes `now-15m` and `now`, as a search server's query takes them, and
  `PantrixTimePoint.parseDateMath(_:)` reads them back.

## 10. Storing and sending {#storing-and-sending}

Write each kind as what it is, by ISO 8601:

:::table
| What | Written | Read |
| :--- | :--- | :--- |
| A day | `day.description`: `2026-10-17` | `PantrixDate.parse(_:)` |
| A time | `time.description`: `14:05` | `PantrixTime.parse(_:)` |
| A moment | `moment.formatted(.iso8601)`: `2026-10-17T11:15:00Z` | `Date(_:strategy:)` with `.iso8601` |
| A day in a database, to sort and to compare | `day.epochDays` | `PantrixDate(epochDays:)` |
:::

The library's types are not `Codable`. A body that is sent holds their texts, and what comes back is checked:

```swift
struct BookingBody: Codable {
    let arrival: String
    let departure: String

    init(_ stay: PantrixDateRange) {
        arrival = stay.start.description
        departure = stay.end.description
    }

    /// The stay, or nil for a body that writes none.
    var stay: PantrixDateRange? {
        guard let start = PantrixDate.parse(arrival), let end = PantrixDate.parse(departure), start <= end else {
            return nil
        }
        return PantrixDateRange(start: start, end: end)
    }
}
```

Something that is to happen at a place, a flight or an appointment, is stored as a day, a time and the name of the time
zone (`Europe/Istanbul`), and turned into a moment when it is needed. A moment that was worked out beforehand is wrong
once a country changes its rules.

## 11. What the library does not do {#limits toc="11. What it does not do"}

- **Named time zones.** It knows offsets. The names and the rules are `TimeZone`'s. `timeZoneName` of the elastic date
  picker only shows the name it is given.
- **Other calendars.** Days are the Gregorian calendar's.
- **Reading free text.** "17 October" or "tomorrow" is not read by the date field. `parse` reads ISO 8601 alone.
- **Relative days.** A day by itself is not written as "yesterday".

## 12. Pitfalls {#pitfalls}

- **A value the field does not take is lost.** A `PantrixDateTextField` given a day outside its bounds shows it with the
  error and sets the binding to nil. Do not bind it to the only copy of a stored day.
- **`PantrixDate.today()` does not read the screen's clock.** Neither does `PantrixTime.now()`. In a view, read
  `PantrixToday` or `@Environment(\.pantrixClock)`; otherwise a test that sets the clock sees two days.
- **A day out of `Calendar.current`.** Its year is the person's calendar's. Make a day from a moment with
  `PantrixDate(_:offset:)`.
- **Text for a person is not text for a server.** Send `description`, never what `theme.strings` wrote.
- **Date math has two clocks.** `toDateMath()` writes a moment with the device's offset, `+03:00`;
  `toDateMath { _ in 0 }` writes the same text on every device. A search server reads a day alone, `2026-10-17`, in UTC,
  and `parseDateMath` by the clock on the wall: give it `{ _ in 0 }` for a text the server wrote.

## 13. Testing {#testing}

Give the screen a clock that stands still. `PantrixTestTheme` takes a `PantrixTestClock`, which a test moves on with
`advance(by:)`, and `PantrixPreviewTheme` takes a `PantrixClock`:

```swift
#Preview("On the last day of the year") {
    let evening = PantrixDate(year: 2026, month: 12, day: 31).at(PantrixTime(hour: 23, minute: 59)) { _ in 0 }
    PantrixPreviewTheme(clock: PantrixClock(now: { evening }, utcOffset: { _ in 0 })) { BookingScreen() }
}
```

What is worked out from a day needs no view. Choose an offset that is not the test machine's: with the same one, code
that reads the device's clock by mistake passes.

```swift
@Test func `the first night is tomorrow by the hotel's clock`() throws {
    let now = try Date("2026-10-23T21:30:00Z", strategy: .iso8601)
    let clock = PantrixClock(now: { now }, utcOffset: { _ in 14 * 3600 })
    #expect(clock.today() == PantrixDate(year: 2026, month: 10, day: 24))
    #expect(firstNight(by: clock) == PantrixDate(year: 2026, month: 10, day: 25))
}
```

The nights the clocks are changed are tested the same way, with an offset that depends on the moment.

## 14. What holds this {#verification}

- `DateTests` and `TimePointTests`: the days, the times, the moments between them, the nights the clocks are changed,
  date math.
- `LanguageTests` and `TimeWordsTests`: how they are written in English, Turkish and Arabic.
- `DateDigitsTests` and `TimeDigitsTests`: the formats by language, and what is typed and pasted.
- `CalendarMonthTests`, `TimeColumnsTests` and `ElasticWordsTests`: what the pickers offer, and what they say.
- `DatePickerTests`, `DateFieldTests` and `ElasticDatePickerTests`: the components on a screen.
- `ThemeTests`: `PantrixToday` and the clock of a screen.

In the demo, the section "Date & Time" has a page for each of the seven components. "The screen's clock" and "Another
place's today" are on the page of the date picker.
