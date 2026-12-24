---
title: Sorting by a language’s alphabet
description: Why a list of names sorted with Kotlin's sorted() is not in the language's alphabet, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Kotlin project that sorts names, cities or titles with sorted() or sortedBy { it.name }.
---

Which of what is said here was seen in a test that runs in this repository or on an emulator, and which was not verified, is written out in section 7.

## 1. The problem {#problem}

:::aside text-order
### Symptom

*   A Turkish list of customers is sorted with `sortedBy { it.name }`. "Çelik", "Öztürk", "Şahin" and "İpek" fall to the end of the list, after "Zeynep".
*   "ılık" comes **after** "iğne"; in the Turkish alphabet `ı` comes before `i`.
*   Every name that starts with a capital comes before every name that starts with a small letter: "Zeynep" before "ada".
*   The order is the same on every device; so it is not noticed by trying it on another phone.

```kotlin
listOf("zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam").sorted()
// [cam, iğne, zeytin, Çay, çilek, öğle, ılık, şeker]
```
:::

### Cause

In Kotlin, comparing two texts (`String.compareTo`) looks at the letters' numbers in Unicode. This is an order that gives the same result everywhere, is fast, and is the alphabet of no language: the capitals' numbers are smaller than the small letters', and `ç` (231), `ö` (246), `ş` (351) and `ı` (305) are greater than `z` (122).

Sorting by a language's alphabet is a separate job, called "collation", and Kotlin's own library has nothing for it. Android has it twice:

:::table
| Tool | Where | Behind it |
| :--- | :--- | :--- |
| `java.text.Collator` | Every API level | ICU, with the rules of every language the system knows |
| `android.icu.text.Collator` | API 24 and newer | ICU itself |
:::

Neither of the two short cuts is enough:

1.  **Comparing with `lowercase()`.** It solves the capitals, not the alphabet: `ç` still comes after `z`.
2.  **`String.CASE_INSENSITIVE_ORDER`.** It folds capitals by the letters' numbers, not by the language: the alphabet stays Unicode's.

## 2. The solution {#fix}

Putting Android's collator behind one `Comparator<String>`, set up once for each language.

Three decisions are kept, so that a list is in the order a reader expects:

*   **Capitals and small letters are equal.** "ada" and "Ada" stand side by side. Since Kotlin's `sortedWith` leaves equals in the order they came in, the sort is stable.
*   **Accents are told apart.** "resume" comes before "résumé".
*   **Digits are like letters.** "10" comes before "9". What is to be sorted as a number is sorted by the number.

## 3. With Pantrix {#with}

`PantrixLocale.textOrder()` gives the comparator of that language; `rememberTextOrder()` keeps the theme's language's in a composition.

```kotlin
// Outside a composition
val order = PantrixLocale.Turkish.textOrder()
val sorted = customers.sortedWith(compareBy(order) { it.name })

// In a composition: by the theme's language, the same object while the language does not change
val order = rememberTextOrder()
val sorted = remember(customers, order) { customers.sortedWith(compareBy(order) { it.name }) }
```

`PantrixDataTable`'s text column takes it directly:

```kotlin
val order = rememberTextOrder()
val columns = remember(order) {
    listOf(
        DataTableColumn.text<Customer>(key = "name", header = name, sortable = true, textOrder = order) { it.name }
    )
}
PantrixDataTable(rows = remember(customers, sort) { customers.sortedWith(sort.comparator(columns)) }, columns = columns)
```

A text column given no `textOrder` sorts as before, by the letters' numbers and without telling capitals apart.

**Keep the comparator.** Setting up a comparator is not free, and a sort asks it thousands of times. Outside a composition it is kept in a field, inside one with `rememberTextOrder()`; it is not set up again for each comparison.

## 4. Without Pantrix {#without}

```kotlin
fun textOrder(languageTag: String): Comparator<String> {
    val collator = Collator.getInstance(Locale.forLanguageTag(languageTag))
    collator.strength = Collator.SECONDARY // tells accents apart, not capitals
    return Comparator { first, second -> collator.compare(first, second) }
}
```

`Collator`: `java.text`; `Locale`: `java.util`. A tag Android knows nothing of falls back to the general rule without an error.

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **It does not give the server's order.** The order is the system's, and systems do not agree on every letter of every language. A list that must be in exactly a server's order (a table that comes page by page) is sorted on the server.
*   **It does not sort numbers as numbers.** "Order 10" comes before "Order 9".
*   **It does not search.** Searching a text for another text by a language (finding "ı" when "I" is typed in Turkish) is a separate job; this only compares.
*   **It does not make capitals.** `uppercase()` does not look at the language either: in Turkish "i" has to become "İ". That is why Pantrix does not turn a table's header to capitals by itself; a header is written as it is written.

## 6. Testing {#testing}

What is to be tested is that the collator really knows the rules of the language. Turkish is a good test: all six of `ç`, `ğ`, `ı`, `ö`, `ş`, `ü` fall in the wrong place by the letters' numbers.

```kotlin
@Test
fun turkish_texts_are_in_the_order_of_the_turkish_alphabet() {
    val words = listOf("zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam")
    assertEquals(
        listOf("cam", "Çay", "çilek", "ılık", "iğne", "öğle", "şeker", "zeytin"),
        words.sortedWith(PantrixLocale.Turkish.textOrder())
    )
}
```

Do not test the equality of capitals and small letters with the Turkish "I" and "ı": the collators' mapping of capitals can part on that pair. "Çay" and "çay" are equal in every one.

## 7. Verification {#verification}

What was seen:

:::table
| What | Robolectric (the JDK's `Collator`) | Android emulator (ICU) |
| :--- | :---: | :---: |
| Eight Turkish words in the order of the alphabet | ✓ | |
| The Turkish alphabet's 29 letters in order | ✓ | |
| "ada" and "Ada" equal, the list stable | ✓ | |
| "resume" before "résumé" | ✓ | |
| A tag it does not know gives no error | ✓ | |
| The demo's table sorted by customer: "İpek Güneş" between "Emre Koç" and "Kerem Aksoy" | | ✓ |
:::

The tests are `TextOrderTest` (Robolectric, which runs on the JDK and its `java.text.Collator`). On the emulator (API 34, 2026-11-27), the "Sorting by a press on a header" example of the demo's Data Table page, sorted by its customer, put "İpek Güneş" where the alphabet puts it, not after "Zeynep Demir".

Not verified:

*   **The Turkish rules on a device.** The emulator's table was in the theme's English, where "İ" stands as "I"; `ı` before `i`, and `ç` after `c`, were tried in the tests alone, on the JDK's collator.

## 8. Where it is in this repository {#repository toc="8. In the repository"}

:::table
| File | What is in it |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/l10n/TextOrder.kt` | `textOrder()`, `rememberTextOrder()` |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/l10n/TextOrderTest.kt` | The tests |
| `app/src/main/kotlin/com/pantrixui/android/demo/samples/DataTableSamples.kt` | The demo: "Sorting by a press on a header" |
:::
