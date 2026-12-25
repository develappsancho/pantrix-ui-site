---
title: Putting the keyboard away
description: This guide is about how the software keyboard leaves a screen: a tap beside the field, a scroll, the return key, the step to the next field, another screen, and what opens over the page. It says which of these iOS does, which the library does, and which are left to the app.
---

## 1. The problem {#problem}

The software keyboard stands as long as a field has the focus. On an iPhone it covers the lower half of the page, and
the button that sends the form is often there. SwiftUI takes it away in some cases and not in others:

:::table
| What the person does | What SwiftUI does by itself |
| :--- | :--- |
| Presses return in a field of one line | The field lets go of the focus, and the keyboard goes |
| Presses return in a field of several lines | A new line. The keyboard has no other key for leaving |
| Types on the number pad | Nothing: `.numberPad` and `.decimalPad` have no return key |
| Scrolls a `ScrollView`, a `List` or a `Form` | The keyboard goes |
| Taps beside the field | Nothing. The keyboard stays |
:::

So a page with a comment field and a "Send" button under it can leave a person with no way to the button. UIKit's answer
is `endEditing(_:)` on the screen's view, and SwiftUI has no modifier for it.

:::sketch keyboard-dismissal
:::

## 2. What the library gives {#what-the-library-gives}

:::table
| What | Who does it |
| :--- | :--- |
| A tap beside the field | `clearFocusOnTap()`, which the app writes once at its root |
| A keyboard for numbers that has a return key | `numberKeyboard(withReturnKey: true)` |
| Return in the last field sends the form | The field that is given `form:` |
| `⌘↩` in a field of several lines | Its `onSubmit`, or the form it is given |
| The first field in error takes the focus | `PantrixFormState`, as the form is sent |
| A dialog, a sheet, a menu or a popover opens | The library: the keyboard goes, and comes back as the layer closes |
:::

The library does nothing on a scroll, which is SwiftUI's own, and nothing as the page changes: section 7.

## 3. A tap beside the field {#a-tap-beside-the-field}

`clearFocusOnTap()` goes on the root of the screen, outside what scrolls:

```swift
struct FeedbackPage: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var comment = ""

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: theme.spacing.md) {
                PantrixTextArea(text: $comment, label: String(localized: "Comment"), tagKey: "comment")
                PantrixButton(String(localized: "Send"), tagKey: "send") { send(comment) }
            }
            .padding(theme.spacing.lg)
        }
        .clearFocusOnTap()
    }
}
```

An app that wants it on every page writes it once, inside the theme:

```swift
@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { ShopRoot().clearFocusOnTap() }
        }
    }
}
```

- **It hears what nobody else takes.** A tap on a button is the button's, and a tap in a field moves the caret. A tap on
  a text or on empty room ends the editing, and the keyboard goes.
- **A scroll is no tap.** The modifier does nothing on a drag.
- **It covers the view it is on.** On a view that is smaller than the screen, the room outside it is not heard. That is
  why it belongs on the root.
- **It needs the theme.** The modifier finds the window through the `PantrixTheme` around it. Outside a theme a tap does
  nothing.
- **It is for the page.** A dialog or a sheet stands in a layer of its own, whose taps never reach the page: section 8.

iOS gives a field the touches that land right beside it. A tap a few points from the box can put the caret in the field
instead of taking the keyboard away. That is the system's rule, and a reason to leave some empty room on the page.

## 4. A scroll {#a-scroll}

SwiftUI takes the keyboard down by itself as a `ScrollView`, a `List` or a `Form` scrolls. The library changes nothing
there, and an app says something else with SwiftUI's own modifier:

```swift
ScrollView {
    OrderForm()
}
.scrollDismissesKeyboard(.interactively)
```

- `.interactively` lets the finger pull the keyboard down and push it up again. `.never` keeps it on the screen.
- A `PantrixTextArea` that has more lines than it shows scrolls inside its own box. It is SwiftUI's `TextEditor`, whose
  own way is the interactive one. `PantrixCodeEditor` does the same.
- A `PantrixPageScaffold` does not bounce while its content fits the page. A page that does not scroll has no scroll to
  take the keyboard down, so it needs the tap.

## 5. The return key {#the-return-key}

A field of one line lets go of the focus as return is pressed. `submitLabel` says what is written on the key, and
`onSubmit` what it does besides:

```swift
struct NicknameField: View {
    @State private var nickname = ""

    var body: some View {
        PantrixTextField(text: $nickname, label: String(localized: "Nickname"), tagKey: "nickname")
            .submitLabel(.done)
            .onSubmit { save(nickname) }
    }
}
```

A field of several lines keeps return for a new line, on the software keyboard and on an attached one. Its `onSubmit` is
`⌘↩`, which only an attached keyboard can press, so the page has a button as well:

```swift
struct MessageForm: View {
    @State private var message = ""

    var body: some View {
        PantrixTextArea(
            text: $message,
            label: String(localized: "Message"),
            tagKey: "message",
            onSubmit: { send(message) }
        )
        PantrixButton(String(localized: "Send"), tagKey: "send") { send(message) }
    }
}
```

A number pad has no return key at all. A field of numbers that has to do something with one asks for the other keyboard:

```swift
struct QuantityField: View {
    @Binding var quantity: String

    var body: some View {
        PantrixTextField(text: $quantity, label: String(localized: "Quantity"), tagKey: "quantity")
            .numberKeyboard(withReturnKey: true)
            .submitLabel(.done)
    }
}
```

The date and the time fields ask for that keyboard themselves. SwiftUI can also put a row of its own over the keyboard,
with `ToolbarItemGroup(placement: .keyboard)`: the place for a "Done" button over a number pad. The library neither uses
it nor tests its fields with it.

## 6. The next field, and the form {#the-next-field-and-the-form}

The focus is SwiftUI's: a `@FocusState`, tied to each field with `focused`. Setting it to another field moves the caret
there and leaves the keyboard up. Setting it to `nil` puts the keyboard away.

```swift
struct SignInPage: View {
    enum Field { case email, password }

    @State private var form = PantrixFormState()
    @FocusState private var focus: Field?

    var body: some View {
        let email = form.field("email", "", .notBlank(String(localized: "Type your email address")))
        let password = form.field("password", "", .notBlank(String(localized: "Type your password")))
        PantrixTextField(field: email, label: String(localized: "Email"))
            .keyboardType(.emailAddress)
            .submitLabel(.next)
            .focused($focus, equals: .email)
            .onSubmit { focus = .password }
        PantrixSecureTextField(field: password, form: form, label: String(localized: "Password"))
            .submitLabel(.go)
            .focused($focus, equals: .password)
        PantrixButton(String(localized: "Sign in"), form: form, tagKey: "sign_in") {
            Task {
                await form.submit {
                    focus = nil
                    await signIn(email.value, password.value)
                }
            }
        }
    }
}
```

- **The last field takes `form:`.** Its return key does what the form's button does. A field without it only puts the
  keyboard away.
- **A form that is not right keeps the keyboard.** `submit` shows every error, and the first field in error takes the
  focus. The closure runs only when nothing is wrong, so `focus = nil` in its first line puts the keyboard away for a
  form that is really sent.
- **A press on the button does not take the focus from the field.** Without that line the keyboard stays over the page
  while the form is sent, unless return was what sent it.
- **The field in use stays in view.** Once the keyboard is up, the field scrolls to where its whole box and the message
  under it are seen. The app writes nothing for it.
- **On an attached keyboard** Tab goes from field to field without any of this.

## 7. Another screen {#another-screen}

The library does nothing as a page changes. Let go of the focus in the action that leaves the page, before it changes:

```swift
PantrixButton(String(localized: "Continue"), tagKey: "continue") {
    focus = nil
    path.append(CheckoutStep.payment)
}
```

The same goes for a tab bar and for a view that is taken out by an `if`. A field that is taken off the window while
somebody types in it can leave its keyboard behind. The library met this with its own layers, which put their keyboard
down as they close. A page of the app's own has to do the same.

## 8. What opens over the page {#what-opens-over-the-page}

A dialog, a sheet, a modal, a popover, a menu and the command palette take the keyboard as they open:

- The field on the page lets go of the focus and is drawn at rest. What was typed stays.
- No field inside the layer takes the focus by itself, so no keyboard comes up unasked. The command palette is the
  exception: its search field is what it is opened for.
- As the layer closes, the page's field has the focus again, and its keyboard comes back.
- What a field opens for itself is different. After a choice in a select's list, or in the calendar of a date field, the
  keyboard stays away: it would cover what was chosen. A calendar that was opened with `⌥↓` on an attached keyboard
  gives the focus back.
- A tooltip and a snackbar leave the keyboard where it is.
- A pane that comes over another in `PantrixListDetailScaffold` or `PantrixSupportingPaneScaffold`, and the sheet of
  either, do as a layer does: the field they cover lets go, and has the keyboard back as they go.

A layer is not part of the page, so the page's `clearFocusOnTap()` does not hear a tap in it. A sheet or a dialog that
holds a field of several lines or a number pad needs the modifier on its own content:

```swift
struct NewNote: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isWriting = false
    @State private var note = ""

    var body: some View {
        PantrixButton(String(localized: "New note"), tagKey: "new_note") { isWriting = true }
            .pantrixSheet(visible: $isWriting, title: String(localized: "New note"), tagKey: "note") {
                VStack(alignment: .leading, spacing: theme.spacing.md) {
                    PantrixTextArea(text: $note, label: String(localized: "Note"), tagKey: "note")
                    PantrixButton(String(localized: "Save"), tagKey: "save_note") { isWriting = false }
                }
                .padding(.horizontal, theme.spacing.lg)
                .clearFocusOnTap()
            }
    }
}
```

What a layer holds keeps clear of the keyboard: a dialog stands in the middle of the room that is left, and a sheet's
content stays above it. More on the layers is in [What opens over a screen](/docs/guides/modal).

## 9. The bars {#the-bars}

In a `PantrixScaffold` the keyboard comes over the bar at the bottom: the navigation, or a `bottomBar`. The bar does not
move up, and the content ends at the keyboard's edge or at the bar's, whichever is higher. A rail or a side menu at the
leading edge keeps its height.

So a "Send" button in a bottom bar is under the keyboard while somebody types. Put it in the page, under the last field,
or give the last field a return key that sends.

## 10. Pitfalls {#pitfalls}

- **`clearFocusOnTap()` on each field's container.** Several of them do no harm, and none of them hears the room between
  the containers. Write it once, on the root.
- **A tap gesture of the app's own on the background.** It takes the tap, and the modifier around it does not hear it.
  Let go of the focus in that gesture.
- **A field that takes the focus as the page appears.** The keyboard covers half of a page nobody has read yet. Keep it
  for a page that is only a search.
- **`numberKeyboard()` in a form.** Its pad has no return key, so "Next" does not exist there. Ask for `withReturnKey`,
  or make sure that a tap or a scroll puts the keyboard away.

## 11. Testing {#testing}

What a test looks at is the focus, and not the keyboard. In the Simulator the software keyboard does not come up while
the Mac's own is connected (I/O, Keyboard, Connect Hardware Keyboard), and a field has the focus either way.

```swift
import PantrixTesting
import XCTest

@MainActor
final class FeedbackTests: XCTestCase {
    func testATapBesideTheCommentPutsTheKeyboardAway() {
        let app = XCUIApplication()
        app.launch()
        let comment = app.descendants(matching: .any)
            .matching(hasPantrixTag("TextArea", tagKey: "comment")).firstMatch
        comment.tap()
        expect(comment, hasFocus: true)
        app.staticTexts["We read every comment."].tap()
        expect(comment, hasFocus: false)
    }

    private func expect(_ field: XCUIElement, hasFocus: Bool) {
        let isSo = NSPredicate(format: "hasKeyboardFocus == %@", NSNumber(value: hasFocus))
        let waiting = XCTNSPredicateExpectation(predicate: isSo, object: field)
        XCTAssertEqual(XCTWaiter.wait(for: [waiting], timeout: 5), .completed)
    }
}
```

- Tap a text and not a point near the field: iOS may give the field a touch that lands right beside it.
- In a Maestro flow a `tapOn` a text of the page does the same, on a page whose root has the modifier.
- Look at the page once with the keyboard up on the smallest iPhone the app supports, with the Mac's keyboard
  disconnected. Whether the button can be reached is seen only there.

## 12. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| A tap on a text and on empty room lets go of the focus, and a button drawn past the edge is still pressed | `TouchTests` (`UITests`), in the scene `beside` |
| Tab goes through the fields, and a date field has the focus again after a calendar opened with `⌥↓` | `KeyTests` (`UITests`) |
| The field has the focus again once a dialog goes, and not once a select does | `OverlayTests` |
| Which keyboard a field of numbers gets, and that the window a theme stands in ends the editing | `InteractionTests` |
| The first field in error takes the focus, and a form is sent once at a time | `TextFieldTests`, `FormTests` |
:::

The demo shows it on the Text Area page, "A tap outside puts the keyboard away", on the Sheet page, "With the keyboard
open", and on every page: its root has the modifier. That a scroll takes the keyboard down is SwiftUI's, and no test of
the library covers it.
