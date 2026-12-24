---
title: Forms
description: How a form holds its fields, their rules and its submission, which input takes what, and what keeps Android's keyboard out of a reader's way.
section: Getting started
---

## A form in three parts {#form}

:::steps
## Set up its fields {#fields toc="The fields"}

`FormState` holds a form together: which field is in error, what waits while it is sent, what Enter does. `form.field(id, initial, rules…)` sets a field up; its `id` is its name in the form and the automation tag of the component bound to it.

```kotlin SignUpForm.kt
val form = rememberFormState()
val email = form.field(
    "email",
    initial = "",
    Rules.notBlank(stringResource(R.string.email_required)),
    Rules.matches(EMAIL, stringResource(R.string.email_invalid))
)
val password = form.field("password", initial = "", Rules.minLength(8, stringResource(R.string.password_short)))
val terms = form.field("terms", initial = false, Rules.mustBeTrue(stringResource(R.string.terms_required)))
```

## Bind the components to them {#bind toc="The components"}

A component given a `field` takes no `tagKey`: it is tagged by the field's `id`.

```kotlin SignUpForm.kt
PantrixTextField(
    field = email,
    form = form,
    label = stringResource(R.string.email),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
)
PantrixSecureTextField(field = password, form = form, label = stringResource(R.string.password))
PantrixCheckbox(field = terms, label = stringResource(R.string.accept_terms))
```

## Send it {#submit toc="Sending"}

`form.submit { … }` checks every field. Where one fails, the focus goes to the first in error and the block does not run; while it runs, a button given the `form` shows that it is loading and takes no second press.

```kotlin SignUpForm.kt
PantrixButton(
    text = stringResource(R.string.sign_up),
    onClick = { scope.launch { form.submit { onSignUp(email.value, password.value) } } },
    form = form,
    tagKey = "sign_up"
)
```
:::

## The rules {#rules}

:::table What a rule says
- `Rules.notBlank`: The text is not empty or only spaces
- `Rules.required`: A value is chosen: a select, a date
- `Rules.mustBeTrue`: A consent is given
- `Rules.minLength`, `Rules.maxLength`: The text is long enough, or short enough
- `Rules.matches`: The whole value matches a pattern
- `Rules.satisfies`: A rule that looks at something else: a password typed twice
:::

An error does not show before the field is touched: when the focus leaves it, or when the form is sent. A touched field is checked again at every change.

## Which input takes what {#inputs}

:::table By value
| Value | Component |
| --- | --- |
| A line of text | `PantrixTextField`, `PantrixFilledTextField` |
| Text of several lines | `PantrixTextArea`, `PantrixFilledTextArea` |
| A password | `PantrixSecureTextField` |
| Yes or no | `PantrixCheckbox`, `PantrixSwitchButton` |
| One of a few, all in view | `PantrixRadioGroup` |
| One of a list, or several | `PantrixSelect`, `PantrixMultiSelect` |
| A date, a time | `PantrixDateTextField`, `PantrixTimeTextField` |
:::

## Text in a view model {#view-model}

A text a view model keeps is a `TextFieldState`, given to the field as its `state`. A `String` read back from a `StateFlow` comes a frame late, and the field puts its caret back at the start.

```kotlin SearchViewModel.kt
class SearchViewModel : ViewModel() {
    val query = TextFieldState()
}

@Composable
fun SearchField(viewModel: SearchViewModel) {
    PantrixTextField(state = viewModel.query, label = stringResource(R.string.search), tagKey = "search")
}
```

A password's state is kept with `remember { TextFieldState() }`, never with `rememberTextFieldState()`: that one puts what is typed into the saved state, which Android may write to the device.

## Android's keyboard {#keyboard}

:::rows
- **Put away**: The system's back closes the keyboard; a tap beside the field does not. `Modifier.clearFocusOnTap()` on the screen's root closes it on that tap too: [Putting the keyboard away](/docs/guides/keyboard-dismissal).
- **Numbers**: `numberKeyboardOptions(imeAction = ImeAction.Done)` asks for the keyboard of numbers with the action on a key of its own. It still has a minus and a comma: what the field takes is the field's to say, [A number field and its action key](/docs/guides/number-keyboard).
- **Over the content**: A screen with fields keeps them clear of the keyboard with `Modifier.imePadding()` on its content. `PantrixPageScaffold` does it by itself.
- **Enter**: In a text field given the `form`, the keyboard's action key sends the form; in a text area it is a new line, and Ctrl with Enter sends.
- **Autofill**: `contentType = ContentType.EmailAddress` lets Android fill the field in from what it keeps.
:::

## Where next {#next}

:::cards
- [Testing](/docs/testing): Find a form's fields by their tags.
- [Text Area](/components/text-area): Lines, a soft limit and sending.
- [Date and time](/docs/guides/date-time): A day and a time without a date library.
- [Putting the keyboard away](/docs/guides/keyboard-dismissal): A tap outside that closes it.
:::
