---
title: A number field and its action key
description: What a field that a number is typed into, and that does something once it is typed, asks of Android's keyboard, why the keyboard of numbers still lets other characters in, what the library gives for it, and how it is tested. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app with a field of numbers that has an action.
---

Which of what is said here was seen on an emulator, which was read in the sources of Google's Compose, and which was not verified, is written out in section 7.

## 1. The problem {#problem}

:::aside number-keyboard
### Symptom

*   A field asks for the keyboard of numbers and an action together: `KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go)`. A page number, a quantity, a verification code.
*   The keyboard of numbers opens with the action on a key of its own, at its bottom right, and a hardware keyboard sends the action with Enter.
*   The same keyboard has a minus sign, a space, a comma and a full stop beside its digits, and a hardware keyboard has every letter: a field that asked for numbers is given what is no number.
*   Which separator a fraction takes, a comma or a full stop, depends on the language; the keyboard offers both.
*   No test shows the keyboard. It is the system's and is not drawn on the test's stage; a test calls "the keyboard's action" directly (`performImeAction()`).
:::

### Cause

`KeyboardType.Number` asks the input method for a numeric input (`TYPE_CLASS_NUMBER`), and `KeyboardType.Decimal` for one with a fraction. That says which keyboard is shown, not what the field takes: the keyboard is the input method's, and Gboard's has signs; a hardware keyboard has no such type at all. What a field takes is the field's to say.

## 2. The solution {#fix}

A number field asks for its keyboard and its action in one call, and keeps out what is no number itself:

:::table
| # | Detail | What is done |
| :--- | :--- | :--- |
| 1 | The keyboard and the action | `KeyboardType.Number`, or `KeyboardType.Decimal` for a fraction, with the `ImeAction` named |
| 2 | The keyboard's signs and a hardware keyboard's letters | The field itself turns down what is not a number: `InputTransformation` |
| 3 | A number without an action (`ImeAction.Default`, `ImeAction.None`) | The keyboard's own key is left as it is |
:::

## 3. With Pantrix {#with}

The library gives one function (`com.pantrixui.android.foundation.platform`):

```kotlin
public fun numberKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    decimal: Boolean = false
): KeyboardOptions
```

It is the keyboard of numbers and the action asked for; `decimal = true` asks for `KeyboardType.Decimal` in place of `KeyboardType.Number`, which puts a decimal separator on the keyboard. Which one it is, is the keyboard's: on a Turkish Samsung keyboard only the full stop could be pressed, and the comma was greyed out. A field that takes a fraction should take both and turn them into the language's own.

```kotlin
val quantity = rememberTextFieldState()
PantrixTextField(
    state = quantity,
    label = "Quantity",
    keyboardOptions = numberKeyboardOptions(ImeAction.Done),
    onKeyboardAction = { onQuantity(quantity.text.toString().toIntOrNull()) },
    inputTransformation = DigitsOnly
)

/** Turns down, whole, a change that holds anything but a digit. */
private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}
```

`PantrixPageJump` sets up its field with it. The `keyboardOptions` parameter of `PantrixTextField` points here too.

## 4. Without Pantrix {#without}

The same options, written out:

### 4.1. The options

```kotlin
fun numberKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    decimal: Boolean = false
): KeyboardOptions = KeyboardOptions(
    keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
    imeAction = imeAction
)
```

### 4.2. The field's own check

```kotlin
val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}
```

`InputTransformation`: `androidx.compose.foundation.text.input`.

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **It does not keep out what is not a number.** Android's keyboard of numbers has a full stop, a comma, a minus sign and a space, and a hardware keyboard every letter. What the field takes is the field's to say: `InputTransformation`.
*   **It does not choose the decimal separator.** `decimal = true` gives a keyboard with both the full stop and the comma; which one is valid depends on the language, and is the field's job (`PantrixTheme.strings.decimal` writes a number in the language).
*   **It is not for a telephone number.** `KeyboardType.Phone` is a keyboard of its own, with `+`, `*` and `#`.

## 6. Testing {#testing}

A test cannot see the keyboard; what it can see is what the field asks of the keyboard, and what the field takes.

*   **The options:** the keyboard of numbers and the action named, the decimal keyboard for a fraction, and the keyboard's own key with no action (`NumberKeyboardTest`, Robolectric).
*   **The field's behaviour:** `performImeAction()` calls the action; `performTextInput("1,5")` shows what the field turns down. What the page jump's field does is tested in `PageJumpTest`.

That the keyboard really opens with the key, and that the key does the job, is seen only on a device or an emulator. **Every new field that a number is typed into and that has an action should be opened once on a device.**

## 7. Verification {#verification}

### Seen

*   Android emulator, API 34, Gboard (2026-11-27), the demo's "A field of numbers and the action key" on the `Text Field` page: the keyboard of numbers opened with its digits, a minus sign, a space, a comma, a full stop and the action (a tick, for `ImeAction.Done`) at its bottom right. Enter sent from the hardware keys did the job: the snackbar said the quantity. A comma, a minus sign and a letter typed into the field were turned down, and a digit was taken.
*   A real phone, a Galaxy S10e, Android 12, Samsung's keyboard, in Turkish (2026-12-24), the amount field of the `Auto Resize Text Field` page: the decimal keyboard (`KeyboardType.Decimal`) opened with its digits, a full stop that could be pressed and a comma greyed out; `12.5` typed became `12,5` by the example's input transformation. Pressing the keyboard's action key ("Tamam") put the keyboard away and left what was typed.

### Read in the sources

*   What `KeyboardType` and `ImeAction` are turned into for the input method: Compose UI's `TextInputServiceAndroid` (`EditorInfo.update`): `Number` is `TYPE_CLASS_NUMBER`, `Decimal` adds `TYPE_NUMBER_FLAG_DECIMAL`, and the action is `imeOptions`' `IME_ACTION_…`.

### Not verified

*   **An `onKeyboardAction` run by the action key of the screen's keyboard**: the emulator was given Enter from the hardware keys, and the field pressed on the phone had no action of its own.
*   **SwiftKey** and other input methods.

## 8. Where it is in this repository {#repository toc="8. In the repository"}

:::table
| What | Where |
| :--- | :--- |
| The function | `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/NumberKeyboard.kt` |
| Tests | `NumberKeyboardTest` (`ui/foundation/src/test`) |
| The component that uses it | `PantrixPageJump` (`ui/components/.../data/pagination/PageJump.kt`) |
| The demo | "A field of numbers and the action key" on the `Text Field` page; the table's footer on the `Pagination` page |
:::
