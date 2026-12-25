---
title: Forms
description: How a form holds its fields, their rules and its submission, which input takes what, and what the iPhone's keyboard leaves to the app.
section: Getting started
---

## A form in three parts {#form}

:::steps
## Set up its fields {#fields toc="The fields"}

`PantrixFormState`, kept in `@State`, holds a form together: which field is in error, what waits while it is sent, what the return key does. `form.field(id, initial, rules…)` gives a field, made the first time it is asked for; its `id` is its name in the form and the automation tag of the component bound to it. Ask for it in the `body`: the messages then follow the language.

```swift SignUpForm.swift
@State private var form = PantrixFormState()

var body: some View {
    let email = form.field(
        "email",
        "",
        .notBlank(String(localized: "Type your email address")),
        .matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+", String(localized: "This is not an email address"))
    )
    let password = form.field("password", "", .minLength(8, String(localized: "Use at least 8 characters")))
    let terms = form.field("terms", false, .mustBeTrue(String(localized: "Accept the terms")))
```

## Bind the components to them {#bind toc="The components"}

A component given a `field` takes no `tagKey`: it is tagged by the field's `id`. The keyboard is SwiftUI's, by its own modifiers.

```swift SignUpForm.swift
PantrixTextField(field: email, label: String(localized: "Email"))
    .keyboardType(.emailAddress)
    .textContentType(.emailAddress)
    .textInputAutocapitalization(.never)
PantrixSecureTextField(field: password, form: form, label: String(localized: "Password"))
    .textContentType(.newPassword)
    .submitLabel(.go)
PantrixCheckbox(field: terms, label: String(localized: "I accept the terms"))
```

## Send it {#submit toc="Sending"}

A button given the `form` checks every field at the press. Where one fails, the focus goes to the first in error and the button's action does not run. While the closure of `form.submit` runs, the button shows that it is loading and takes no second press.

```swift SignUpForm.swift
PantrixButton(String(localized: "Sign up"), fullWidth: true, form: form, tagKey: "sign_up") {
    Task {
        await form.submit { await onSignUp(email.value, password.value) }
    }
}
```
:::

## The rules {#rules}

:::table What a rule says
- `.notBlank`: The text is not empty or only spaces
- `.required`: A value is chosen: a select, a date
- `.mustBeTrue`: A consent is given
- `.minLength`, `.maxLength`: The text is long enough, or short enough
- `.matches`: The whole text fits a regular expression
- `.satisfies`: A rule that looks at something else: a password typed twice
:::

An error does not show before the field is touched: when the focus leaves it, or when the form is sent. A touched field is checked again at every change.

:::callout
**A rule is given a value, not a field.** Its closure may run off the main actor, where a field does not belong: `.satisfies(message) { [first = password.value] in $0 == first }`.
:::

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

What starts with nothing chosen says its type: `form.field("country", String?.none, …)`, `form.field("birthday", PantrixDate?.none, …)`.

## Text in a model {#view-model}

A field takes a `Binding<String>` as SwiftUI's own does. A model that is `@Observable` gives it with `@Bindable`.

```swift SearchField.swift
@Observable
final class SearchModel {
    var query = ""
}

struct SearchField: View {
    @Bindable var model: SearchModel

    var body: some View {
        PantrixTextField(text: $model.query, label: String(localized: "Search"), tagKey: "search")
    }
}
```

A password stays in `@State` or in the form, never in `@AppStorage` or `@SceneStorage`: both are written to the disk.

## The iPhone's keyboard {#keyboard}

:::rows
- **Put away**: Return in a field of one line and a scroll close the keyboard; a tap beside the field does not. `.clearFocusOnTap()` on the screen's root closes it on that tap too: [Putting the keyboard away](/docs/guides/keyboard-dismissal).
- **Numbers**: An iPhone's number pad has no return key. `.numberKeyboard(withReturnKey: true)` asks for a keyboard that has one, and what the field takes is still the field's to say: [Fields for numbers](/docs/guides/number-keyboard).
- **Over the content**: `PantrixPageScaffold` and any `ScrollView` bring the focused field with its message into view by themselves.
- **Return**: In the last text field, given the `form`, return sends the form; in a text area it is a new line, and ⌘↩ on an attached keyboard sends.
- **AutoFill**: `.textContentType(.emailAddress)` lets iOS fill the field in from what it keeps, and `.newPassword` offers a strong one.
:::

:::callout
**A form is a `VStack` in a page that scrolls.** In a `LazyVStack`, a `List` or SwiftUI's `Form` a row that is not made yet has no place to go to, and the focus passes over the field in error.
:::

## Where next {#next}

:::cards
- [Testing](/docs/testing): Find a form's fields by their tags.
- [Text Area](/components/text-area): Lines, a soft limit and sending.
- [Date and time](/docs/guides/date-time): Days, times and moments, and what a time zone does to them.
- [Putting the keyboard away](/docs/guides/keyboard-dismissal): A tap outside that closes it.
:::
