---
title: Testing
description: How an app's UI test finds Pantrix's components by their tags, draws the screen on Robolectric the same on every machine, keeps the device's services out of it, and reaches a device with the same tags.
section: Getting started
---

## Tags, not texts {#tags}

Every component carries a tag built from its name and the `tagKey` it is given, the same in every language. A test or a Maestro flow finds it by that, and does not break when a word is translated.

:::table How a tag is made
- `PantrixButton(tagKey = "pay")`: `Button_pay`
- `TestScope("Checkout") { … }`: `Checkout.Button_pay`, and sections nest: `Checkout.Payment.Button_pay`
- `form.field("email", …)`: `TextField_email`: a bound component is tagged by the field's `id`
- `PantrixSelect(tagKey = "country")`: `Select_country.SelectOption_tr`: a control's parts are named inside its tag
:::

## A test {#test}

The helpers are `com.pantrixui.android:testing`. A test is one of the app's local tests: it runs on the JVM, on Robolectric's Android, with `./gradlew :app:testDebugUnitTest`.

```kotlin CheckoutScreenTest.kt
@RunWith(RobolectricTestRunner::class)
class CheckoutScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun paying_reports_the_press_and_the_screen_has_no_findings() = runComposeUiTest {
        val findings = PantrixFindings()
        val analytics = RecordingAnalytics()
        setContent {
            PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() }
        }
        onPantrixNode("TextField", "card_number").requestFocus().performTextInput("4242424242424242")
        onPantrixNode("Button", "pay").performClick()
        assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
        assertNoFindings(findings)
    }
}
```

:::rows
- **The runner**: `runComposeUiTest` comes from `androidx.compose.ui.test.v2`, whose coroutines run as a test's do.
- **The resources**: `unitTests.isIncludeAndroidResources = true` gives the test the library's typefaces, icons and words.
- **The Android it draws on**: `src/test/resources/robolectric.properties` chooses it: `sdk=34`, and `qualifiers=w1024dp-h768dp-mdpi` for a screen every control fits in.
:::

## The same screen on every machine {#theme}

`PantrixTestTheme` fixes what a screen would take from the device: light or dark, the language, the density, the font's scale, motion. It takes the doubles of the device's services as parameters.

:::table The doubles
- `RecordingAnalytics()`: The components' events, in order
- `RecordingHaptics()`: The haptics played
- `TestClipboard()`: What the screen copied, and Android 13's clipboard or an older one's
- `TestFilePicker(files)`: Answers every pick with the files given
- `TestClock(now, utcOffset)`: The screen's clock, which moves only when the test moves it
- `PantrixFindings()`: What the diagnostics found, for `assertNoFindings`
:::

:::callout
**A date is read at two offsets.** A test of a screen that shows a date gives it a `TestClock` and reads it at two offsets from UTC: one alone may be the machine's own.
:::

## Another window in a test {#platforms}

The theme draws the screen in the window it is given, so that a tablet's two panes and a phone's one are two tests on one machine.

```kotlin InboxTest.kt
@OptIn(ExperimentalTestApi::class)
@Test
fun a_tablet_shows_the_list_beside_the_message() = runComposeUiTest {
    setContent {
        PantrixTestTheme(window = PantrixWindow(DpSize(1280.dp, 800.dp))) { InboxScreen() }
    }
    onPantrixNode("ListItem", "order_2048").assertIsDisplayed()
    onPantrixNode("Button", "reply").assertIsDisplayed().assertTouchTargetOf()
}
```

`assertTouchTargetOf()` checks Android's 48dp, in the layout and for a finger both.

## On a device {#device}

The tags reach the device's accessibility tree as the `resource-id`. A `Popup` or `Dialog` of the app's own puts `Modifier.pantrixAutomationRoot()` on its root.

```yaml checkout.yaml
appId: ${APP_ID}
---
- launchApp
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "invoice"
```

## Where next {#next}

:::cards
- [Testing a screen](/docs/guides/testing): Every helper, and why a test changes from machine to machine.
- [Previewing a screen's states](/docs/guides/previews): The same states in Android Studio and in a screenshot test.
- [Runtime diagnostics](/docs/guides/diagnostics): Flaws seen only on a running screen.
- [detekt rules in your app](/docs/guides/detekt): The rules a machine can keep.
:::
